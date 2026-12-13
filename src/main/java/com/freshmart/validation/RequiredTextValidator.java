package com.freshmart.validation;

// required text field check
public class RequiredTextValidator implements Validator<String> {

    private final String fieldName;

    public RequiredTextValidator(String fieldName) {
        this.fieldName = fieldName;
    }

    // validate text is not blank
    @Override
    public ValidationResult validate(String value) {
        if (value == null || value.isBlank()) {
            return ValidationResult.error(fieldName + " is required");
        }
        return ValidationResult.ok();
    }
}
