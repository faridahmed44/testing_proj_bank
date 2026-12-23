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