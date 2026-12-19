package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class ClientDepositIntegrationTest {
    private static final String ACCOUNT_NUMBER = "123456789";
    private static final String TARGET_NUMBER = "423456789";
    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";
    private Account account;
    private Account target;
    private TrackingAccountService service;
    private ClientController controller;

    @BeforeEach
    void setUp() {
        setUpAccounts("Verified", "Verified");
    }

    private void setUpAccounts(String sourceStatus, String targetStatus) {
        account = new Account(ACCOUNT_NUMBER, 1000, sourceStatus);
        target = new Account(TARGET_NUMBER, 500, targetStatus);
        service = new TrackingAccountService();
        service.addAccount(account);
        service.addAccount(target);
        controller = new ClientController(service);
    }

    @Test
    void depositClickDisplaysSuccessAndRefreshesBalance() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit("100.50");

        assertEquals("Deposit successful", view.notification);
        assertEquals(1100.50, view.displayedBalance);
        assertEquals(1100.50, account.getBalance());
        assertEquals(1, service.depositCalls);
        assertEquals(ACCOUNT_NUMBER, service.lastAccount);
        assertEquals(100.50, service.lastAmount);
    }

    @ParameterizedTest
    @CsvSource({
        "'', Please enter a valid amount",
        "abc, Please enter a valid amount",
        "NaN, Please enter a valid amount",
        "Infinity, Please enter a valid amount",
        "1e400, Please enter a valid amount",
        "0.001, Please enter a valid amount",
        "0, Amount must be greater than 0",
        "-50, Amount must be greater than 0"
    })
    void invalidInputIsRejectedBeforeProcessing(String input, String expected) {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit(input);
        assertEquals(expected, view.notification);
        view.withdraw(input);
        assertEquals(expected, view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(0, service.depositCalls);
        assertEquals(0, service.withdrawalCalls);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedAccountRejectsDepositsAndWithdrawals(String status) {
        setUpAccounts(status, "Verified");
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit("100");
        assertEquals("Deposit failed: Account is not Verified", view.notification);
        view.withdraw("50");
        assertEquals("Withdrawal failed: Account is not Verified", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(1, service.depositCalls);
        assertEquals(1, service.withdrawalCalls);
    }

    @Test
    void missingAccountShowsErrorWithoutChangingExistingAccounts() {
        ClientView view = new ClientView("999999999");
        view.deposit("100");
        assertEquals("Deposit failed: Account not found", view.notification);
        view.withdraw("100");
        assertEquals("Withdrawal failed: Account not found", view.notification);
        assertNull(view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void excessivelyLargeDepositIsRejectedBeforeProcessing() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit("9".repeat(400));
        assertEquals("Please enter a valid amount", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(0, service.depositCalls);
    }

    @Test
    void depositAndWithdrawalUseSameAccountBalance() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit("200");
        assertEquals("Deposit successful", view.notification);
        assertEquals(1200, view.displayedBalance);
        view.withdraw("350");
        assertEquals("Withdrawal successful", view.notification);
        assertEquals(850, view.displayedBalance);
        assertEquals(850, account.getBalance());
        assertEquals(1, service.depositCalls);
        assertEquals(1, service.withdrawalCalls);
    }

    @Test
    void overdraftLeavesBalanceUnchanged() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.withdraw("1000.01");
        assertEquals("Insufficient funds", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
    }

    @Test
    void transferUpdatesSourceAndRecipientBalance() {
        ClientView sourceView = new ClientView(ACCOUNT_NUMBER);
        sourceView.transfer(TARGET_NUMBER, "250");
        assertEquals("Transfer successful", sourceView.notification);
        assertEquals(750, sourceView.displayedBalance);
        assertEquals(750, account.getBalance());
        assertEquals(750, new ClientView(TARGET_NUMBER).displayedBalance);
        assertEquals(750, target.getBalance());
    }

    @Test
    void cumulativeDailyLimitRejectsExcessUntilNextDay() {
        ZoneId zone = ZoneOffset.UTC;
        Instant[] instant = {Instant.parse("2026-01-01T12:00:00Z")};
        Clock clock = new Clock() {
            @Override public ZoneId getZone() { return zone; }
            @Override public Clock withZone(ZoneId newZone) {
                return Clock.fixed(instant[0], newZone);
            }
            @Override public Instant instant() { return instant[0]; }
        };
        controller = new ClientController(service, clock);
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.deposit("1000");
        view.transfer(TARGET_NUMBER, "600");
        assertEquals("Transfer successful", view.notification);
        view.transfer(TARGET_NUMBER, "400");
        assertEquals("Transfer successful", view.notification);
        view.transfer(TARGET_NUMBER, "0.01");
        assertEquals(TRANSFER_FAILED, view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1500, target.getBalance());

        instant[0] = instant[0].plusSeconds(86400);
        view.transfer(TARGET_NUMBER, "100");
        assertEquals("Transfer successful", view.notification);
        assertEquals(900, view.displayedBalance);
        assertEquals(1600, target.getBalance());
    }

    @ParameterizedTest
    @CsvSource({
        "Unverified, Verified",
        "Suspended, Verified",
        "Closed, Verified",
        "Verified, Unverified",
        "Verified, Suspended",
        "Verified, Closed"
    })
    void restrictedSourceOrRecipientRejectsTransfer(String sourceStatus, String targetStatus) {
        setUpAccounts(sourceStatus, targetStatus);
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.transfer(TARGET_NUMBER, "100");
        assertEquals(TRANSFER_FAILED, view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void missingTransferRecipientDoesNotDebitSource() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.transfer("999999999", "100");
        assertEquals("Transfer failed: Account not found", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "0", "-1", "0.001", "Infinity", "1000.01"})
    void invalidTransferAmountLeavesBothBalancesUnchanged(String amount) {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.transfer(TARGET_NUMBER, amount);
        assertEquals(TRANSFER_FAILED, view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(500, target.getBalance());
    }

    @Test
    void transferAboveAvailableBalanceIsRejected() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.withdraw("500");
        view.transfer(TARGET_NUMBER, "501");
        assertEquals(TRANSFER_FAILED, view.notification);
        assertEquals(500, view.displayedBalance);
        assertEquals(500, target.getBalance());
    }

    @Test
    void transferToSameAccountIsRejected() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.transfer(ACCOUNT_NUMBER, "100");
        assertEquals(TRANSFER_FAILED, view.notification);
        assertEquals(1000, view.displayedBalance);
    }

    @Test
    void dailyTransferLimitAppliesSeparatelyToEachSource() {
        ClientView sourceView = new ClientView(ACCOUNT_NUMBER);
        ClientView targetView = new ClientView(TARGET_NUMBER);
        sourceView.transfer(TARGET_NUMBER, "1000");
        assertEquals("Transfer successful", sourceView.notification);
        targetView.transfer(ACCOUNT_NUMBER, "500");
        assertEquals("Transfer successful", targetView.notification);
        assertEquals(500, account.getBalance());
        assertEquals(1000, target.getBalance());
    }

    @Test
    void failedTransferDoesNotConsumeDailyAllowance() {
        ClientView view = new ClientView(ACCOUNT_NUMBER);
        view.transfer(TARGET_NUMBER, "1000.01");
        assertEquals(TRANSFER_FAILED, view.notification);
        view.transfer(TARGET_NUMBER, "1000");
        assertEquals("Transfer successful", view.notification);
        assertEquals(0, view.displayedBalance);
        assertEquals(1500, target.getBalance());
    }

    private final class ClientView {
        private final String accountNumber;
        private Double displayedBalance;
        private String notification;

        ClientView(String accountNumber) {
            this.accountNumber = accountNumber;
            displayedBalance = controller.getBalance(accountNumber);
        }

        void deposit(String input) {
            notification = controller.handleDeposit(accountNumber, readAmount(input));
            displayedBalance = controller.getBalance(accountNumber);
        }

        void withdraw(String input) {
            notification = controller.handleWithdrawal(accountNumber, readAmount(input));
            displayedBalance = controller.getBalance(accountNumber);
        }

        void transfer(String recipient, String input) {
            notification = controller.handleTransfer(accountNumber, recipient, readAmount(input));
            displayedBalance = controller.getBalance(accountNumber);
        }

        // Nafs format el amount fel HTML.
        private double readAmount(String input) {
            String value = input.trim();
            return value.matches("-?\\d+(\\.\\d{1,2})?") ? Double.parseDouble(value) : Double.NaN;
        }
    }

    private static class TrackingAccountService extends AccountService {
        private int depositCalls;
        private int withdrawalCalls;
        private String lastAccount;
        private double lastAmount;

        // Ben3ed el calls lel service, w el processing by7sal 3al Account el 7a2i2y.
        @Override
        public boolean processDeposit(String accountNumber, double amount) {
            depositCalls++;
            lastAccount = accountNumber;
            lastAmount = amount;
            return super.processDeposit(accountNumber, amount);
        }

        @Override
        public boolean processWithdrawal(String accountNumber, double amount) {
            withdrawalCalls++;
            return super.processWithdrawal(accountNumber, amount);
        }
    }
}
