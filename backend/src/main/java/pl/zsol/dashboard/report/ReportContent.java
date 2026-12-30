package pl.zsol.dashboard.report;

import java.util.List;

/**
 * Gotowe zestawienie. Ekran, CSV i PDF powstają z tego samego obiektu, więc zawsze się zgadzają.
 *
 * @param summary sumy pod tabelą
 * @param note    wyjaśnienie zakresu danych
 */
record ReportContent(List<String> columns, List<List<String>> rows, List<Total> summary, String note) {

    record Total(String label, String value) {
    }
}
