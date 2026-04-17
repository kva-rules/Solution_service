package com.cognizant.Solution_service.exception;

public class AlreadyApprovedException extends RuntimeException {

    public AlreadyApprovedException(String message) {
        super(message);
    }

    public AlreadyApprovedException(String message, Throwable cause) {
        super(message, cause);
    }
}
