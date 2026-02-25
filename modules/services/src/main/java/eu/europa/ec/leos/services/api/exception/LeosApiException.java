package eu.europa.ec.leos.services.api.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class LeosApiException extends Exception {
    private final HttpStatus httpStatus;


    public LeosApiException(String messageKey) {
        super(messageKey);
        this.httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public LeosApiException(String messageKey, HttpStatus httpStatus) {
        super(messageKey);
        this.httpStatus = httpStatus;
    }

}
