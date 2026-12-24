package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Section E - TDD: "Client Credit Score Check".
 *
 * Written by Member 4 BEFORE the implementation exists (red phase).
 * Test IDs (TDD-xx) match the Test Plan in docs/member4/TDD_Test_Plan.md.
 * Boundary values come from Boundary Value Analysis on every band edge:
 *   299 | 300 ... 579 | 580 ... 669 | 670 ... 739 | 740 ... 799 | 800 ... 850 | 851
 */
@DisplayName("Section E - Client Credit Score Check (TDD)")
public class CreditScoreCheckerTest {

    private static final double D = 0.0001;
    private CreditScoreChecker checker;

    @BeforeEach
    void setUp() {
        checker = new CreditScoreChecker();
    }

    // ------------------------------------------------------------------
    // R1 - score validation
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R1 - score validation")
    class Validation {

        @ParameterizedTest(name = "TDD-01 score {0} is valid")
        @ValueSource(ints = {300, 301, 575, 849, 850})
        void validScores(int score) {
            assertTrue(checker.isValidScore(score));
        }

        @ParameterizedTest(name = "TDD-02 score {0} is invalid")
        @ValueSource(ints = {Integer.MIN_VALUE, -1, 0, 299, 851, 1000, Integer.MAX_VALUE})
        void invalidScores(int score) {
            assertFalse(checker.isValidScore(score));
        }
    }

    // ------------------------------------------------------------------
    // R2 - classification into rating bands
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R2 - classification")
    class Classification {

        @ParameterizedTest(name = "TDD-03 classify({0}) = {1}")
        @CsvSource({
                "300, POOR",       // lower bound of the whole range
                "450, POOR",       // nominal
                "579, POOR",       // upper edge of POOR
                "580, FAIR",       // lower edge of FAIR
                "669, FAIR",       // upper edge of FAIR (just below approval threshold)
                "670, GOOD",       // approval threshold
                "739, GOOD",
                "740, VERY_GOOD",
                "799, VERY_GOOD",
                "800, EXCELLENT",
                "850, EXCELLENT"   // upper bound of the whole range
        })
        void classifiesBandEdges(int score, CreditRating expected) {
            assertEquals(expected, checker.classify(score));
        }

        @ParameterizedTest(name = "TDD-04 classify({0}) throws IllegalArgumentException")
        @ValueSource(ints = {-50, 0, 299, 851, 999})
        void classifyRejectsInvalidScore(int score) {
            assertThrows(IllegalArgumentException.class, () -> checker.classify(score));
        }
    }

    // ------------------------------------------------------------------
    // R3 - eligibility (state-dependent: only "Verified" accounts qualify)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R3 - eligibility")
    class Eligibility {

        @Test
        @DisplayName("TDD-05 Verified + score 670 (threshold) -> eligible")
        void verifiedAtThresholdIsEligible() {
            assertTrue(checker.isEligibleForCredit(new Account("ACC-001", 500, "Verified"), 670));
        }

        @Test
        @DisplayName("TDD-06 Verified + score 669 (just below threshold) -> not eligible")
        void verifiedJustBelowThresholdIsNotEligible() {
            assertFalse(checker.isEligibleForCredit(new Account("ACC-001", 500, "Verified"), 669));
        }

        @Test
        @DisplayName("TDD-07 Verified + score 850 -> eligible")
        void verifiedMaxScoreIsEligible() {
            assertTrue(checker.isEligibleForCredit(new Account("ACC-001", 500, "Verified"), 850));
        }

        @Test
        @DisplayName("TDD-08 Verified + score 300 -> not eligible")
        void verifiedMinScoreIsNotEligible() {
            assertFalse(checker.isEligibleForCredit(new Account("ACC-001", 500, "Verified"), 300));
        }

        @ParameterizedTest(name = "TDD-09 status \"{0}\" + score 850 -> not eligible")
        @ValueSource(strings = {"Unverified", "Suspended", "Closed", "verified", ""})
        void nonVerifiedStatusIsNeverEligible(String status) {
            assertFalse(checker.isEligibleForCredit(new Account("ACC-001", 500, status), 850));
        }

        @Test
        @DisplayName("TDD-10 null status -> not eligible (no NullPointerException)")
        void nullStatusIsNotEligible() {
            assertFalse(checker.isEligibleForCredit(new Account("ACC-001", 500, null), 850));
        }

        @Test
        @DisplayName("TDD-11 null account -> IllegalArgumentException")
        void nullAccountThrows() {
            assertThrows(IllegalArgumentException.class, () -> checker.isEligibleForCredit(null, 700));
        }

        @ParameterizedTest(name = "TDD-12 Verified + invalid score {0} -> IllegalArgumentException")
        @ValueSource(ints = {299, 851})
        void invalidScoreThrows(int score) {
            Account a = new Account("ACC-001", 500, "Verified");
            assertThrows(IllegalArgumentException.class, () -> checker.isEligibleForCredit(a, score));
        }

        @Test
        @DisplayName("TDD-13 eligibility follows state transitions: Verified -> Suspended -> Verified (appeal)")
        void eligibilityFollowsStatusChanges() {
            Account a = new Account("ACC-001", 500, "Verified");
            assertTrue(checker.isEligibleForCredit(a, 750));
            a.updateStatus("Violation");
            assertFalse(checker.isEligibleForCredit(a, 750));
            a.updateStatus("Appeal");
            assertTrue(checker.isEligibleForCredit(a, 750));
            a.updateStatus("AdminAction");
            assertFalse(checker.isEligibleForCredit(a, 750));
        }
    }

