package com.webtrak.employee.exception;

/**
 * TODO: throw when entity not found (employee, leave request, time log).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
