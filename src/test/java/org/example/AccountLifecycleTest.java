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
        "Unverified, Verify, Verified",
        "Unverified, AdminReject, Closed",
        "Unverified, Violation, Unverified",
        "Unverified, AdminClose, Unverified",
        "Unverified, AdminAction, Closed",
        "Unverified, Appeal, Unverified",
        "Verified, AdminVerify, Verified",
        "Verified, Verify, Verified",
        "Verified, AdminReject, Verified",
        "Verified, Violation, Suspended",
        "Verified, AdminClose, Closed",
        "Verified, AdminAction, Closed",
        "Verified, Appeal, Verified",
        "Suspended, AdminVerify, Suspended",
        "Suspended, Verify, Suspended",
        "Suspended, AdminReject, Suspended",
        "Suspended, Violation, Suspended",
        "Suspended, AdminClose, Closed",
        "Suspended, AdminAction, Closed",
        "Suspended, Appeal, Verified",
        "Closed, AdminVerify, Closed",
        "Closed, Verify, Closed",
        "Closed, AdminReject, Closed",
        "Closed, Violation, Closed",
        "Closed, AdminClose, Closed",
        "Closed, AdminAction, Closed",
        "Closed, Appeal, Closed"
    })
    void transitionsPreserveBalance(String start, String event, String end) {
        Account account = account(start);
        account.updateStatus(event);
        // El state wel balance ba3d kol event.
        assertEquals(end, account.getStatus());
        assertEquals(1000, account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Verified", "Suspended", "Closed"})
    void unknownEventDoesNotChangeAccount(String status) {
        Account account = account(status);
        account.updateStatus("Unknown");
        assertEquals(status, account.getStatus());
        assertEquals(1000, account.getBalance());
    }

    @ParameterizedTest(name = "{0} permits transactions: {1}")
    @CsvSource({"Unverified, false", "Verified, true", "Suspended, false", "Closed, false"})
    void transactionAccessDependsOnState(String status, boolean allowed) {
        Account account = account(status);
        Account target = new Account("987654321", 500, "Verified");

        assertEquals(allowed, account.deposit(100));
        assertEquals(allowed ? 1100 : 1000, account.getBalance());
        assertEquals(allowed, account.withdraw(50));
        assertEquals(allowed ? 1050 : 1000, account.getBalance());
        assertEquals(allowed, account.transfer(target, 100, 1000));
        assertEquals(allowed ? 950 : 1000, account.getBalance());
        assertEquals(allowed ? 600 : 500, target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void transferToRestrictedAccountPreservesBothBalances(String status) {
        Account source = account("Verified");
        Account target = new Account("987654321", 500, status);

        assertFalse(source.transfer(target, 100, 1000));
        assertEquals(1000, source.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void appealRestoresTransactionsAndClosingIsTerminal() {
        Account account = account("Unverified");
        Account target = new Account("987654321", 500, "Verified");
        assertEquals("Unverified", account.getStatus());
        account.updateStatus("AdminVerify");
        assertEquals("Verified", account.getStatus());
        account.updateStatus("Violation");
        assertEquals("Suspended", account.getStatus());
        assertFalse(account.withdraw(50));
        assertFalse(account.transfer(target, 100, 1000));
        assertEquals(1000, account.getBalance());

        account.updateStatus("Appeal");
        assertEquals("Verified", account.getStatus());
        assertTrue(account.withdraw(50));
        assertTrue(account.transfer(target, 100, 1000));
        assertEquals(850, account.getBalance());
        assertEquals(600, target.getBalance());

        account.updateStatus("AdminClose");
        assertEquals("Closed", account.getStatus());
        account.updateStatus("Appeal");
        assertEquals("Closed", account.getStatus());
        assertFalse(account.deposit(100));
        assertFalse(account.withdraw(50));
        assertFalse(account.transfer(target, 100, 1000));
        assertEquals(850, account.getBalance());
        assertEquals(600, target.getBalance());
    }

    @Test
    void closedAccountCannotBeReopenedUsingStatusSetter() {
        Account account = account("Verified");
        account.updateStatus("AdminClose");
        account.setStatus("Verified");
        assertAll(
            () -> assertEquals("Closed", account.getStatus()),
            () -> assertFalse(account.deposit(100)),
            () -> assertEquals(1000, account.getBalance())
        );
    }
}
