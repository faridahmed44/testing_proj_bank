package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class AccountServiceTest {
    private AccountService service() {
        AccountService s = new AccountService();
        s.addAccount(new Account("111", 100, "Verified"));
        s.addAccount(new Account("222", 100, "Verified"));
        return s;
    }

    @Test void findAccount_found_and_missing() {             // loop: match on 2nd item, no match
        AccountService s = service();
        assertEquals("222", s.findAccount("222").getAccountNumber());
        assertNull(s.findAccount("999"));
        assertNull(new AccountService().findAccount("111")); // loop runs zero times
    }

    @Test void processDeposit() {
        assertTrue(service().processDeposit("111", 50));
        assertFalse(service().processDeposit("999", 50));
    }

    @Test void processWithdrawal() {
        assertTrue(service().processWithdrawal("111", 50));
        assertFalse(service().processWithdrawal("999", 50));
    }
}