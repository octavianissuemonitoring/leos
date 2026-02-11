package eu.europa.ec.digit.userdata.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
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
        final String message = e.getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(new UserRepoExceptionResponse(
                message,
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<UserRepoExceptionResponse> onConflict(ConflictException e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new UserRepoExceptionResponse(
                e.getMessage(),
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<UserRepoExceptionResponse> onNotFound(NotFoundException e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new UserRepoExceptionResponse(
                e.getMessage(),
                UserRepoExceptionResponse.ExceptionType.ERROR));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> onException(Exception e) {
        log.error(e.getMessage(), e);
        return ResponseEntity.internalServerError().body(e.getMessage());
    }
}
