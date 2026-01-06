package eu.europa.ec.leos.services.api.exception;

public class CreateMilestoneException extends LeosApiException {

    private static final long serialVersionUID = 1644366742521353920L;
    private final static ErrorCode ERROR_CODE = ErrorCode.CM001;
    private final static String MESSAGE_KEY = "page.milestone.already.exist.for.this.major.version.error";

    public CreateMilestoneException() {
        super(ERROR_CODE, MESSAGE_KEY);
    }

}
