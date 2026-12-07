package com.library.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Functional (black-box) tests for FineCalculator.
 * Technique: boundary value analysis around the due date
 * (one day before, on the due date, one day after).
 * Fine rate used in the tests: 5 per day.
 */
class FineCalculatorTest {

    private final FineCalculator calculator = new FineCalculator(5);
    private final LocalDate dueDate = LocalDate.of(2026, 12, 10);

    @Test
    @DisplayName("TC-F01: returned one day before the due date -> fine is 0")
    void returnedBeforeDueDate() {
        assertEquals(0, calculator.calculateFine(dueDate, LocalDate.of(2026, 12, 9)));
    }

    @Test
    @DisplayName("TC-F02: returned on the due date -> fine is 0")
    void returnedOnDueDate() {
        assertEquals(0, calculator.calculateFine(dueDate, dueDate));
    }

    @Test
    @DisplayName("TC-F03: returned one day late -> fine is 5")
    void returnedOneDayLate() {
        assertEquals(5, calculator.calculateFine(dueDate, LocalDate.of(2026, 12, 11)));
    }
}
