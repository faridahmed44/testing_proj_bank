package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ClientDepositIntegrationTest {
    private static final String SOURCE = "123456789";
    private static final String TARGET = "987654321";
    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1000.0)";

    private Account source;
    private Account target;
    private AccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        source = new Account(SOURCE, 1000, "Verified");
        target = new Account(TARGET, 500, "Verified");
        service = new AccountService();
        service.addAccount(source);
        service.addAccount(target);
        controller = new ClientController(service);
    }

    @Test
    void depositUpdatesAccountThroughService() {
        assertEquals("Deposit successful", controller.handleDeposit(SOURCE, 100.50));
        assertEquals(1100.50, source.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void depositThenWithdrawalUsesUpdatedBalance() {
        assertEquals("Deposit successful", controller.handleDeposit(SOURCE, 200));
        assertEquals("Withdrawal successful", controller.handleWithdrawal(SOURCE, 350));
        assertEquals(850, source.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedAccountRejectsTransactions(String status) {
        Account restricted = new Account("111111111", 1000, status);
        service.addAccount(restricted);

        assertEquals("Deposit failed: Invalid amount or account closed, suspended or unverified",
                controller.handleDeposit("111111111", 100));
        assertEquals("Withdrawal failed: Insufficient funds, closed/suspended/unverified account, or invalid amount",
                controller.handleWithdrawal("111111111", 50));
        assertEquals(1000, restricted.getBalance());
    }

    @Test
    void missingAccountReturnsErrors() {
        assertEquals("Deposit failed: Account not found", controller.handleDeposit("999999999", 100));
        assertEquals("Withdrawal failed: Account not found", controller.handleWithdrawal("999999999", 100));
        assertEquals(1000, source.getBalance());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void invalidAmountsLeaveBalanceUnchanged(double amount) {
        assertTrue(controller.handleDeposit(SOURCE, amount).startsWith("Deposit failed:"));
        assertTrue(controller.handleWithdrawal(SOURCE, amount).startsWith("Withdrawal failed:"));
        assertEquals(1000, source.getBalance());
    }

    @Test
    void overdraftLeavesBalanceUnchanged() {
        assertTrue(controller.handleWithdrawal(SOURCE, 1000.01).startsWith("Withdrawal failed:"));
        assertEquals(1000, source.getBalance());
    }

    @Test
    void transferUpdatesBothAccounts() {
        assertEquals("Transfer successful", controller.handleTransfer(SOURCE, TARGET, 250));
        assertEquals(750, source.getBalance());
        assertEquals(750, target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedRecipientDoesNotChangeBalances(String status) {
        Account restricted = new Account("111111111", 500, status);
        service.addAccount(restricted);
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, "111111111", 100));
        assertEquals(1000, source.getBalance());
        assertEquals(500, restricted.getBalance());
    }

    @Test
    void missingRecipientDoesNotDebitSource() {
        assertEquals("Transfer failed: Account not found", controller.handleTransfer(SOURCE, "999999999", 100));
        assertEquals(1000, source.getBalance());
    }

    @Test
    void sameAccountTransferIsRejected() {
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, SOURCE, 100));
        assertEquals(1000, source.getBalance());
    }

    @Test
    void transferAboveLimitIsRejected() {
        controller.handleDeposit(SOURCE, 500);
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, TARGET, 1000.01));
        assertEquals(1500, source.getBalance());
        assertEquals(500, target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedSourceCannotTransfer(String status) {
        Account restricted = new Account("111111111", 1000, status);
        service.addAccount(restricted);
        assertEquals(TRANSFER_FAILED, controller.handleTransfer("111111111", TARGET, 100));
        assertEquals(1000, restricted.getBalance());
        assertEquals(500, target.getBalance());
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, Double.NaN, Double.POSITIVE_INFINITY})
    void invalidTransferAmountLeavesBothBalancesUnchanged(double amount) {
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, TARGET, amount));
        assertEquals(1000, source.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void dailyLimitAppliesSeparatelyToEachSource() {
        assertEquals("Transfer successful", controller.handleTransfer(SOURCE, TARGET, 1000));
        assertEquals("Transfer successful", controller.handleTransfer(TARGET, SOURCE, 500));
        assertEquals(500, source.getBalance());
        assertEquals(1000, target.getBalance());
    }

    @Test
    void failedTransferDoesNotConsumeDailyAllowance() {
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, TARGET, 1000.01));
        assertEquals("Transfer successful", controller.handleTransfer(SOURCE, TARGET, 1000));
        assertEquals(0, source.getBalance());
        assertEquals(1500, target.getBalance());
    }
    @Test
    void dailyLimitAppliesToCombinedTransfers() {
        controller.handleDeposit(SOURCE, 1000);
        assertEquals("Transfer successful", controller.handleTransfer(SOURCE, TARGET, 600));
        assertEquals("Transfer successful", controller.handleTransfer(SOURCE, TARGET, 400));
        assertEquals(TRANSFER_FAILED, controller.handleTransfer(SOURCE, TARGET, 0.01));
        assertEquals(1000, source.getBalance());
        assertEquals(1500, target.getBalance());
    }
}
