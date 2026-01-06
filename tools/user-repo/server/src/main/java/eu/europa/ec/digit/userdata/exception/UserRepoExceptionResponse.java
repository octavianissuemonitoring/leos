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
    private ExceptionType type;
}
