package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Member 1: black-box tests based on input groups and boundary values.
// These tests use the Account and ClientController classes in the shared project.
class Member1BlackBoxTest {
    private static final double DELTA = 0.001;

    @Test
    void BB01_positiveDepositIsAccepted() {
        Account account = new Account("100000001", 100.00, "Verified");
        assertTrue(account.deposit(50.00));
        assertEquals(150.00, account.getBalance(), DELTA);
    }

    @Test
    void BB02_smallestPositiveDepositIsAccepted() {
        Account account = new Account("100000002", 100.00, "Verified");
        assertTrue(account.deposit(0.01));
        assertEquals(100.01, account.getBalance(), DELTA);
    }

    @Test
    void BB03_zeroDepositIsRejected() {
        Account account = new Account("100000003", 100.00, "Verified");
        assertFalse(account.deposit(0.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB04_negativeDepositIsRejected() {
        Account account = new Account("100000004", 100.00, "Verified");
        assertFalse(account.deposit(-0.01));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB05_restrictedAccountsCannotReceiveDeposits() {
        String[] statuses = {"Unverified", "Suspended", "Closed"};
        for (int i = 0; i < statuses.length; i++) {
            Account account = new Account("10000001" + i, 100.00, statuses[i]);
            assertFalse(account.deposit(10.00), statuses[i]);
            assertEquals(100.00, account.getBalance(), DELTA, statuses[i]);
        }
    }

    @Test
    void BB06_nonFiniteDepositIsRejected() {
        Account nanAccount = new Account("100000006", 100.00, "Verified");
        Account infiniteAccount = new Account("100000007", 100.00, "Verified");
        assertFalse(nanAccount.deposit(Double.NaN));
        assertEquals(100.00, nanAccount.getBalance(), DELTA);
        assertFalse(infiniteAccount.deposit(Double.POSITIVE_INFINITY));
        assertEquals(100.00, infiniteAccount.getBalance(), DELTA);
    }

    @Test
    void BB07_positiveWithdrawalIsAccepted() {
        Account account = new Account("100000008", 100.00, "Verified");
        assertTrue(account.withdraw(25.00));
        assertEquals(75.00, account.getBalance(), DELTA);
    }

    @Test
    void BB08_smallestPositiveWithdrawalIsAccepted() {
        Account account = new Account("100000009", 100.00, "Verified");
        assertTrue(account.withdraw(0.01));
        assertEquals(99.99, account.getBalance(), DELTA);
    }

    @Test
    void BB09_zeroWithdrawalIsRejected() {
        Account account = new Account("100000010", 100.00, "Verified");
        assertFalse(account.withdraw(0.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB10_negativeWithdrawalIsRejected() {
        Account account = new Account("100000011", 100.00, "Verified");
        assertFalse(account.withdraw(-0.01));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB11_withdrawalEqualToBalanceIsAccepted() {
        Account account = new Account("100000012", 100.00, "Verified");
        assertTrue(account.withdraw(100.00));
        assertEquals(0.00, account.getBalance(), DELTA);
    }

    @Test
    void BB12_withdrawalJustBelowBalanceIsAccepted() {
        Account account = new Account("100000013", 100.00, "Verified");
        assertTrue(account.withdraw(99.99));
        assertEquals(0.01, account.getBalance(), DELTA);
    }

    @Test
    void BB13_withdrawalAboveBalanceIsRejected() {
        Account account = new Account("100000014", 100.00, "Verified");
        assertFalse(account.withdraw(100.01));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB14_restrictedAccountsCannotWithdraw() {
        String[] statuses = {"Unverified", "Suspended", "Closed"};
        for (int i = 0; i < statuses.length; i++) {
            Account account = new Account("10000002" + i, 100.00, statuses[i]);
            assertFalse(account.withdraw(10.00), statuses[i]);
            assertEquals(100.00, account.getBalance(), DELTA, statuses[i]);
        }
    }

    @Test
    void BB15_nonFiniteWithdrawalIsRejected() {
        Account nanAccount = new Account("100000015", 100.00, "Verified");
        Account infiniteAccount = new Account("100000016", 100.00, "Verified");
        assertFalse(nanAccount.withdraw(Double.NaN));
        assertEquals(100.00, nanAccount.getBalance(), DELTA);
        assertFalse(infiniteAccount.withdraw(Double.POSITIVE_INFINITY));
        assertEquals(100.00, infiniteAccount.getBalance(), DELTA);
    }

    @Test
    void BB16_transferJustBelowLimitIsAccepted() {
        Account source = new Account("100000017", 1500.00, "Verified");
        Account target = new Account("200000017", 0.00, "Verified");
        assertTrue(source.transfer(target, 999.99, 1000.00));
        assertEquals(500.01, source.getBalance(), DELTA);
        assertEquals(999.99, target.getBalance(), DELTA);
    }

    @Test
    void BB17_transferAtLimitIsAccepted() {
        Account source = new Account("100000018", 1500.00, "Verified");
        Account target = new Account("200000018", 0.00, "Verified");
        assertTrue(source.transfer(target, 1000.00, 1000.00));
        assertEquals(500.00, source.getBalance(), DELTA);
        assertEquals(1000.00, target.getBalance(), DELTA);
    }

    @Test
    void BB18_transferAboveLimitIsRejected() {
        Account source = new Account("100000019", 1500.00, "Verified");
        Account target = new Account("200000019", 0.00, "Verified");
        assertFalse(source.transfer(target, 1000.01, 1000.00));
        assertEquals(1500.00, source.getBalance(), DELTA);
        assertEquals(0.00, target.getBalance(), DELTA);
    }

    @Test
    void BB19_zeroAndNegativeTransfersAreRejected() {
        Account source = new Account("100000020", 1500.00, "Verified");
        Account target = new Account("200000020", 0.00, "Verified");
        assertFalse(source.transfer(target, 0.00, 1000.00));
        assertEquals(1500.00, source.getBalance(), DELTA);
        assertEquals(0.00, target.getBalance(), DELTA);
        assertFalse(source.transfer(target, -0.01, 1000.00));
        assertEquals(1500.00, source.getBalance(), DELTA);
        assertEquals(0.00, target.getBalance(), DELTA);
    }

    @Test
    void BB20_transferAboveSourceBalanceIsRejected() {
        Account source = new Account("100000021", 900.00, "Verified");
        Account target = new Account("200000021", 0.00, "Verified");
        assertFalse(source.transfer(target, 900.01, 1000.00));
        assertEquals(900.00, source.getBalance(), DELTA);
        assertEquals(0.00, target.getBalance(), DELTA);
    }

    @Test
    void BB21_transferEqualToSourceBalanceIsAccepted() {
        Account source = new Account("100000022", 1000.00, "Verified");
        Account target = new Account("200000022", 0.00, "Verified");
        assertTrue(source.transfer(target, 1000.00, 1000.00));
        assertEquals(0.00, source.getBalance(), DELTA);
        assertEquals(1000.00, target.getBalance(), DELTA);
    }

    @Test
    void BB22_restrictedSourceCannotTransfer() {
        String[] statuses = {"Unverified", "Suspended", "Closed"};
        for (int i = 0; i < statuses.length; i++) {
            Account source = new Account("10000003" + i, 100.00, statuses[i]);
            Account target = new Account("20000003" + i, 0.00, "Verified");
            assertFalse(source.transfer(target, 10.00, 1000.00), statuses[i]);
            assertEquals(100.00, source.getBalance(), DELTA, statuses[i]);
            assertEquals(0.00, target.getBalance(), DELTA, statuses[i]);
        }
    }

    @Test
    void BB23_restrictedTargetCannotReceiveTransfer() {
        String[] statuses = {"Unverified", "Suspended", "Closed"};
        for (int i = 0; i < statuses.length; i++) {
            Account source = new Account("10000004" + i, 100.00, "Verified");
            Account target = new Account("20000004" + i, 0.00, statuses[i]);
            assertFalse(source.transfer(target, 10.00, 1000.00), statuses[i]);
            assertEquals(100.00, source.getBalance(), DELTA, statuses[i]);
            assertEquals(0.00, target.getBalance(), DELTA, statuses[i]);
        }
    }

    @Test
    void BB24_nullAndSameAccountTargetsAreRejected() {
        Account account = new Account("100000025", 100.00, "Verified");
        assertFalse(account.transfer(null, 10.00, 1000.00));
        assertEquals(100.00, account.getBalance(), DELTA);
        assertFalse(account.transfer(account, 10.00, 1000.00));
        assertEquals(100.00, account.getBalance(), DELTA);
    }

    @Test
    void BB25_controllerRejectsTransferAboveThePerTransactionLimit() {
        // Use a fresh controller and enough balance so only the transfer limit is tested.
        AccountService service = new AccountService();
        Account source = new Account("100000026", 3000.00, "Verified");
        Account target = new Account("200000026", 0.00, "Verified");
        service.addAccount(source);
        service.addAccount(target);
        ClientController controller = new ClientController(service);

        String message = controller.handleTransfer("100000026", "200000026", 1000.01);

        assertTrue(message.startsWith("Transfer failed:"));
        assertEquals(3000.00, source.getBalance(), DELTA);
        assertEquals(0.00, target.getBalance(), DELTA);
    }
}
