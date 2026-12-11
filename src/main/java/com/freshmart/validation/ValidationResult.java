package com.freshmart.validation;

// outcome of a field check
public final class ValidationResult {

    private static final ValidationResult OK = new ValidationResult(true, "");

    private final boolean valid;
    private final String message;

    private ValidationResult(boolean valid, String message) {
        this.valid = valid;
        this.message = message;
    }

    // passed result
    public static ValidationResult ok() {
        return OK;
    }

    // failed result with message
    public static ValidationResult error(String message) {
        return new ValidationResult(false, message);
    }

    // result getters
    public boolean isValid() {
        return valid;
    }

    public String getMessage() {
        return message;
    }
}
