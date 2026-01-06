package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.exception.UserRepoExceptionResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExceptionControllerAdvice {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<UserRepoExceptionResponse> onIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(new UserRepoExceptionResponse(
                e.getMessage(),
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<UserRepoExceptionResponse> onValidationError(BindException e) {
        return ResponseEntity.badRequest().body(new UserRepoExceptionResponse(
                e.getMessage(),
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> onException(Exception e) {
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}
