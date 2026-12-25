package org.example;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ClientControllerTest {
    private static final String FAILED = "Transfer failed: Check status, balance, or transfer limit ($1000.0)";
    private static final String NOT_FOUND = "Transfer failed: Account not found";

    private Account source;
    private Account target;
    private ClientController controller;
    private AccountService service;

    @BeforeEach void setUp() {
        source = new Account("111", 5000, "Verified");
        target = new Account("222", 0, "Verified");
        service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);
        controller = new ClientController(service);
    }

    @Test void deposit() {
        assertEquals("Deposit successful", controller.handleDeposit("111", 100));
        assertEquals("Deposit failed: Invalid amount or account closed, suspended or unverified", controller.handleDeposit("111", -1));
        assertEquals(5100, source.getBalance());
    }

    @Test void withdrawal() {
        assertEquals("Withdrawal successful", controller.handleWithdrawal("111", 100));
        assertEquals("Withdrawal failed: Insufficient funds, closed/suspended/unverified account, or invalid amount",
                controller.handleWithdrawal("111", 9000));
        assertEquals(4900, source.getBalance());
    }

    @Test void transferSuccess() {
        assertEquals("Transfer successful", controller.handleTransfer("111", "222", 300));
        assertEquals(4700, source.getBalance());
        assertEquals(300, target.getBalance());
    }

    @Test void transferAccountNotFound() {
        assertEquals(NOT_FOUND, controller.handleTransfer("999", "222", 100));
        assertEquals(NOT_FOUND, controller.handleTransfer("111", "999", 100));
    }

    @Test void transferLimit() {
        assertEquals(FAILED, controller.handleTransfer("111", "222", 1000.01));
        assertEquals("Transfer successful", controller.handleTransfer("111", "222", 1000));
        assertEquals(4000, source.getBalance());
    }

    @Test void checksCreditBeforeWithdrawal() {
        source.setCreditScore(599);
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                controller.handleWithdrawal("111", 500.01));
        assertEquals(5000, source.getBalance());
        assertEquals("Withdrawal successful", controller.handleWithdrawal("111", 500));
        assertEquals(4500, source.getBalance());
    }

    @Test void checksCreditBeforeTransfer() {
        source.setCreditScore(599);
        assertEquals("Transaction denied: Credit score below 600 threshold for high-value requests.",
                controller.handleTransfer("111", "222", 500.01));
        assertEquals(5000, source.getBalance());
        assertEquals(0, target.getBalance());
        source.setCreditScore(600);
        assertEquals("Transfer successful", controller.handleTransfer("111", "222", 500.01));
        assertEquals(4499.99, source.getBalance(), 0.001);
        assertEquals(500.01, target.getBalance(), 0.001);
    }

    @Test void validatesStoredScoreBeforeChangingBalances() {
        source.setCreditScore(851);
        assertThrows(IllegalArgumentException.class, () -> controller.handleWithdrawal("111", 500));
        assertThrows(IllegalArgumentException.class, () -> controller.handleTransfer("111", "222", 500));
        assertEquals(5000, source.getBalance());
        assertEquals(0, target.getBalance());
    }

    @Test void depositAndWithdrawalAccountNotFound() {
        assertEquals("Deposit failed: Account not found", controller.handleDeposit("999", 100));
        assertEquals("Withdrawal failed: Account not found", controller.handleWithdrawal("999", 100));
    }
}
