package com.library.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Functional (black-box) tests for IsbnValidator.
 * Technique: equivalence partitioning (valid ISBN-10, valid ISBN-13,
 * wrong checksum, wrong length).
 */
class IsbnValidatorTest {

    @Test
    @DisplayName("TC-I01: valid ISBN-10 is accepted")
    void validIsbn10() {
        assertTrue(IsbnValidator.isValid("0306406152"));
    }

    @Test
    @DisplayName("TC-I02: valid ISBN-13 is accepted")
    void validIsbn13() {
        assertTrue(IsbnValidator.isValid("9780306406157"));
    }

    @Test
    @DisplayName("TC-I03: ISBN-13 with wrong checksum digit is rejected")
    void wrongChecksumIsRejected() {
        assertFalse(IsbnValidator.isValid("9780306406158"));
    }

    @Test
    @DisplayName("TC-I04: input with wrong length is rejected")
    void wrongLengthIsRejected() {
        assertFalse(IsbnValidator.isValid("12345"));
    }
}