    // ------------------------------------------------------------------
    // R4 - credit limit
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R4 - credit limit")
    class CreditLimit {

        @ParameterizedTest(name = "TDD-14 Verified, score {0} -> limit {1}")
        @CsvSource({
                "300, 0",
                "669, 0",
                "670, 1000",
                "739, 1000",
                "740, 5000",
                "799, 5000",
                "800, 10000",
                "850, 10000"
        })
        void limitPerBand(int score, double expectedLimit) {
            assertEquals(expectedLimit, checker.getCreditLimit(new Account("ACC-001", 500, "Verified"), score), D);
        }

        @ParameterizedTest(name = "TDD-15 status \"{0}\" with score 850 -> limit 0")
        @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
        void nonVerifiedGetsZeroLimit(String status) {
            assertEquals(0.0, checker.getCreditLimit(new Account("ACC-001", 500, status), 850), D);
        }

        @Test
        @DisplayName("TDD-16 limit does not depend on the balance")
        void limitIndependentOfBalance() {
            assertEquals(5000.0, checker.getCreditLimit(new Account("ACC-001", 0, "Verified"), 760), D);
            assertEquals(5000.0, checker.getCreditLimit(new Account("ACC-001", 1_000_000, "Verified"), 760), D);
        }

        @Test
        @DisplayName("TDD-17 null account / invalid score -> IllegalArgumentException")
        void invalidInputsThrow() {
            assertThrows(IllegalArgumentException.class, () -> checker.getCreditLimit(null, 700));
            assertThrows(IllegalArgumentException.class,
                    () -> checker.getCreditLimit(new Account("ACC-001", 500, "Verified"), 900));
        }
    }

    // ------------------------------------------------------------------
    // R5 - full check used by the GUI (never throws, returns a message)
    // ------------------------------------------------------------------
    @Nested
    @DisplayName("R5 - checkCredit result and GUI messages")
    class CheckCredit {

        @Test
        @DisplayName("TDD-18 approved GOOD")
        void approvedGood() {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, "Verified"), 700);
            assertTrue(r.isApproved());
            assertEquals(CreditRating.GOOD, r.getRating());
            assertEquals(1000.0, r.getCreditLimit(), D);
            assertEquals("Credit approved (GOOD): limit 1000.00", r.getMessage());
        }

        @Test
        @DisplayName("TDD-19 approved VERY_GOOD")
        void approvedVeryGood() {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, "Verified"), 740);
            assertTrue(r.isApproved());
            assertEquals(CreditRating.VERY_GOOD, r.getRating());
            assertEquals("Credit approved (VERY_GOOD): limit 5000.00", r.getMessage());
        }

        @Test
        @DisplayName("TDD-20 approved EXCELLENT")
        void approvedExcellent() {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, "Verified"), 850);
            assertTrue(r.isApproved());
            assertEquals(CreditRating.EXCELLENT, r.getRating());
            assertEquals(10000.0, r.getCreditLimit(), D);
            assertEquals("Credit approved (EXCELLENT): limit 10000.00", r.getMessage());
        }

        @Test
        @DisplayName("TDD-21 denied: score below threshold (rating still reported)")
        void deniedLowScore() {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, "Verified"), 669);
            assertFalse(r.isApproved());
            assertEquals(CreditRating.FAIR, r.getRating());
            assertEquals(0.0, r.getCreditLimit(), D);
            assertEquals("Credit denied: score 669 is below 670", r.getMessage());
        }

        @ParameterizedTest(name = "TDD-22 denied: account status {0}")
        @ValueSource(strings = {"Suspended", "Closed", "Unverified"})
        void deniedByStatus(String status) {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, status), 800);
            assertFalse(r.isApproved());
            assertEquals(0.0, r.getCreditLimit(), D);
            assertEquals("Credit denied: account is " + status, r.getMessage());
        }

        @ParameterizedTest(name = "TDD-23 invalid score {0} -> failure message, no exception")
        @ValueSource(ints = {299, 851, -1})
        void invalidScoreMessage(int score) {
            CreditCheckResult r = assertDoesNotThrow(
                    () -> checker.checkCredit(new Account("ACC-001", 500, "Verified"), score));
            assertFalse(r.isApproved());
            assertNull(r.getRating());
            assertEquals(0.0, r.getCreditLimit(), D);
            assertEquals("Credit check failed: score must be between 300 and 850", r.getMessage());
        }

        @Test
        @DisplayName("TDD-24 null account -> failure message, no exception")
        void nullAccountMessage() {
            CreditCheckResult r = assertDoesNotThrow(() -> checker.checkCredit(null, 700));
            assertFalse(r.isApproved());
            assertNull(r.getRating());
            assertEquals("Credit check failed: no account", r.getMessage());
        }

        @Test
        @DisplayName("TDD-25 check order: invalid score is reported before account status")
        void invalidScoreCheckedBeforeStatus() {
            CreditCheckResult r = checker.checkCredit(new Account("ACC-001", 500, "Suspended"), 900);
            assertEquals("Credit check failed: score must be between 300 and 850", r.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // R6 - no side effects
    // ------------------------------------------------------------------
    @Test
    @DisplayName("TDD-26 credit check does not change balance or status")
    void checkHasNoSideEffects() {
        Account a = new Account("ACC-001", 1234.56, "Verified");
        checker.checkCredit(a, 800);
        checker.isEligibleForCredit(a, 800);
        checker.getCreditLimit(a, 800);
        assertEquals(1234.56, a.getBalance(), D);
        assertEquals("Verified", a.getStatus());
    }
}
