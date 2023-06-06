package eu.europa.ec.leos.services.exception;

import static javax.servlet.http.HttpServletResponse.SC_BAD_REQUEST;
import static javax.servlet.http.HttpServletResponse.SC_INTERNAL_SERVER_ERROR;


/**
 * Error codes of various exception.
 * All errors are categorised in different ranges, as explained below.
 * If category is already defined, a new error code must be added within that range. Else, a new range can be defined.
 * <p>
 * Range [1000 to 1999], proposal errors
 * Range [1000 to 1999], proposal collaborators errors
 * Range [3000 to 3999], document errors
 * Range [4000 to 4999], permissions errors.
 * Range [6000 to 6999], contribution errors.
 */
public enum ErrorCodes {
    UNKNOWN_EXCEPTION(0, SC_INTERNAL_SERVER_ERROR),

    PROPOSAL_NOT_FOUND_EXCEPTION(1000, SC_INTERNAL_SERVER_ERROR),
    PROPOSAL_UPLOAD_NO_DOCUMENT_ID_VALIDATION_EXCEPTION(1001, SC_BAD_REQUEST),

    CONTRIBUTION_FAILED_TO_CREATE_CLONE_PROPOSAL(6000, SC_INTERNAL_SERVER_ERROR),

    USER_NOT_FOUND_EXCEPTION(2, SC_INTERNAL_SERVER_ERROR);

    /**
     * The LEOS error code.
     */
    private final long code;

    /**
     * The HTTP Status code.
     */
    private final int httpStatus;

    /**
     * Constructor.
     *
     * @param code the code
     */
    ErrorCodes(final long code, final int httpStatus) {
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public long getCode() {
        return code;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
