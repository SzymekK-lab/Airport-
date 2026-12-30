package pl.zsol.dashboard.report;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/** CSV dla polskiego Excela: UTF-8 ze znacznikiem BOM, średnik i koniec wiersza CRLF. */
final class CsvWriter {

    private static final String BOM = "\uFEFF";
    private static final Pattern NUMBER = Pattern.compile("-?\\d+(,\\d+)?");

    private CsvWriter() {
    }

    static byte[] write(ReportResponse report) {
        var content = report.content();
        var out = new StringBuilder(BOM);
        line(out, List.of("Raport", report.title()));
        line(out, List.of("Okres", report.periodText()));
        if (report.flightStatus() != null) {
            line(out, List.of("Status lotu", ReportGenerator.statusName(report.flightStatus())));
        }
        line(out, List.of("Liczba pozycji", Integer.toString(content.rows().size())));
        line(out, List.of("Uwagi", content.note()));
        out.append("\r\n");
        line(out, content.columns());
        content.rows().forEach(row -> line(out, row));
        if (!content.summary().isEmpty()) {
            out.append("\r\n");
            content.summary().forEach(t -> line(out, List.of(t.label(), t.value())));
        }
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static void line(StringBuilder out, List<String> cells) {
        out.append(cells.stream().map(CsvWriter::cell).collect(Collectors.joining(";"))).append("\r\n");
    }

    /** Tekst zaczynający się jak formuła dostaje apostrof, żeby Excel go nie wykonał. */
    static String cell(String value) {
        String safe = value;
        if (!value.isEmpty() && "=+-@\t\r\n".indexOf(value.charAt(0)) >= 0 && !NUMBER.matcher(value).matches()) {
            safe = "'" + value;
        }
        boolean quote = safe.chars().anyMatch(c -> c == ';' || c == '"' || c == '\n' || c == '\r');
        return quote ? '"' + safe.replace("\"", "\"\"") + '"' : safe;
    }
}
