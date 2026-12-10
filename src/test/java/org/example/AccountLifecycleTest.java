package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountLifecycleTest {
    @ParameterizedTest(name = "{0} + {1} -> {3}")
    @CsvSource({
        "Unverified, Verify, true, Verified",
        "Unverified, AdminReject, true, Closed",
        "Unverified, Violation, false, Unverified",
        "Unverified, AdminClose, false, Unverified",
        "Unverified, Appeal, false, Unverified",
        "Verified, Verify, false, Verified",
        "Verified, AdminReject, false, Verified",
        "Verified, Violation, true, Suspended",
        "Verified, AdminClose, true, Closed",
        "Verified, Appeal, false, Verified",
        "Suspended, Verify, false, Suspended",
        "Suspended, AdminReject, false, Suspended",
        "Suspended, Violation, false, Suspended",
        "Suspended, AdminClose, true, Closed",
        "Suspended, Appeal, true, Verified",
        "Closed, Verify, false, Closed",
        "Closed, AdminReject, false, Closed",
        "Closed, Violation, false, Closed",
        "Closed, AdminClose, false, Closed",
        "Closed, Appeal, false, Closed",
        "Unverified, AdminVerify, true, Verified",
        "Unverified, AdminAction, true, Closed",
        "Verified, AdminAction, true, Closed",
        "Suspended, AdminAction, true, Closed",
        "Closed, AdminAction, false, Closed",
        "Verified, Unknown, false, Verified"
    })
    void transitionsPreserveBalance(String start, String event, boolean accepted, String end) {
        Account account = new Account(1000, start);

        assertEquals(accepted, account.updateStatus(event));
        assertEquals(end, account.getStatus());
        assertEquals(1000, account.getBalance());
    }

    @ParameterizedTest(name = "{0} permits transactions: {1}")
    @CsvSource({"Unverified, false", "Verified, true", "Suspended, false", "Closed, false"})
    void transactionAccessDependsOnState(String status, boolean allowed) {
        Account account = new Account(1000, status);

        assertEquals(allowed, account.allowsTransactions());
        assertEquals(allowed, account.deposit(100));
        assertEquals(allowed ? 1100 : 1000, account.getBalance());
        assertEquals(allowed, account.withdraw(50));
        assertEquals(allowed ? 1050 : 1000, account.getBalance());
    }

    @Test
    void appealRestoresTransactionsAndClosingIsTerminal() {
        Account account = new Account(1000, "Unverified");
        assertTrue(account.updateStatus("Verify"));
        assertTrue(account.updateStatus("Violation"));
        assertFalse(account.withdraw(50));
        assertEquals(1000, account.getBalance());

        assertTrue(account.updateStatus("Appeal"));
        assertTrue(account.withdraw(50));
        assertEquals(950, account.getBalance());

        assertTrue(account.updateStatus("AdminClose"));
        assertFalse(account.updateStatus("Appeal"));
        assertFalse(account.deposit(100));
        assertEquals("Closed", account.getStatus());
        assertEquals(950, account.getBalance());
    }
}
