package eu.europa.ec.digit.leos.pilot.export.exception;

public class ToolboxServiceException extends Exception {
    private final ToolboxServiceExceptionType type;

    public ToolboxServiceException(String message, ToolboxServiceExceptionType type) {
        super(message);
        this.type = type;
    }

    public ToolboxServiceException(ToolboxServiceExceptionType type) {
        this(String.format("Error processing file (reason: %s)", type.name()), type);
    }

    public enum ToolboxServiceExceptionType {
        INVALID_IMPORT_OPTIONS,
        CONVERTER_ERROR;
    }

    public static ToolboxServiceException createInvalidImportOptionsException() {
        return new ToolboxServiceException(ToolboxServiceExceptionType.INVALID_IMPORT_OPTIONS);
    }
}
