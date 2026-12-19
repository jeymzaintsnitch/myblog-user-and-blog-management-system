package com.taguig.pup.exception;

public class InvalidReferenceException extends RuntimeException {
    private final String field;

    public InvalidReferenceException(final String field, final String message) {
        super(message);
        this.field = field;
    }

    public String getField() {
        return field;
    }
}
