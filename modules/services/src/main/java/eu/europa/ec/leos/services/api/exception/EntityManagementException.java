package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionType;
import org.springframework.http.HttpStatus;

public class EntityManagementException extends LeosApiException {

    private static final ErrorCode ERROR_CODE = ErrorCode.EM001;

    public EntityManagementException(String messageKey) {
        super(ERROR_CODE, messageKey);
    }

    public EntityManagementException(String messageKey, HttpStatus httpStatus) {
        super(ERROR_CODE, messageKey, ExceptionType.ERROR, httpStatus);
    }
}
