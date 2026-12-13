package com.freshmart.validation;

import java.util.regex.Pattern;

// regex format check for a text field
public class PatternValidator implements Validator<String> {

    private final Pattern pattern;
    private final String message;

    public PatternValidator(String regex, String message) {
        this.pattern = Pattern.compile(regex);
        this.message = message;
    }

    // NIC: old 9 digits + V/X, or new 12 digits
    public static PatternValidator nic() {
        return new PatternValidator("^([0-9]{9}[VvXx]|[0-9]{12})$",
                "NIC must be 9 digits + V/X or 12 digits");
    }

    // email address format
    public static PatternValidator email() {
        return new PatternValidator("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$",
                "Enter a valid email address");
    }

    // Sri Lankan phone number: 0XXXXXXXXX or +94XXXXXXXXX
    public static PatternValidator phone() {
        return new PatternValidator("^(0|\\+94)[1-9][0-9]{8}$",
                "Contact number must be like 0771234567 or +94771234567");
    }

    // password: 8+ characters with a letter and a digit
    public static PatternValidator password() {
        return new PatternValidator("^(?=.*[A-Za-z])(?=.*[0-9]).{8,}$",
                "Password needs 8+ characters with a letter and a number");
    }

    // product ID: letters, digits or dashes
    public static PatternValidator productId() {
        return new PatternValidator("^[A-Za-z0-9-]{2,12}$",
                "Product ID must be 2-12 letters, digits or dashes");
    }

    // validate value matches pattern
    @Override
    public ValidationResult validate(String value) {
        if (value == null || !pattern.matcher(value.trim()).matches()) {
            return ValidationResult.error(message);
        }
        return ValidationResult.ok();
    }
}
