package com.askbiplaba.exception;

/**
 * Exception thrown when portfolio data fetching or parsing fails
 */
public class PortfolioFetchException extends RuntimeException {
    
    public PortfolioFetchException(String message) {
        super(message);
    }
    
    public PortfolioFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
