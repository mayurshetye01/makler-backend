package com.realestate.integration.skribble;

public class SkribbleException extends RuntimeException {
    public SkribbleException(String message) {
        super(message);
    }

    public SkribbleException(String message, Throwable cause) {
        super(message, cause);
    }
}

