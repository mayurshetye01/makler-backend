package com.realestate.integration.onoffice;

public class OnOfficeException extends RuntimeException {
    public OnOfficeException(String message) {
        super(message);
    }

    public OnOfficeException(String message, Throwable cause) {
        super(message, cause);
    }
}

