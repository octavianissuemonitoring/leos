package eu.europa.ec.leos.services.dto.response;

import eu.europa.ec.leos.services.exception.LeosException;

import java.time.LocalDateTime;

public class LeosExceptionResponse {

    private final long errorCode;

    private final String message;

    private final LocalDateTime errorDate;

    public LeosExceptionResponse(final LeosException leosException) {
        this.errorCode = leosException.getErrorCode().getCode();
        this.message = leosException.getMessage();
        this.errorDate = leosException.getErrorDate();
    }


    public LeosExceptionResponse(long errorCode, String message, LocalDateTime errorDate) {
        this.errorCode = errorCode;
        this.message = message;
        this.errorDate = errorDate;
    }

    public long getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getErrorDate() {
        return errorDate;
    }
}
