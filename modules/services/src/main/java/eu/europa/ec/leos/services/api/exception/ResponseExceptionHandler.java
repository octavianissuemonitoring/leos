package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionResponse;
import eu.europa.ec.leos.rest.handlers.RestTemplateResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Arrays;

@ControllerAdvice
public class ResponseExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ResponseExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleException(Throwable ex) {
        String errorMessage = ex.getMessage();
        if (Arrays.stream(ex.getStackTrace()).findFirst().isPresent()) {
            LOG.error("Unexpected error occurred :" + Arrays.stream(ex.getStackTrace()).findFirst().get(), ex);
        }
        return new ResponseEntity<>("{\n\t'errorCode': " + ErrorCode.G001 + " , \n\t'message': '" + errorMessage + "'\n}",
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(LeosApiException.class)
    public ResponseEntity<ExceptionResponse> handleException(LeosApiException ex) {
        if (Arrays.stream(ex.getStackTrace()).findFirst().isPresent()) {
            LOG.error("Unexpected error occurred :" + Arrays.stream(ex.getStackTrace()).findFirst().get(), ex);
        }
        return new ResponseEntity<>(new ExceptionResponse(ex.getErrorCode().toString(), ex.getMessageKey(), ex.getType()),
                ex.getHttpStatus());
    }

    @ExceptionHandler(RestTemplateResponseException.class)
    public ResponseEntity<ExceptionResponse> handleException(RestTemplateResponseException ex) {
        if (Arrays.stream(ex.getStackTrace()).findFirst().isPresent()) {
            LOG.error("Unexpected error occurred :" + Arrays.stream(ex.getStackTrace()).findFirst().get(), ex);
        }
        return new ResponseEntity<>(ex.getResponse(), ex.getStatus());
    }

}
