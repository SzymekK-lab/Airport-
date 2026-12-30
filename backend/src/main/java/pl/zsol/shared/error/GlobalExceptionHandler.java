package pl.zsol.shared.error;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.TreeMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Jedyne miejsce zamiany wyjątków na odpowiedzi. Moduły tylko rzucają wyjątki z pakietu error. */
@RestControllerAdvice
class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler
    ResponseEntity<ApiError> handle(ApiException e, HttpServletRequest request) {
        return respond(e.status(), e.getMessage(), request);
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handle(MethodArgumentNotValidException e, HttpServletRequest request) {
        Map<String, String> fields = new TreeMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(ApiError.of(HttpStatus.BAD_REQUEST,
                "Popraw zaznaczone pola.", request.getRequestURI(), fields));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ApiError> handleUnreadable(Exception e, HttpServletRequest request) {
        return respond(HttpStatus.BAD_REQUEST, "Nieprawidłowy format danych.", request);
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handle(AccessDeniedException e, HttpServletRequest request) {
        return respond(HttpStatus.FORBIDDEN, "Brak uprawnień do tej operacji.", request);
    }

    /** Ograniczenia bazy (UNIQUE, EXCLUDE) są ostatnią ochroną przed równoczesnym zapisem. */
    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    ResponseEntity<ApiError> handleConflict(Exception e, HttpServletRequest request) {
        log.warn("Konflikt zapisu {}: {}", request.getRequestURI(), e.getClass().getSimpleName());
        return respond(HttpStatus.CONFLICT, "Dane kolidują z istniejącym zapisem. Odśwież widok i spróbuj ponownie.",
                request);
    }

    @ExceptionHandler
    ResponseEntity<ApiError> handleOther(Exception e, HttpServletRequest request) {
        if (e instanceof ErrorResponse known) {
            return respond(HttpStatus.valueOf(known.getStatusCode().value()), known.getBody().getDetail(), request);
        }
        log.error("Nieobsłużony błąd {}", request.getRequestURI(), e);
        return respond(HttpStatus.INTERNAL_SERVER_ERROR,
                "Wystąpił błąd serwera. Podaj administratorowi identyfikator zgłoszenia.", request);
    }

    private static ResponseEntity<ApiError> respond(HttpStatus status, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(ApiError.of(status, message, request.getRequestURI()));
    }
}
