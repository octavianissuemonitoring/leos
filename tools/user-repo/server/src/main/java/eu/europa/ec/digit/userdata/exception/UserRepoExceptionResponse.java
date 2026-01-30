package eu.europa.ec.digit.userdata.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserRepoExceptionResponse {

    public enum ExceptionType {
        ERROR,
        WARNING
    }

    private String message;
    private String messageKey;
    private ExceptionType type;

    public UserRepoExceptionResponse(String message, ExceptionType type) {
        this.message = message;
        this.messageKey = message;
        this.type = type;
    }
}
