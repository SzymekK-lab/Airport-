package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** 403: użytkownik ma rolę, ale nie ma prawa do tego konkretnego obiektu. */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
