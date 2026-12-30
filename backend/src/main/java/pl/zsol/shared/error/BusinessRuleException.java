package pl.zsol.shared.error;

import org.springframework.http.HttpStatus;

/** 422: operacja niedozwolona przez regułę biznesową, np. zamknięte okno odprawy. */
public class BusinessRuleException extends ApiException {
    public BusinessRuleException(String message) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
