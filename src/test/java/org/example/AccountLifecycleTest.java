package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AccountLifecycleTest {

    private Account account(String status) {
        return new Account("123456789", 1000, status);
    }

    @ParameterizedTest(name = "{0} + {1} -> {2}")
    @CsvSource({
        "Unverified, AdminVerify, Verified",
        "Unverified, AdminReject, Closed",
        "Unverified, Violation, Unverified",
        "Unverified, AdminClose, Unverified",
        "Unverified, Appeal, Unverified",

        "Verified, AdminVerify, Verified",
        "Verified, AdminReject, Verified",
        "Verified, Violation, Suspended",
        "Verified, AdminClose, Closed",
        "Verified, Appeal, Verified",

        "Suspended, AdminVerify, Suspended",
        "Suspended, AdminReject, Suspended",
        "Suspended, Violation, Suspended",
        "Suspended, AdminClose, Closed",
        "Suspended, Appeal, Verified",

        "Closed, AdminVerify, Closed",
        "Closed, AdminReject, Closed",
        "Closed, Violation, Closed",
        "Closed, AdminClose, Closed",
        "Closed, Appeal, Closed"
    })
    void transitionsPreserveBalance(
            String start, String event, String expected) {

        Account account = account(start);
        account.updateStatus(event);

        assertEquals(expected, account.getStatus());
        assertEquals(1000.0, account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Unverified", "Verified", "Suspended", "Closed"
    })
    void unknownEventDoesNotChangeState(String status) {
        Account account = account(status);
        account.updateStatus("Unknown");

        assertEquals(status, account.getStatus());
        assertEquals(1000.0, account.getBalance());
    }

    @ParameterizedTest
    @CsvSource({
        "Unverified, false",
        "Verified, true",
        "Suspended, false",
        "Closed, false"
    })
    void transactionsDependOnState(
            String status, boolean allowed) {

        Account account = account(status);
        Account target = new Account("987654321", 500, "Verified");

        assertEquals(allowed, account.deposit(100));
        assertEquals(allowed ? 1100.0 : 1000.0,
                account.getBalance());

        assertEquals(allowed, account.withdraw(50));
        assertEquals(allowed ? 1050.0 : 1000.0,
                account.getBalance());

        assertEquals(allowed, account.transfer(target, 100, 1000));
        assertEquals(allowed ? 950.0 : 1000.0,
                account.getBalance());
        assertEquals(allowed ? 600.0 : 500.0,
                target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "Unverified", "Suspended", "Closed"
    })
    void restrictedRecipientDoesNotReceiveTransfer(String status) {
        Account source = account("Verified");
        Account target = new Account("987654321", 500, status);

        assertFalse(source.transfer(target, 100, 1000));
        assertEquals(1000.0, source.getBalance());
        assertEquals(500.0, target.getBalance());
    }

    @Test
    void accountLifecycle() {
        Account account = account("Unverified");

        account.updateStatus("AdminVerify");
        assertEquals("Verified", account.getStatus());

        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(50));

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
        assertTrue(account.deposit(100));
        assertEquals(1100.0, account.getBalance());

        account.updateStatus("AdminClose");
        assertEquals("Closed", account.getStatus());

        account.updateStatus("Appeal");
        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(50));
        assertEquals(1100.0, account.getBalance());
    }

    @Test
    void closedAccountRemainsClosed() {
        Account account = account("Verified");
        account.updateStatus("AdminClose");

        account.setStatus("Verified");

        assertAll(
            () -> assertEquals("Closed", account.getStatus()),
            () -> assertFalse(account.deposit(100)),
            () -> assertEquals(1000.0, account.getBalance())
        );
    }
}
