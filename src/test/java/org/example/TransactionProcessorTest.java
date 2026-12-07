package org.example;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;


public class TransactionProcessorTest {
    private static final double D = 0.0001;
    private final TransactionProcessor tp = new TransactionProcessor();

    @Test void transfer_null_account() {                       // T1 true
        assertFalse(tp.transfer(null, new Account(0, "Verified"), 10));
        assertFalse(tp.transfer(new Account(100, "Verified"), null, 10));
    }
    @Test void transfer_invalid_amount() {                     // T1 false, T2 true
        Account a = new Account(100, "Verified"), b = new Account(0, "Verified");
        assertFalse(tp.transfer(a, b, 0));
        assertFalse(tp.transfer(a, b, -5));
        assertEquals(100, a.getBalance(), D);
        assertEquals(0, b.getBalance(), D);
    }
    @Test void transfer_source_cannot_withdraw() {             // T3 true (suspended)
        Account a = new Account(100, "Suspended"), b = new Account(0, "Verified");
        assertFalse(tp.transfer(a, b, 50));
        assertEquals(100, a.getBalance(), D);
        assertEquals(0, b.getBalance(), D);
    }
    @Test void transfer_insufficient_funds() {                 // T3 true (overdraft)
        Account a = new Account(100, "Verified"), b = new Account(0, "Verified");
        assertFalse(tp.transfer(a, b, 500));
        assertEquals(100, a.getBalance(), D);
    }
    @Test void transfer_destination_closed_rolls_back() {      // T4 true
        Account a = new Account(100, "Verified"), b = new Account(0, "Closed");
        assertFalse(tp.transfer(a, b, 50));
        assertEquals(100, a.getBalance(), D);                  // money returned
        assertEquals(0, b.getBalance(), D);
    }
    @Test void transfer_destination_suspended_rolls_back() {   // T4 true via Suspended destination (BL-03)
        Account a = new Account(100, "Verified"), b = new Account(0, "Suspended");
        assertFalse(tp.transfer(a, b, 50));
        assertEquals(100, a.getBalance(), D);                  // money returned
        assertEquals(0, b.getBalance(), D);
    }
    @Test void transfer_success() {                            // all false -> return true
        Account a = new Account(100, "Verified"), b = new Account(20, "Verified");
        assertTrue(tp.transfer(a, b, 50));
        assertEquals(50, a.getBalance(), D);
        assertEquals(70, b.getBalance(), D);
    }
}