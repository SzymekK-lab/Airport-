package pl.zsol.shared.error;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.HttpStatus;
import pl.zsol.shared.web.CorrelationIdFilter;

/** Wspólny format błędu REST. Pole fields zawiera błędy walidacji: nazwa pola i komunikat. */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String correlationId,
        Map<String, String> fields) {

    public static ApiError of(HttpStatusCode status, String message, String path, Map<String, String> fields) {
        HttpStatus known = HttpStatus.resolve(status.value());
        return new ApiError(Instant.now(), status.value(), known == null ? "ERROR" : known.name(),
                message, path, CorrelationIdFilter.current(), fields);
    }

    public static ApiError of(HttpStatusCode status, String message, String path) {
        return of(status, message, path, Map.of());
    }
}
