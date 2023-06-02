package eu.europa.ec.leos.services.exception;

import java.time.LocalDateTime;

public class LeosException extends RuntimeException {
    private ErrorCodes errorCode;
    private LocalDateTime errorDate;

    public LeosException(final ErrorCodes errorCode, final String message) {
        super(message);
        this.errorCode = errorCode;
        errorDate = LocalDateTime.now();
    }

    @Override
    public String getMessage() {
        return "(" + errorCode.getCode() + "): " + super.getMessage();
    }

    public ErrorCodes getErrorCode() {
        return errorCode;
    }

    public LocalDateTime getErrorDate() {
        return errorDate;
    }
    
}
