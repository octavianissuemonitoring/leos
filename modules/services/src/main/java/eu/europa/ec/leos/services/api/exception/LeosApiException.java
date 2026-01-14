package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionType;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class LeosApiException extends Exception {
    private final ErrorCode errorCode;
    private final String messageKey;
    private final ExceptionType type;
    private final HttpStatus httpStatus;

    public LeosApiException(ErrorCode errorCode, String messageKey) {
        super(messageKey);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.type = ExceptionType.ERROR;
        this.httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public LeosApiException(ErrorCode errorCode, String messageKey, ExceptionType type) {
        super(messageKey);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.type = type;
        this.httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public LeosApiException(ErrorCode errorCode, String messageKey, ExceptionType type, HttpStatus httpStatus) {
        super(messageKey);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.type = type;
        this.httpStatus = httpStatus;
    }
}
