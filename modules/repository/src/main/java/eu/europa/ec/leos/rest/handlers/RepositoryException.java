package eu.europa.ec.leos.rest.handlers;

import lombok.Getter;

@Getter
public class RepositoryException extends IllegalArgumentException {

    private final ExceptionResponse response;

    public RepositoryException(ExceptionResponse response) {
        super(response.getMessage() + "|" + response.getType());
        this.response = response;
    }

}
