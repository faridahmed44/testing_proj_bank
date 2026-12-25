package org.example;

/** Credit eligibility for a requested transaction amount. */
public final class CreditScoreChecker {
    private CreditScoreChecker() {
    }

    public static boolean isAllowed(int creditScore, double amount, String accountStatus) {
        if (!"Verified".equals(accountStatus)) {
            return false;
        }
        if (creditScore < 300 || creditScore > 850) {
            throw new IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.");
        }
        return amount <= 500.0 || creditScore >= 600;
    }
}
