package com.webtrak.employee.exception;

/**
 * TODO: throw from business logic (e.g. intern applying leave, balance &lt; -3, time log rules).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
