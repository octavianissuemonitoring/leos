package eu.europa.ec.leos.repository.handlers;

import eu.europa.ec.leos.repository.services.DocumentServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import eu.europa.ec.leos.repository.controllers.response.ExceptionResponse;
import eu.europa.ec.leos.repository.exceptions.RepositoryException;

@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> dataNotFoundExceptionHandling(ResponseStatusException exception) {
        LOG.error("dataNotFoundExceptionHandling: ", exception);
        return new ResponseEntity<>(new ExceptionResponse(exception.getMessage(), ExceptionResponse.ExceptionType.WARNING),exception.getStatus());
    }

    @ExceptionHandler(RepositoryException.class)
    public ResponseEntity<?> repositoryExceptionHandling(RepositoryException exception) {
        LOG.error("repositoryExceptionHandling: ", exception);
        return new ResponseEntity<>(new ExceptionResponse(exception.getName() + " " + exception.getCode().getDetail(),
                ExceptionResponse.ExceptionType.ERROR),HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> globalExceptionHandling(Exception exception) {
        LOG.error("globalExceptionHandling: ", exception);
        return new ResponseEntity<>(new ExceptionResponse(exception.getMessage(),
                ExceptionResponse.ExceptionType.ERROR), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
