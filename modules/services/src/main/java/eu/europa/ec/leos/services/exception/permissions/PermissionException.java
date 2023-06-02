package eu.europa.ec.leos.services.exception.permissions;

import eu.europa.ec.leos.services.exception.ErrorCodes;
import eu.europa.ec.leos.services.exception.LeosException;

public class PermissionException extends LeosException {

    public PermissionException(ErrorCodes errorCode, String message) {
        super(errorCode, message);
    }
}
