package org.example;

import java.util.Locale;

/**
 * Evaluates credit eligibility, rating, and limits without changing the account.
 */
public class CreditScoreChecker {

    public static final int MIN_SCORE = 300;
    public static final int MAX_SCORE = 850;
    public static final int APPROVAL_THRESHOLD = 670;

    public static final double LIMIT_GOOD = 1000.00;
    public static final double LIMIT_VERY_GOOD = 5000.00;
    public static final double LIMIT_EXCELLENT = 10000.00;

    private static final int FAIR_MIN_SCORE = 580;
    private static final int VERY_GOOD_MIN_SCORE = 740;
    private static final int EXCELLENT_MIN_SCORE = 800;
    private static final String VERIFIED_STATUS = "Verified";
    private static final String INVALID_SCORE_MESSAGE =
            "score must be between " + MIN_SCORE + " and " + MAX_SCORE;

    public boolean isValidScore(int score) {
        return score >= MIN_SCORE && score <= MAX_SCORE;
    }

    /** @throws IllegalArgumentException if the score is outside the valid range */
    public CreditRating classify(int score) {
        if (!isValidScore(score)) {
            throw new IllegalArgumentException(INVALID_SCORE_MESSAGE);
        }
        return classifyValidScore(score);
    }

    /** @throws IllegalArgumentException if the account is missing or the score is invalid */
    public boolean isEligibleForCredit(Account account, int score) {
        if (account == null) {
            throw new IllegalArgumentException("Account is required");
        }
        if (!isValidScore(score)) {
            throw new IllegalArgumentException(INVALID_SCORE_MESSAGE);
        }
        return VERIFIED_STATUS.equals(account.getStatus()) && score >= APPROVAL_THRESHOLD;
    }

    /** @throws IllegalArgumentException if the account is missing or the score is invalid */
    public double getCreditLimit(Account account, int score) {
        if (!isEligibleForCredit(account, score)) {
            return 0.0;
        }
        return limitForRating(classifyValidScore(score));
    }

    /** Returns a result for the dashboard, including a message for invalid input. */
    public CreditCheckResult checkCredit(Account account, int score) {
        if (account == null) {
            return new CreditCheckResult(false, null, 0.0, "Credit check failed: no account");
        }
        if (!isValidScore(score)) {
            return new CreditCheckResult(false, null, 0.0,
                    "Credit check failed: " + INVALID_SCORE_MESSAGE);
        }

        CreditRating rating = classifyValidScore(score);
        String status = account.getStatus();
        if (!VERIFIED_STATUS.equals(status)) {
            return new CreditCheckResult(false, rating, 0.0, "Credit denied: account is " + status);
        }
        if (score < APPROVAL_THRESHOLD) {
            return new CreditCheckResult(false, rating, 0.0,
                    "Credit denied: score " + score + " is below " + APPROVAL_THRESHOLD);
        }

        double limit = limitForRating(rating);
        String message = String.format(Locale.US, "Credit approved (%s): limit %.2f", rating, limit);
        return new CreditCheckResult(true, rating, limit, message);
    }

    private static CreditRating classifyValidScore(int score) {
        if (score < FAIR_MIN_SCORE) {
            return CreditRating.POOR;
        }
        if (score < APPROVAL_THRESHOLD) {
            return CreditRating.FAIR;
        }
        if (score < VERY_GOOD_MIN_SCORE) {
            return CreditRating.GOOD;
        }
        if (score < EXCELLENT_MIN_SCORE) {
            return CreditRating.VERY_GOOD;
        }
        return CreditRating.EXCELLENT;
    }

    private static double limitForRating(CreditRating rating) {
        switch (rating) {
            case GOOD:
                return LIMIT_GOOD;
            case VERY_GOOD:
                return LIMIT_VERY_GOOD;
            case EXCELLENT:
                return LIMIT_EXCELLENT;
            default:
                return 0.0;
        }
    }
}
