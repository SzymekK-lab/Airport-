package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** 404: obiekt nie istnieje. */
public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
