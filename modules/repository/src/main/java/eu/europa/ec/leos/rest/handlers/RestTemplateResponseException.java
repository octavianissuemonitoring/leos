package eu.europa.ec.leos.rest.handlers;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Exception enriched with response details.
 */
@Getter
public class RestTemplateResponseException extends IllegalArgumentException {

    private final ExceptionResponse response;
    private final HttpStatus status;

    public RestTemplateResponseException(ExceptionResponse response, HttpStatus status) {
        super(response.getMessage() + "|" + response.getType());
        this.response = response;
        this.status = status;
    }

}
