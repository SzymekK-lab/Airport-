package pl.zsol.dashboard.report;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.PDPageContentStream.AppendMode;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

/** Raport na stronach A4 z powtarzanym nagłówkiem tabeli i numerami stron. */
final class PdfWriter implements AutoCloseable {

    private static final float MARGIN = 40;
    private static final float LINE = 18;
    private static final float WIDTH = PDRectangle.A4.getWidth() - 2 * MARGIN;
    private static final float TEXT = 9;
    private static final Color RULE = new Color(0xCF, 0xD8, 0xE1);

    private final PDDocument document = new PDDocument();
    private final PDFont font;
    private PDPageContentStream page;
    private float y;

    private PdfWriter() throws IOException {
        try (var file = PdfWriter.class.getResourceAsStream("/fonts/DejaVuSans.ttf")) {
            font = PDType0Font.load(document, file);
        }
    }

    static byte[] write(ReportResponse report) {
        try (var pdf = new PdfWriter()) {
            return pdf.render(report);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private byte[] render(ReportResponse report) throws IOException {
        var content = report.content();
        document.getDocumentInformation().setTitle(report.title());
        newPage();
        text(MARGIN, 16, "ZSOL. " + report.title(), WIDTH);
        y -= LINE + 6;
        line("Okres: " + report.periodText());
        if (report.flightStatus() != null) {
            line("Status lotu: " + ReportGenerator.statusName(report.flightStatus()));
        }
        line("Utworzono: " + ReportGenerator.DATE_TIME.format(report.createdAt()));
        line("Liczba pozycji: " + content.rows().size());
        line(content.note());
        y -= LINE / 2;

        float[] widths = columnWidths(content);
        row(content.columns(), widths);
        for (var row : content.rows()) {
            if (y < MARGIN + 2 * LINE) {
                newPage();
                row(content.columns(), widths);
            }
            row(row, widths);
        }
        y -= LINE / 2;
        for (var total : content.summary()) {
            if (y < MARGIN + 2 * LINE) {
                newPage();
            }
            line(total.label() + ": " + total.value());
        }
        page.close();
        numberPages();
        var out = new ByteArrayOutputStream();
        document.save(out);
        return out.toByteArray();
    }

    /** Szerokość kolumny zależy od najdłuższej treści, a całość wypełnia stronę. */
    private float[] columnWidths(ReportContent content) throws IOException {
        float[] widths = new float[content.columns().size()];
        float sum = 0;
        for (int i = 0; i < widths.length; i++) {
            widths[i] = width(content.columns().get(i), TEXT);
            for (var row : content.rows()) {
                widths[i] = Math.max(widths[i], width(row.get(i), TEXT));
            }
            widths[i] = Math.min(widths[i], WIDTH / 2) + 10;
            sum += widths[i];
        }
        for (int i = 0; i < widths.length; i++) {
            widths[i] *= WIDTH / sum;
        }
        return widths;
    }

    private void row(List<String> cells, float[] widths) throws IOException {
        float x = MARGIN;
        for (int i = 0; i < widths.length; i++) {
            text(x, TEXT, cells.get(i), widths[i] - 6);
            x += widths[i];
        }
        page.setStrokingColor(RULE);
        page.moveTo(MARGIN, y - 5);
        page.lineTo(MARGIN + WIDTH, y - 5);
        page.stroke();
        y -= LINE;
    }

    private void line(String value) throws IOException {
        text(MARGIN, TEXT, value, WIDTH);
        y -= LINE - 3;
    }

    private void text(float x, float size, String value, float maxWidth) throws IOException {
        page.beginText();
        page.setFont(font, size);
        page.newLineAtOffset(x, y);
        page.showText(fit(value, size, maxWidth));
        page.endText();
    }

    private String fit(String value, float size, float maxWidth) throws IOException {
        String safe = printable(value);
        if (width(safe, size) <= maxWidth) {
            return safe;
        }
        int end = safe.length();
        while (end > 0 && width(safe.substring(0, end) + "…", size) > maxWidth) {
            end = safe.offsetByCodePoints(end, -1);
        }
        return safe.substring(0, end) + "…";
    }

    private float width(String value, float size) throws IOException {
        return font.getStringWidth(printable(value)) / 1000 * size;
    }

    /** PDFBox rzuca błąd przy znaku, którego nie ma w czcionce. Zamieniamy go na znak zapytania. */
    private String printable(String value) {
        var out = new StringBuilder();
        value.codePoints().forEach(c -> {
            String character = Character.isISOControl(c) ? " " : Character.toString(c);
            try {
                font.encode(character);
                out.append(character);
            } catch (IOException | IllegalArgumentException e) {
                out.append('?');
            }
        });
        return out.toString();
    }

    private void newPage() throws IOException {
        if (page != null) {
            page.close();
        }
        var next = new PDPage(PDRectangle.A4);
        document.addPage(next);
        page = new PDPageContentStream(document, next);
        y = PDRectangle.A4.getHeight() - MARGIN - 10;
    }

    private void numberPages() throws IOException {
        List<PDPage> pages = new ArrayList<>();
        document.getPages().forEach(pages::add);
        for (int i = 0; i < pages.size(); i++) {
            try (var footer = new PDPageContentStream(document, pages.get(i), AppendMode.APPEND, true)) {
                footer.beginText();
                footer.setFont(font, 8);
                footer.newLineAtOffset(MARGIN, MARGIN - 10);
                footer.showText("Strona " + (i + 1) + " z " + pages.size());
                footer.endText();
            }
        }
    }

    @Override
    public void close() throws IOException {
        document.close();
    }
}
