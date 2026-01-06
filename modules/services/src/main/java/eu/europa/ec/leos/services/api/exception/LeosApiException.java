package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionType;
import lombok.Getter;

@Getter
public class LeosApiException extends Exception {
    private final ErrorCode errorCode;
    private final String messageKey;
    private final ExceptionType type;

    public LeosApiException(ErrorCode errorCode, String messageKey) {
        super(messageKey);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.type = ExceptionType.ERROR;
    }

    public LeosApiException(ErrorCode errorCode, String messageKey, ExceptionType type) {
        super(messageKey);
        this.errorCode = errorCode;
        this.messageKey = messageKey;
        this.type = type;
    }
}
