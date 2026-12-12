package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AccountTest {
    private static final double D = 0.0001;

    private Account account(String status) {
        return new Account("123456789", 1000, status);
    }

    @ParameterizedTest   // status, amount, result, balance after
    @CsvSource({
            "Verified,   100,      true,  1100",
            "Verified,   0,        false, 1000",
            "Verified,   -100,     false, 1000",
            "Verified,   Infinity, false, 1000",
            "Unverified, 100,      false, 1000",
            "Suspended,  100,      false, 1000",
            "Closed,     100,      false, 1000"
    })
    void deposit(String status, double amount, boolean result, double balance) {
        Account a = account(status);
        assertEquals(result, a.deposit(amount));
        assertEquals(balance, a.getBalance(), D);
    }

    @ParameterizedTest   // status, amount, result, balance after
    @CsvSource({
            "Verified,   400,     true,  600",
            "Verified,   1000,    true,  0",
            "Verified,   0.01,    true,  999.99",
            "Verified,   1000.01, false, 1000",
            "Verified,   0,       false, 1000",
            "Verified,   -50,     false, 1000",
            "Verified,   NaN,     false, 1000",
            "Unverified, 100,     false, 1000",
            "Suspended,  100,     false, 1000",
            "Closed,     100,     false, 1000"
    })
    void withdraw(String status, double amount, boolean result, double balance) {
        Account a = account(status);
        assertEquals(result, a.withdraw(amount));
        assertEquals(balance, a.getBalance(), D);
    }

    @ParameterizedTest   // source status, target status, amount, result
    @CsvSource({
            "Verified,  Verified,  1000,    true",
            "Verified,  Verified,  1000.01, false",
            "Verified,  Verified,  2500,    false",
            "Verified,  Verified,  0,       false",
            "Verified,  Verified,  NaN,     false",
            "Suspended, Verified,  100,     false",
            "Verified,  Closed,    100,     false",
            "Verified,  Suspended, 100,     false"
    })
    void transfer(String from, String to, double amount, boolean result) {
        Account source = new Account("123456789", 2000, from);
        Account target = new Account("987654321", 0, to);
        assertEquals(result, source.transfer(target, amount, 1000));
        assertEquals(result ? 2000 - amount : 2000, source.getBalance(), D);
        assertEquals(result ? amount : 0, target.getBalance(), D);
    }

    @Test void transfer_above_balance() {
        Account source = account("Verified");
        assertFalse(source.transfer(new Account("987654321", 0, "Verified"), 1000.01, 5000));
    }

    @Test void transfer_null_or_same_account() {
        Account a = account("Verified");
        assertFalse(a.transfer(null, 100, 1000));
        assertFalse(a.transfer(a, 100, 1000));
        assertEquals(1000, a.getBalance(), D);
    }

    @ParameterizedTest   // start state, trigger, end state
    @CsvSource({
            "Unverified, AdminVerify, Verified",
            "Unverified, Verify,      Verified",
            "Unverified, AdminReject, Closed",
            "Verified,   Violation,   Suspended",
            "Verified,   AdminClose,  Closed",
            "Suspended,  AdminClose,  Closed",
            "Suspended,  Appeal,      Verified",
            "Verified,   AdminAction, Closed",
            "Verified,   AdminVerify, Verified",
            "Verified,   AdminReject, Verified",
            "Suspended,  Violation,   Suspended",
            "Unverified, AdminClose,  Unverified",
            "Closed,     AdminClose,  Closed",
            "Closed,     Appeal,      Closed",
            "Verified,   Unknown,     Verified"
    })
    void updateStatus(String from, String trigger, String to) {
        Account a = account(from);
        a.updateStatus(trigger);
        assertEquals(to, a.getStatus());
    }

    @Test void setStatus_and_accountNumber() {
        Account a = account("Verified");
        a.setStatus("Closed");
        assertEquals("Closed", a.getStatus());
        assertEquals("123456789", a.getAccountNumber());
    }
}