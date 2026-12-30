package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** 401: brak ważnej sesji albo błędne dane logowania. */
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
