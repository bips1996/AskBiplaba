package com.askbiplaba.exception;

/**
 * Exception thrown when LinkedIn data processing fails
 */
public class LinkedInDataException extends RuntimeException {
    
    public LinkedInDataException(String message) {
        super(message);
    }
    
    public LinkedInDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
