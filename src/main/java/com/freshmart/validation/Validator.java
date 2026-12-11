package com.freshmart.validation;

// field validator
public interface Validator<T> {

    // validate value
    ValidationResult validate(T value);
}
