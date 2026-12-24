package org.example;

/**
 * Immutable result of a credit check, returned by {@link CreditScoreChecker#checkCredit(Account, int)}.
 * The GUI shows {@link #getMessage()} in the notification box.
 */
public final class CreditCheckResult {
    private final boolean approved;
    private final CreditRating rating;   // null when the score is invalid
    private final double creditLimit;    // 0 when not approved
    private final String message;

    public CreditCheckResult(boolean approved, CreditRating rating, double creditLimit, String message) {
        this.approved = approved;
        this.rating = rating;
        this.creditLimit = creditLimit;
        this.message = message;
    }

    public boolean isApproved()      { return approved; }
    public CreditRating getRating()  { return rating; }
    public double getCreditLimit()   { return creditLimit; }
    public String getMessage()       { return message; }

    @Override
    public String toString() {
        return "CreditCheckResult{approved=" + approved + ", rating=" + rating
                + ", creditLimit=" + creditLimit + ", message='" + message + "'}";
    }
}
