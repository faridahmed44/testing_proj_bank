package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;


public class AccountTest {
    private static final double D = 0.0001;

    // ---------- deposit(): decision D1 = (Closed || amount <= 0) ----------
    @Test void deposit_valid_verified() {            // D1 false
        Account a = new Account(1000, "Verified");
        assertTrue(a.deposit(100));
        assertEquals(1100, a.getBalance(), D);
    }
    @Test void deposit_closed_account() {            // D1 true via Closed
        Account a = new Account(1000, "Closed");
        assertFalse(a.deposit(100));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void deposit_negative_amount() {           // D1 true via amount<=0 (Closed false)
        Account a = new Account(1000, "Verified");
        assertFalse(a.deposit(-100));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void deposit_zero_amount() {               // boundary
        Account a = new Account(1000, "Verified");
        assertFalse(a.deposit(0));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void deposit_suspended_is_allowed() {      // Closed=false in a non-Verified state
        Account a = new Account(1000, "Suspended");
        assertTrue(a.deposit(50));
        assertEquals(1050, a.getBalance(), D);
    }

    // ---------- withdraw(): D2 = (Closed || Suspended), D3 = (amount > balance) ----------
    @Test void withdraw_valid() {                    // D2 false, D3 false
        Account a = new Account(1000, "Verified");
        assertTrue(a.withdraw(400));
        assertEquals(600, a.getBalance(), D);
    }
    @Test void withdraw_closed_account() {           // D2 true via Closed
        Account a = new Account(1000, "Closed");
        assertFalse(a.withdraw(100));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void withdraw_suspended_account() {        // D2 true via Suspended
        Account a = new Account(1000, "Suspended");
        assertFalse(a.withdraw(100));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void withdraw_overdraft() {                // D3 true
        Account a = new Account(1000, "Verified");
        assertFalse(a.withdraw(1500));
        assertEquals(1000, a.getBalance(), D);
    }
    @Test void withdraw_exact_balance() {            // boundary: amount == balance -> allowed
        Account a = new Account(1000, "Verified");
        assertTrue(a.withdraw(1000));
        assertEquals(0, a.getBalance(), D);
    }
}