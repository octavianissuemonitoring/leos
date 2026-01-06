package eu.europa.ec.leos.services.api.exception;

import eu.europa.ec.leos.rest.handlers.ExceptionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExceptionResponse {

    private String errorCode;
    private String messageKey;
    private ExceptionType type;
}
