package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanCreditCheckTest {
    private static final String ACCOUNT_NUMBER = "ACC-1001";

    private final AccountService service = new AccountService();
    private final ClientController controller = new ClientController(service);

    @ParameterizedTest
    @CsvSource({
            "599, 500, 'Loan credit check passed'",
            "599, 500.01, 'Transaction denied: Credit score below 600 threshold for high-value requests.'",
            "600, 500.01, 'Loan credit check passed'"
    })
    void evaluatesLoanAtTheCreditThreshold(int score, double amount, String expected) {
        Account account = addAccount("Verified", score);

        assertEquals(expected, controller.handleLoanCreditCheck(ACCOUNT_NUMBER, amount));
        assertEquals(0.0, account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Closed", "Suspended", "Unverified"})
    void checksAccountStateBeforeInvalidStoredScore(String status) {
        addAccount(status, 299);

        assertEquals("Loan credit check failed: Account is not verified",
                controller.handleLoanCreditCheck(ACCOUNT_NUMBER, 600));
    }

    @ParameterizedTest
    @ValueSource(ints = {299, 851})
    void reportsInvalidStoredScore(int score) {
        addAccount("Verified", score);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> controller.handleLoanCreditCheck(ACCOUNT_NUMBER, 600));
        assertEquals("Invalid credit score. Score must be between 300 and 850.", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void rejectsInvalidRequestedAmount(double amount) {
        addAccount("Verified", 700);

        assertEquals("Loan credit check failed: Invalid amount",
                controller.handleLoanCreditCheck(ACCOUNT_NUMBER, amount));
    }

    @Test
    void reportsMissingAccount() {
        assertEquals("Loan credit check failed: Account not found",
                controller.handleLoanCreditCheck(ACCOUNT_NUMBER, 600));
    }

    private Account addAccount(String status, int score) {
        Account account = new Account(ACCOUNT_NUMBER, 0, status);
        account.setCreditScore(score);
        service.addAccount(account);
        return account;
    }
}
