package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionType;
import org.springframework.http.HttpStatus;

public class ForbiddenException extends LeosApiException {
    private static final ErrorCode ERROR_CODE = ErrorCode.G001;
    private static final HttpStatus HTTP_STATUS = HttpStatus.FORBIDDEN;

    public ForbiddenException() {
        this("Operation not allowed");
    }

    public ForbiddenException(String messageKey) {
        super(ERROR_CODE, messageKey, ExceptionType.ERROR, HTTP_STATUS);
    }

}
