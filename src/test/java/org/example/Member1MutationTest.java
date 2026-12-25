package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// The seven required deposit/withdrawal cases for Member 1's mutation task.
// Every operation is followed by a balance check.
class Member1MutationTest {
    private static final double DELTA = 0.001;

    @Test
    void TC1_validDepositIncreasesBalance() {
        Account account = new Account("300000001", 500.00, "Verified");
        assertTrue(account.deposit(200.00));
        assertEquals(700.00, account.getBalance(), DELTA);
    }

    @Test
    void TC2_zeroAndNegativeDepositsAreRejected() {
        Account account = new Account("300000002", 500.00, "Verified");
        assertFalse(account.deposit(0.00));
        assertEquals(500.00, account.getBalance(), DELTA);
        assertFalse(account.deposit(-50.00));
        assertEquals(500.00, account.getBalance(), DELTA);
    }

    @Test
    void TC3_closedAccountCannotReceiveDeposit() {
        Account account = new Account("300000003", 500.00, "Closed");
        assertFalse(account.deposit(100.00));
        assertEquals(500.00, account.getBalance(), DELTA);
    }

    @Test
    void TC4_validWithdrawalDecreasesBalance() {
        Account account = new Account("300000004", 500.00, "Verified");
        assertTrue(account.withdraw(200.00));
        assertEquals(300.00, account.getBalance(), DELTA);
    }

    @Test
    void TC5_withdrawalEqualToBalanceIsAllowed() {
        Account account = new Account("300000005", 500.00, "Verified");
        assertTrue(account.withdraw(500.00));
        assertEquals(0.00, account.getBalance(), DELTA);
    }

    @Test
    void TC6_overdraftZeroAndNegativeWithdrawalsAreRejected() {
        Account account = new Account("300000006", 500.00, "Verified");
        assertFalse(account.withdraw(500.01));
        assertEquals(500.00, account.getBalance(), DELTA);
        assertFalse(account.withdraw(0.00));
        assertEquals(500.00, account.getBalance(), DELTA);
        assertFalse(account.withdraw(-50.00));
        assertEquals(500.00, account.getBalance(), DELTA);
    }

    @Test
    void TC7_suspendedAndClosedAccountsCannotWithdraw() {
        Account suspended = new Account("300000007", 500.00, "Suspended");
        Account closed = new Account("300000008", 500.00, "Closed");
        assertFalse(suspended.withdraw(100.00));
        assertEquals(500.00, suspended.getBalance(), DELTA);
        assertFalse(closed.withdraw(100.00));
        assertEquals(500.00, closed.getBalance(), DELTA);
    }
}
