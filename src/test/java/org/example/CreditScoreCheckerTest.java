package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Section E - TDD: "Client Credit Score Check" (updated transaction & loan guidelines).
 *
 * Rules verified (see docs/member4/TDD_Test_Plan.md):
 *  R1  Closed, Suspended, and Unverified (and any non-"Verified") accounts are rejected
 *      BEFORE credit-score validation.
 *  R2  For Verified accounts, scores outside [300, 850] throw IllegalArgumentException
 *      with message: "Invalid credit score. Score must be between 300 and 850."
 *  R3  With a valid score (300-850), requests up to $500.00 pass the credit check.
 *  R4  Requests above $500.00 require a credit score of at least 600.
 */
@DisplayName("Section E - Client Credit Score Check (TDD)")
class CreditScoreCheckerTest {

    private static final String INVALID_SCORE_MSG =
            "Invalid credit score. Score must be between 300 and 850.";

    // ------------------------------------------------------------------
    // R3 & R4 - Score and amount threshold boundaries (Verified accounts)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R3 & R4 - Score and amount boundaries")
    class ScoreAndAmountBoundaries {

        @ParameterizedTest(name = "TDD-01 score={0}, amount={1} -> {2}")
        @CsvSource({
                "300, 100.00, true",   // lower score bound, low value
                "300, 500.00, true",   // lower score bound, exact $500 boundary
                "300, 500.01, false",  // lower score bound, just above $500 -> denied
                "400, 100.00, true",   // nominal low score, low value
                "599, 500.00, true",   // just below 600, exact $500 boundary -> allowed
                "599, 500.01, false",  // just below 600, just above $500 -> denied
                "600, 500.00, true",   // exact 600 threshold, exact $500 boundary
                "600, 500.01, true",   // exact 600 threshold, just above $500 -> allowed
                "850, 500.00, true",   // upper score bound, exact $500 boundary
                "850, 600.00, true"    // upper score bound, high value -> allowed
        })
        void checksScoreAndAmountBoundaries(int score, double amount, boolean expected) {
            assertEquals(expected, CreditScoreChecker.isAllowed(score, amount, "Verified"));
        }
    }

    // ------------------------------------------------------------------
    // R2 - Invalid credit score range on Verified accounts
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R2 - Invalid credit score validation")
    class InvalidScoreValidation {

        @ParameterizedTest(name = "TDD-02 Verified + invalid score {0} (low amount) throws required message")
        @ValueSource(ints = {Integer.MIN_VALUE, -1, 0, 299, 851, 1000, Integer.MAX_VALUE})
        void rejectsInvalidScoreLowAmount(int score) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> CreditScoreChecker.isAllowed(score, 100.00, "Verified"));
            assertEquals(INVALID_SCORE_MSG, error.getMessage());
        }

        @ParameterizedTest(name = "TDD-03 Verified + invalid score {0} (high amount) throws required message")
        @ValueSource(ints = {299, 851})
        void rejectsInvalidScoreHighAmount(int score) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> CreditScoreChecker.isAllowed(score, 600.00, "Verified"));
            assertEquals(INVALID_SCORE_MSG, error.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // R1 - Restricted states rejected BEFORE score validation
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R1 - Restricted states denied before score validation")
    class RestrictedStatePrecedence {

        @ParameterizedTest(name = "TDD-04 status={0}, score={1} -> false (no exception)")
        @CsvSource({
                "Closed, 700",
                "Suspended, 700",
                "Unverified, 700",
                "Closed, 299",
                "Closed, 851",
                "Suspended, 299",
                "Suspended, 851",
                "Unverified, 299",
                "Unverified, 851",
                "verified, 700",
                "'', 700"
        })
        void restrictedStateDeniesBeforeScoreValidation(String status, int score) {
            assertFalse(CreditScoreChecker.isAllowed(score, 600.00, status));
        }

        @Test
        @DisplayName("TDD-05 null status -> false (no NullPointerException or score exception)")
        void nullStatusDeniesSafely() {
            assertFalse(CreditScoreChecker.isAllowed(299, 600.00, null));
            assertFalse(CreditScoreChecker.isAllowed(700, 100.00, null));
        }
    }
}
