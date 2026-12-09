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

    public boolean isValidScore(int score) {
        return score >= MIN_SCORE && score <= MAX_SCORE;
    }

    /** @throws IllegalArgumentException if the score is outside the valid range */
    public CreditRating classify(int score) {
        if (!isValidScore(score)) {
            throw new IllegalArgumentException("Score must be between 300 and 850");
        }
        if (score < 580) {
            return CreditRating.POOR;
        }
        if (score < APPROVAL_THRESHOLD) {
            return CreditRating.FAIR;
        }
        if (score < 740) {
            return CreditRating.GOOD;
        }
        if (score < 800) {
            return CreditRating.VERY_GOOD;
        }
        return CreditRating.EXCELLENT;
    }

    /** @throws IllegalArgumentException if the account is missing or the score is invalid */
    public boolean isEligibleForCredit(Account account, int score) {
        if (account == null) {
            throw new IllegalArgumentException("Account is required");
        }
        if (!isValidScore(score)) {
            throw new IllegalArgumentException("Score must be between 300 and 850");
        }
        return "Verified".equals(account.getStatus()) && score >= APPROVAL_THRESHOLD;
    }

    /** @throws IllegalArgumentException if the account is missing or the score is invalid */
    public double getCreditLimit(Account account, int score) {
        if (!isEligibleForCredit(account, score)) {
            return 0.0;
        }
        switch (classify(score)) {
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

    /** Returns a result for the dashboard, including a message for invalid input. */
    public CreditCheckResult checkCredit(Account account, int score) {
        if (account == null) {
            return new CreditCheckResult(false, null, 0.0, "Credit check failed: no account");
        }
        if (!isValidScore(score)) {
            return new CreditCheckResult(false, null, 0.0,
                    "Credit check failed: score must be between 300 and 850");
        }

        CreditRating rating = classify(score);
        String status = account.getStatus();
        if (!"Verified".equals(status)) {
            return new CreditCheckResult(false, rating, 0.0, "Credit denied: account is " + status);
        }
        if (score < APPROVAL_THRESHOLD) {
            return new CreditCheckResult(false, rating, 0.0,
                    "Credit denied: score " + score + " is below " + APPROVAL_THRESHOLD);
        }

        double limit = getCreditLimit(account, score);
        String message = String.format(Locale.US, "Credit approved (%s): limit %.2f", rating, limit);
        return new CreditCheckResult(true, rating, limit, message);
    }
}
