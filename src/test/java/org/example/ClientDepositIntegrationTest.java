package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ClientDepositIntegrationTest {

    private Account source;
    private Account target;
    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        source = new Account("123456789", 1000, "Verified");
        target = new Account("987654321", 500, "Verified");

        service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);

        controller = new ClientController(service);
    }

    @Test
    void depositUpdatesAccountBalance() {
        String result = controller.handleDeposit("123456789", 100);

        assertEquals("Deposit successful", result);
        assertEquals(1100, source.getBalance());
    }

    @Test
    void withdrawalUpdatesAccountBalance() {
        String result = controller.handleWithdrawal("123456789", 200);

        assertEquals("Withdrawal successful", result);
        assertEquals(800, source.getBalance());
    }

    @Test
    void depositThenWithdrawalUsesUpdatedBalance() {
        controller.handleDeposit("123456789", 200);
        String result = controller.handleWithdrawal("123456789", 350);

        assertEquals("Withdrawal successful", result);
        assertEquals(850, source.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedAccountRejectsTransactions(String status) {
        Account restricted = new Account("111111111", 1000, status);
        service.addAccount(restricted);

        String deposit = controller.handleDeposit("111111111", 100);
        String withdrawal = controller.handleWithdrawal("111111111", 50);

        assertEquals(
                "Deposit failed: Invalid amount or account closed, suspended or unverified",
                deposit
        );

        assertEquals(
                "Withdrawal failed: Insufficient funds, closed/suspended/unverified account, or invalid amount",
                withdrawal
        );

        assertEquals(1000, restricted.getBalance());
    }

    @Test
    void missingAccountReturnsError() {
        assertEquals(
                "Deposit failed: Account not found",
                controller.handleDeposit("999999999", 100)
        );

        assertEquals(
                "Withdrawal failed: Account not found",
                controller.handleWithdrawal("999999999", 100)
        );

        assertEquals(1000, source.getBalance());
    }

    @Test
    void insufficientFundsDoNotChangeBalance() {
        String result = controller.handleWithdrawal("123456789", 1001);

        assertEquals(
                "Withdrawal failed: Insufficient funds, closed/suspended/unverified account, or invalid amount",
                result
        );

        assertEquals(1000, source.getBalance());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -100})
    void invalidAmountsDoNotChangeBalance(double amount) {
        assertTrue(controller.handleDeposit("123456789", amount)
                .startsWith("Deposit failed:"));

        assertTrue(controller.handleWithdrawal("123456789", amount)
                .startsWith("Withdrawal failed:"));

        assertEquals(1000, source.getBalance());
    }

    @Test
    void transferUpdatesBothAccounts() {
        String result = controller.handleTransfer(
                "123456789", "987654321", 250
        );

        assertEquals("Transfer successful", result);
        assertEquals(750, source.getBalance());
        assertEquals(750, target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedRecipientDoesNotChangeBalances(String status) {
        Account restricted = new Account("111111111", 500, status);
        service.addAccount(restricted);

        String result = controller.handleTransfer(
                "123456789", "111111111", 100
        );

        assertTrue(result.startsWith("Transfer failed:"));
        assertEquals(1000, source.getBalance());
        assertEquals(500, restricted.getBalance());
    }

    @Test
    void missingRecipientDoesNotDebitSource() {
        String result = controller.handleTransfer(
                "123456789", "999999999", 100
        );

        assertEquals("Transfer failed: Account not found", result);
        assertEquals(1000, source.getBalance());
    }

    @Test
    void transferAboveLimitIsRejected() {
        controller.handleDeposit("123456789", 500);

        String result = controller.handleTransfer(
                "123456789", "987654321", 1000.01
        );

        assertTrue(result.startsWith("Transfer failed:"));
        assertEquals(1500, source.getBalance());
        assertEquals(500, target.getBalance());
    }
}
