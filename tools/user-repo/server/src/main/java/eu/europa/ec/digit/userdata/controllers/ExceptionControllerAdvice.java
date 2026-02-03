package eu.europa.ec.digit.userdata.controllers;

import eu.europa.ec.digit.userdata.exception.UserRepoExceptionResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class ExceptionControllerAdvice {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<UserRepoExceptionResponse> onIllegalArgument(IllegalArgumentException e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.badRequest().body(new UserRepoExceptionResponse(
                e.getMessage(),
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<UserRepoExceptionResponse> onValidationError(BindException e) {
        log.error(e.getMessage(), e);
        final String joinedMessage = e.getAllErrors().stream().map(DefaultMessageSourceResolvable::getDefaultMessage).collect(Collectors.joining());
        return ResponseEntity.badRequest().body(new UserRepoExceptionResponse(
                joinedMessage,
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> onException(Exception e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}
