package pl.zsol.dashboard.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import org.apache.pdfbox.Loader;
import org.junit.jupiter.api.Test;

class ReportFilesTest {

    @Test
    void csvCellsAreSafeInExcel() {
        assertThat(CsvWriter.cell("=1+1")).isEqualTo("'=1+1");
        assertThat(CsvWriter.cell("@SUM(A1)")).isEqualTo("'@SUM(A1)");
        assertThat(CsvWriter.cell("-cmd")).isEqualTo("'-cmd");
        assertThat(CsvWriter.cell("=A1;\"x\"")).isEqualTo("\"'=A1;\"\"x\"\"\"");
        assertThat(CsvWriter.cell("-12,50")).isEqualTo("-12,50");
        assertThat(CsvWriter.cell("Łódź")).isEqualTo("Łódź");
        assertThat(CsvWriter.cell("")).isEmpty();
    }

    @Test
    void pdfWithManyRowsHasAllOfThemOnNumberedPages() throws Exception {
        byte[] pdf = PdfWriter.write(report(IntStream.rangeClosed(1, 120)
                .mapToObj(i -> List.of("LOT-" + i + ".", "Świnoujście")).toList()));

        try (var document = Loader.loadPDF(pdf)) {
            assertThat(document.getNumberOfPages()).isGreaterThan(1);
        }
        assertThat(ReportTest.pdfText(pdf)).contains("LOT-1.", "LOT-120.", "Strona 1 z ", "Świnoujście");
    }

    @Test
    void pdfAcceptsLongAndUnknownCharacters() throws Exception {
        byte[] pdf = PdfWriter.write(report(List.of(List.of("a\nb", "漢字 " + "bardzo długi opis ".repeat(30)))));

        assertThat(ReportTest.pdfText(pdf)).contains("a b", "bardzo długi opis", "…");
    }

    private static ReportResponse report(List<List<String>> rows) {
        LocalDate day = LocalDate.of(2027, 1, 10);
        return new ReportResponse(UUID.randomUUID(), ReportType.FLIGHTS, "Loty", true, day, day, null,
                Instant.parse("2027-01-10T12:00:00Z"), "raport",
                new ReportContent(List.of("Lot", "Miasto"), rows, List.of(), "Uwaga"));
    }
}
