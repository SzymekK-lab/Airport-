package pl.zsol.security.api;

/**
 * @param incidents     zgłoszone w okresie
 * @param openIncidents niezamknięte w tej chwili
 */
public record SecurityStats(long incidents, long openIncidents) {
}
