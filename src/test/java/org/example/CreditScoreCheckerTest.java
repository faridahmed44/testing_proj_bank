package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CreditScoreCheckerTest {
    @ParameterizedTest
    @CsvSource({
            "300, 100.00, true",
            "850, 600.00, true",
            "400, 100.00, true",
            "599, 500.00, true",
            "599, 500.01, false",
            "600, 500.01, true"
    })
    void checksScoreAndAmountBoundaries(int score, double amount, boolean expected) {
        assertEquals(expected, CreditScoreChecker.isAllowed(score, amount, "Verified"));
    }

    @ParameterizedTest
    @ValueSource(ints = {299, 851})
    void rejectsInvalidScoreWithRequiredMessage(int score) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> CreditScoreChecker.isAllowed(score, 100, "Verified"));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
    }

    @ParameterizedTest
    @CsvSource({"Closed, 700", "Suspended, 700", "Closed, 299", "Suspended, 851", "Unverified, 700"})
    void restrictedStateDeniesBeforeScoreValidation(String status, int score) {
        assertFalse(CreditScoreChecker.isAllowed(score, 600, status));
    }
}
