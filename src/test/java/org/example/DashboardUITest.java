package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import org.openqa.selenium.JavascriptExecutor;

public class DashboardUITest extends BaseUITest {
    @Test void dashboardRendersFields() {
        open("dashboard.html", "?status=Verified&balance=1000");
        assertEquals("John Doe", element("clientName").getAttribute("value"));
        assertEquals("123456789", element("accountNumber").getAttribute("value"));
        assertEquals("$1,000.00", element("balance").getAttribute("value"));
        assertEquals("Verified", element("status").getText());
    }
    @Test void infoFieldsAreReadOnly() {
        open("dashboard.html", "");
        assertNotNull(element("balance").getAttribute("readonly"));
        assertNotNull(element("accountNumber").getAttribute("readonly"));
    }
    @ParameterizedTest(name = "{0}: deposit={1} withdraw={2} transfer={3}")
    @CsvSource({
            "Verified,   true,  true,  true",
            "Suspended,  false, false, false",
            "Closed,     false, false, false",
            "Unverified, false, false, false"
    })
    void buttonsDependOnState(String status, boolean dep, boolean wd, boolean tr) {
        open("dashboard.html", "?id=" + idFor(status));
        assertEquals(status, element("status").getText());
        assertEquals(dep, element("depositBtn").isEnabled());
        assertEquals(wd, element("withdrawBtn").isEnabled());
        assertEquals(tr, element("transferBtn").isEnabled());
        assertTrue(element("statementBtn").isEnabled()); // view is always allowed
    }
    @Test void validDepositUpdatesBalance() {
        open("dashboard.html", "?balance=1000");
        type("amount", "200"); element("depositBtn").click();
        assertEquals("Deposit successful", msg());
        assertEquals("$1,200.00", element("balance").getAttribute("value"));
    }
    @ParameterizedTest(name = "amount=\"{0}\"")
    @CsvSource({ "'', Please enter a valid amount", "abc, Please enter a valid amount",
            "0, Amount must be greater than 0", "-50, Amount must be greater than 0",
            "1e309, Please enter a valid amount", "0.001, Please enter a valid amount" })  // NEW line

    void invalidDepositShowsError(String amount, String expected) {
        open("dashboard.html", "?balance=1000");
        type("amount", amount); element("depositBtn").click();
        assertEquals(expected, msg());
        assertEquals("$1,000.00", element("balance").getAttribute("value")); // unchanged
    }
    @Test void withdrawEqualToBalance() {
        open("dashboard.html", "?balance=1000");
        type("amount", "1000"); element("withdrawBtn").click();
        assertEquals("Withdrawal successful", msg());
        assertEquals("$0.00", element("balance").getAttribute("value"));
    }
    @Test void overdraftShowsError() {
        open("dashboard.html", "?balance=1000");
        type("amount", "1000.01"); element("withdrawBtn").click();
        assertEquals("Insufficient funds", msg());
        assertEquals("$1,000.00", element("balance").getAttribute("value"));
    }
    @Test void statementListsTransactions() {
        open("dashboard.html", "?balance=1000");
        element("statementBtn").click();
        assertEquals("No transactions yet", element("statement").getText());
        type("amount", "50"); element("depositBtn").click();
        element("statementBtn").click();
        assertTrue(element("statement").getText().contains("Deposit +50.00"));
    }
    @Test void transferButtonOpensTransferPage() {
        open("dashboard.html", "?status=Verified&balance=1000");
        element("transferBtn").click();
        assertTrue(driver.getCurrentUrl().contains("transfer.html"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Verified  | rgba(0, 128, 0, 1)",
            "Suspended | rgba(255, 165, 0, 1)",
            "Closed    | rgba(255, 0, 0, 1)"
    })
    void statusColour(String status, String colour) {
        open("dashboard.html", "?id=" + idFor(status));
        assertEquals(colour, element("status").getCssValue("color"));
    }

    @ParameterizedTest
    @CsvSource({ "'', Please enter a valid amount", "abc, Please enter a valid amount",
            "0, Amount must be greater than 0", "-50, Amount must be greater than 0" })
    void invalidWithdrawal(String amount, String expected) {
        open("dashboard.html", "?balance=1000");
        type("amount", amount); element("withdrawBtn").click();
        assertEquals(expected, msg());
        assertEquals("$1,000.00", element("balance").getAttribute("value"));
    }

    @ParameterizedTest
    @CsvSource({ "depositBtn", "withdrawBtn" })
    void forcedClickIsBlocked(String button) {
        open("dashboard.html", "?id=ACC-1003&balance=1000");
        type("amount", "100");
        ((JavascriptExecutor) driver).executeScript("arguments[0].disabled = false", element(button));
        element(button).click();
        assertEquals("$1,000.00", element("balance").getAttribute("value"));
    }

    private static String idFor(String status) {
        return switch (status) {
            case "Suspended" -> "ACC-1002";
            case "Closed" -> "ACC-1003";
            case "Unverified" -> "ACC-1004";
            default -> "ACC-1001";
        };
    }
}