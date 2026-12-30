package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** Bazowy błąd z kodem HTTP. W modułach używaj klas pochodnych. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
