package org.example;

/** Credit eligibility for a requested transaction amount. */
public final class CreditScoreChecker {
    private CreditScoreChecker() {
    }

    public static boolean isAllowed(int creditScore, double amount, String accountStatus) {
        throw new UnsupportedOperationException("Credit score check is not implemented");
    }
}
