package pl.zsol.dashboard.overview;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DashboardController {

    private final DashboardService dashboard;

    DashboardController(DashboardService dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping("/api/v1/dashboard")
    @PreAuthorize("hasAnyRole('DIRECTOR', 'ADMINISTRATION')")
    DashboardResponse overview(@RequestParam(defaultValue = "TODAY") DashboardPeriod period) {
        return dashboard.overview(period);
    }
}
