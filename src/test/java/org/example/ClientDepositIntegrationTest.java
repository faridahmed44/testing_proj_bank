package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ClientDepositIntegrationTest {
    private Account account;
    private ClientController controller;
    private int lookups;

    @BeforeEach
    void setUp() {
        account = new Account(1000, "Verified");
        // Stub the account lookup while using the real controller and account.
        controller = new ClientController(accountNumber -> {
            lookups++;
            return "ACC-1001".equals(accountNumber) ? account : null;
        });
    }

    @Test
    void depositClickDisplaysSuccessAndRefreshesBalance() {
        DepositView view = new DepositView("ACC-1001");
        view.clickDeposit("100.50");

        assertEquals("Deposit successful", view.notification);
        assertEquals(1100.50, view.displayedBalance);
        assertEquals(1100.50, account.getBalance());
        assertEquals(1, lookups);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "0", "-50", "NaN", "Infinity", "1e400"})
    void invalidInputShowsErrorWithoutLookingUpAccount(String input) {
        DepositView view = new DepositView("ACC-1001");
        view.clickDeposit(input);

        assertEquals("Please enter a valid amount", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(0, lookups);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void accountStateRejectsDepositAndDisplaysError(String status) {
        // Invoke the flow directly to exercise server-side state validation.
        account = new Account(1000, status);
        DepositView view = new DepositView("ACC-1001");
        view.clickDeposit("100");

        assertEquals("Deposit failed: Account is not Verified", view.notification);
        assertEquals(1000, view.displayedBalance);
        assertEquals(1000, account.getBalance());
        assertEquals(1, lookups);
    }

    @Test
    void missingAccountShowsErrorWithoutChangingExistingBalance() {
        DepositView view = new DepositView("ACC-9999");
        view.clickDeposit("100");

        assertEquals("Deposit failed: Account not found", view.notification);
        assertEquals(1000, account.getBalance());
        assertEquals(1, lookups);
    }

    private final class DepositView {
        private final String accountNumber;
        private double displayedBalance = account.getBalance();
        private String notification;

        private DepositView(String accountNumber) {
            this.accountNumber = accountNumber;
        }

        private void clickDeposit(String input) {
            double amount;
            try {
                amount = Double.parseDouble(input);
            } catch (NumberFormatException ignored) {
                amount = Double.NaN;
            }
            notification = controller.handleDeposit(accountNumber, amount);
            if ("Deposit successful".equals(notification)) {
                displayedBalance = account.getBalance();
            }
        }
    }
}
