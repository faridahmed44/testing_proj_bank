package org.example;

/**
 * Section E - TDD: "Client Credit Score Check".
 *
 * STUB CODE (written by Member 4, TDD red phase).
 * Every method below intentionally throws UnsupportedOperationException so that
 * CreditScoreCheckerTest fails (RED). Member 5 replaces the bodies with the real
 * implementation until all tests pass (GREEN), then refactors.
 *
 * Specification (see docs/member4/TDD_Test_Plan.md for full details):
 *  R1  A valid credit score is an integer in [300, 850]; anything else is invalid.
 *  R2  classify(score) maps a valid score to a CreditRating band:
 *        300-579 POOR | 580-669 FAIR | 670-739 GOOD | 740-799 VERY_GOOD | 800-850 EXCELLENT
 *      An invalid score throws IllegalArgumentException.
 *  R3  isEligibleForCredit(account, score) is true only if the account status is
 *      exactly "Verified" AND score >= 670. Null account or invalid score throws
 *      IllegalArgumentException.
 *  R4  getCreditLimit(account, score): 0 if not eligible, otherwise
 *        GOOD 1000.00 | VERY_GOOD 5000.00 | EXCELLENT 10000.00
 *  R5  checkCredit(account, score) never throws; it returns a CreditCheckResult with
 *      one of these exact messages (amounts formatted with 2 decimals, Locale.US):
 *        null account   -> "Credit check failed: no account"
 *        invalid score  -> "Credit check failed: score must be between 300 and 850"
 *        not Verified   -> "Credit denied: account is <status>"
 *        score < 670    -> "Credit denied: score <score> is below 670"
 *        approved       -> "Credit approved (<RATING>): limit <limit>"   e.g. "Credit approved (GOOD): limit 1000.00"
 *      Checks are applied in the order listed above.
 *  R6  A credit check never changes the account balance or status.
 */
public class CreditScoreChecker {

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 850;
    public static final int APPROVAL_THRESHOLD = 670;

    public static final double LIMIT_GOOD = 1000.00;
    public static final double LIMIT_VERY_GOOD = 5000.00;
    public static final double LIMIT_EXCELLENT = 10000.00;

    /** R1 */
    public boolean isValidScore(int score) {
        throw new UnsupportedOperationException("TODO (Member 5): implement isValidScore - TDD green phase");
    }

    /** R2 */
    public CreditRating classify(int score) {
        throw new UnsupportedOperationException("TODO (Member 5): implement classify - TDD green phase");
    }

    /** R3 */
    public boolean isEligibleForCredit(Account account, int score) {
        throw new UnsupportedOperationException("TODO (Member 5): implement isEligibleForCredit - TDD green phase");
    }

    /** R4 */
    public double getCreditLimit(Account account, int score) {
        throw new UnsupportedOperationException("TODO (Member 5): implement getCreditLimit - TDD green phase");
    }

    /** R5 */
    public CreditCheckResult checkCredit(Account account, int score) {
        throw new UnsupportedOperationException("TODO (Member 5): implement checkCredit - TDD green phase");
    }
}
