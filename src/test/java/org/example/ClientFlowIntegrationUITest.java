package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientFlowIntegrationUITest extends BaseUITest {
    @Test
    void loginDepositAndWithdrawalUpdateDashboardAndStatement() {
        login("ACC-1001");
        assertEquals("123456789", element("accountNumber").getAttribute("value"));
        assertBalance("$1,000.00");
        type("amount", "200");
        element("depositBtn").click();
        assertEquals("Deposit successful", msg());
        assertBalance("$1,200.00");
        type("amount", "350");
        element("withdrawBtn").click();
        assertEquals("Withdrawal successful", msg());
        assertBalance("$850.00");
        element("statementBtn").click();
        String statement = element("statement").getText();
        assertTrue(statement.contains("Deposit +200.00"));
        assertTrue(statement.contains("Withdraw -350.00"));
    }

    @Test
    void depositPersistsWhenDashboardIsReloaded() {
        login("ACC-1001");
        type("amount", "100");
        element("depositBtn").click();
        assertEquals("Deposit successful", msg());
        assertBalance("$1,100.00");
        driver.navigate().refresh();
        element("statementBtn").click();
        assertAll(
                () -> assertBalance("$1,100.00"),
                () -> assertTrue(element("statement").getText().contains("Deposit +100.00"))
        );
    }

    @Test
    void transferDebitsSenderAndCreditsVerifiedRecipient() {
        login("ACC-1001");
        type("targetAccNo", "987654321");
        element("transferBtn").click();
        assertTrue(driver.getCurrentUrl().contains("transfer.html"));
        assertEquals("987654321", element("targetAccNo").getAttribute("value"));
        type("amount", "100");
        element("sendBtn").click();
        assertEquals("Transfer successful", msg());
        assertEquals("$900.00", element("balance").getAttribute("value"));
        element("backBtn").click();
        assertBalance("$900.00");
        login("ACC-1005");
        assertBalance("$1,100.00");
    }

    @Test
    void insufficientFundsDoNotChangeBalance() {
        login("ACC-1001");
        type("amount", "1001");
        element("withdrawBtn").click();
        assertEquals("Insufficient funds", msg());
        assertBalance("$1,000.00");
    }

    @Test
    void suspendedAccountCanViewStatement() {
        login("ACC-1002");
        assertEquals("Suspended", element("status").getText());
        assertFalse(element("depositBtn").isEnabled());
        assertFalse(element("withdrawBtn").isEnabled());
        assertFalse(element("transferBtn").isEnabled());
        element("statementBtn").click();
        assertEquals("No transactions yet", element("statement").getText());
        assertBalance("$1,000.00");
    }

    @Test
    void verifiedAccountCanTransferAfterDeposit() {
        login("ACC-1001");
        type("amount", "200");
        element("depositBtn").click();
        assertEquals("Deposit successful", msg());
        assertBalance("$1,200.00");
        type("targetAccNo", "987654321");
        element("transferBtn").click();
        type("amount", "100");
        element("sendBtn").click();
        assertEquals("Transfer successful", msg());
        element("backBtn").click();
        assertBalance("$1,100.00");
    }

    @Test
    void transferAboveLimitIsRejected() {
        login("ACC-1001");
        type("targetAccNo", "987654321");
        element("transferBtn").click();
        type("amount", "1000.01");
        element("sendBtn").click();
        assertEquals("Transfer failed: Check status, balance, or transfer limit ($1,000.00)", msg());
        assertEquals("$1000.00", element("balance").getAttribute("value"));
    }

    @Test
    void excessivelyLargeDepositDoesNotCorruptVisibleBalance() {
        login("ACC-1001");
        type("amount", "9".repeat(400));
        element("depositBtn").click();
        String notification = msg();
        element("statementBtn").click();
        assertAll(
                () -> assertEquals("Please enter a valid amount", notification),
                () -> assertBalance("$1,000.00"),
                () -> assertEquals("No transactions yet", element("statement").getText())
        );
    }
    private void login(String clientId) {
        open("login.html", "");
        type("clientId", clientId);
        type("password", "pass123");
        element("roleClient").click();
        element("loginBtn").click();
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }

    private void assertBalance(String expected) {
        assertEquals(expected, element("balance").getAttribute("value"));
    }
}
