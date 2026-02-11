package eu.europa.ec.digit.userdata.exception;

/**
 * Exception thrown when there was a conflict found while checking a pre-condition
 * - e.g. user or entity with the same name already exists
 */
public class ConflictException extends RuntimeException {
    public ConflictException() {
    }

    public ConflictException(String message) {
        super(message);
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause);
    }

    public ConflictException(Throwable cause) {
        super(cause);
    }
}
