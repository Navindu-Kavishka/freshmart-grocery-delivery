package com.freshmart.validation;

import java.util.List;

// failed input checks with all error messages
public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join("\n", errors));
        this.errors = List.copyOf(errors);
    }

    public ValidationException(String error) {
        this(List.of(error));
    }

    // error messages for the form
    public List<String> getErrors() {
        return errors;
    }
}
