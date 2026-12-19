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
        assertTrue(element("statement").getText().contains("Deposit +200.00"));
        assertTrue(element("statement").getText().contains("Withdraw -350.00"));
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
        // Nefa3al el target abl el transfer.
        open("admin.html", "");
        element("AdminVerify-ACC-1004").click();
        assertEquals("Verified", element("status-ACC-1004").getText());
        login("ACC-1004");
        assertEquals("Verified", element("status").getText());
        assertBalance("$1,000.00");

        login("ACC-1001");
        type("targetAccNo", "423456789");
        element("transferBtn").click();
        assertTrue(driver.getCurrentUrl().contains("transfer.html"));
        assertEquals("423456789", element("targetAccNo").getAttribute("value"));
        type("amount", "100");
        element("sendBtn").click();
        assertEquals("Transfer successful", msg());
        assertBalance("$900.00");
        element("backBtn").click();
        assertBalance("$900.00");

        login("ACC-1004");
        assertBalance("$1,100.00");
    }

    @Test
    void excessivelyLargeDepositDoesNotCorruptVisibleBalance() {
        login("ACC-1001");
        // El number kbeer awi w Number() byrg3 Infinity.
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
