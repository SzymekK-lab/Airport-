package pl.zsol.dashboard.report;

record ReportTypeResponse(ReportType type, String title, boolean periodic, boolean flightStatusFilter) {

    static ReportTypeResponse of(ReportType t) {
        return new ReportTypeResponse(t, t.title(), t.periodic(), t.flightStatusFilter());
    }
}
