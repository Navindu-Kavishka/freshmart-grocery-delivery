package com.freshmart.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorsTest {

    // old and new NIC formats
    @ParameterizedTest
    @ValueSource(strings = {"912345678V", "912345678v", "912345678X", "200012345678"})
    void validNicIsAccepted(String nic) {
        assertTrue(PatternValidator.nic().validate(nic).isValid());
    }

    // wrong NIC length or letter
    @ParameterizedTest
    @ValueSource(strings = {"12345678V", "9123456789V", "912345678A", "20001234567", "2000123456789"})
    void invalidNicIsRejected(String nic) {
        ValidationResult result = PatternValidator.nic().validate(nic);
        assertFalse(result.isValid());
        assertEquals("NIC must be 9 digits + V/X or 12 digits", result.getMessage());
    }

    // local and +94 phone formats
    @ParameterizedTest
    @ValueSource(strings = {"0771234567", "+94771234567", "0112345678"})
    void validPhoneIsAccepted(String phone) {
        assertTrue(PatternValidator.phone().validate(phone).isValid());
    }

    // wrong phone length or prefix
    @ParameterizedTest
    @ValueSource(strings = {"077123456", "07712345678", "0071234567", "94771234567", "077-1234567"})
    void invalidPhoneIsRejected(String phone) {
        assertFalse(PatternValidator.phone().validate(phone).isValid());
    }

    // password needs 8+ chars with a letter and a digit
    @ParameterizedTest
    @ValueSource(strings = {"abcd1234", "Admin@123", "1234567a"})
    void strongPasswordIsAccepted(String password) {
        assertTrue(PatternValidator.password().validate(password).isValid());
    }

    // weak passwords
    @ParameterizedTest
    @ValueSource(strings = {"abc1234", "abcdefgh", "12345678"})
    void weakPasswordIsRejected(String password) {
        assertFalse(PatternValidator.password().validate(password).isValid());
    }

    // email format
    @Test
    void emailFormatIsChecked() {
        assertTrue(PatternValidator.email().validate("nimal.perera@mail.lk").isValid());
        assertFalse(PatternValidator.email().validate("nimal@mail").isValid());
        assertFalse(PatternValidator.email().validate("nimal mail.lk").isValid());
    }

    // surrounding spaces are ignored
    @Test
    void valuesAreTrimmedBeforeMatching() {
        assertTrue(PatternValidator.phone().validate("  0771234567 ").isValid());
    }

    // null and blank fail pattern checks
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void missingValueFailsPatternAndRequiredChecks(String value) {
        assertFalse(PatternValidator.email().validate(value).isValid());
        ValidationResult required = new RequiredTextValidator("Full name").validate(value);
        assertFalse(required.isValid());
        assertEquals("Full name is required", required.getMessage());
    }
}
