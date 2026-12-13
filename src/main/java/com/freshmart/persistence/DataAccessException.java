package com.freshmart.persistence;

// database error wrapped as unchecked
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
