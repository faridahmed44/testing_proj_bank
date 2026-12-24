package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class TransactionProcessorTest {
    @ParameterizedTest   // amount, balance, status, creditScore, expected
    @CsvSource({
            "100,    1000, Closed,    700, false",   // D1 true
            "0,      1000, Verified,  700, false",   // D2 true
            "100.01, 1000, Suspended, 700, false",   // D3 true
            "100,    1000, Suspended, 700, false",   // suspended is view-only
            "500.01, 1000, Verified,  599, false",   // D4 true
            "500,    1000, Verified,  599, true",    // D4 amount boundary
            "501,    1000, Verified,  600, true"     // D4 score boundary
    })
    void validateTransactionMetrics(double amount, double balance, String status, int creditScore, boolean expected) {
        assertEquals(expected, TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore));
    }

    @ParameterizedTest  // NEW
    @CsvSource({ "299, true", "300, false", "850, false", "851, true" })  // NEW
    void creditScoreRange(int score, boolean throwsError) {  // NEW
        if (throwsError) assertThrows(IllegalArgumentException.class,  // NEW
                () -> TransactionProcessor.validateTransactionMetrics(100, 1000, "Verified", score));  // NEW
        else assertTrue(TransactionProcessor.validateTransactionMetrics(100, 1000, "Verified", score));  // NEW
    }

    @Test void lowScoreGetsDenialMessage() {  // NEW
        AccountService service = new AccountService();  // NEW
        Account source = new Account("111", 1000, "Verified");  // NEW
        source.setCreditScore(550);  // NEW
        service.addAccount(source);  // NEW
        service.addAccount(new Account("222", 0, "Verified"));  // NEW
        ClientController controller = new ClientController(service);  // NEW
        assertEquals(TransactionProcessor.CREDIT_DENIED, controller.handleWithdrawal("111", 600));  // NEW
        assertEquals(TransactionProcessor.CREDIT_DENIED, controller.handleTransfer("111", "222", 600));  // NEW
        assertEquals(1000, source.getBalance());  // NEW
    }

    @ParameterizedTest   // amount, balance, status, creditScore
    @CsvSource({
            "50,       1000, Suspended,  700",
            "100,      1000, Unverified, 700",
            "1000.01,  1000, Verified,   700",
            "NaN,      1000, Verified,   700",
            "Infinity, 1000, Verified,   700"
    })
    void rejected(double amount, double balance, String status, int creditScore) {
        assertFalse(TransactionProcessor.validateTransactionMetrics(amount, balance, status, creditScore));
    }
}