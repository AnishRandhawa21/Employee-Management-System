package com.employee.exception;

/**
 * Custom exception thrown when a database connection or SQL operation fails.
 * Wraps low-level SQLException or configuration errors into a clear, domain-specific exception.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
