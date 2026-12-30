package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** 409: kolizja danych, np. zajęte miejsce albo powtórzony numer. */
public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
