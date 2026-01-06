package eu.europa.ec.leos.services.api.exception;

public class EntityManagementException extends LeosApiException {

    private static final ErrorCode ERROR_CODE = ErrorCode.EM001;

    public EntityManagementException(String messageKey) {
        super(ERROR_CODE, messageKey);
    }

}
