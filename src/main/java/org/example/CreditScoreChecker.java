package org.example;

/** Credit eligibility for a requested transaction amount. */
public final class CreditScoreChecker {
    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final int HIGH_VALUE_MIN_SCORE = 600;
    private static final double LOW_VALUE_LIMIT = 500.0;

    private CreditScoreChecker() {
    }

    public static boolean isAllowed(int creditScore, double amount, String accountStatus) {
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        return amount <= LOW_VALUE_LIMIT || creditScore >= HIGH_VALUE_MIN_SCORE;
    }
}
