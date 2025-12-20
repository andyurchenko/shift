package org.application;

public class ApplicationException extends RuntimeException {
    private final String errorMessage;

    public ApplicationException(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
