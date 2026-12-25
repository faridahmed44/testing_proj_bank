package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

public class TransferUITest extends BaseUITest {
    private static final String FAILED = "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    private void send(String targetAccNo, String amount) {
        type("targetAccNo", targetAccNo); type("amount", amount);
        element("sendBtn").click();
    }
    @ParameterizedTest(name = "balance={0} amount={1}")
    @CsvSource({ "1000, -5", "1000, 0", "900, 950", "5000, 1000.01" })
    void invalidTransfer(String balance, String amount) {
        open("transfer.html", "?balance=" + balance);
        send("987654321", amount);
        assertEquals(FAILED, msg());
    }
    @ParameterizedTest
    @CsvSource({ "12345, Account number must be 9 digits", "123456789, Cannot transfer to the same account" })
    void invalidTarget(String targetAccNo, String expected) {
        open("transfer.html", "");
        send(targetAccNo, "100");
        assertEquals(expected, msg());
    }
    @Test void validTransfer() {
        open("transfer.html", "?balance=1000");
        send("987654321", "300");
        assertEquals("Transfer successful", msg());
        assertEquals("$700.00", element("balance").getAttribute("value"));
    }
    @Test void dailyTransferLimit() {
        open("transfer.html", "?balance=5000");
        send("987654321", "600"); send("987654321", "500");
        assertEquals(FAILED, msg());
    }
    @Test void transferBlockedWhenSuspended() {
        open("transfer.html", "?id=ACC-1002");
        assertFalse(element("sendBtn").isEnabled());
        assertEquals(FAILED, msg());
    }
    @Test void backReturnsToDashboard() {
        open("transfer.html", "?balance=1000");
        element("backBtn").click();
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }

    @Test void nonNumericAmount() {
        open("transfer.html", "?balance=1000");
        send("987654321", "abc");
        assertEquals("Please enter a valid amount", msg());
    }

    @Test void exactLimitIsAllowed() {
        open("transfer.html", "?balance=5000");
        send("987654321", "1000");
        assertEquals("Transfer successful", msg());
    }

    @ParameterizedTest   // nonexistent, Closed, Suspended, Unverified targets
    @CsvSource({ "999999999", "323456789", "223456789", "423456789" })
    void badTargetIsRejected(String target) {
        open("transfer.html", "?balance=1000");
        send(target, "100");
        assertEquals(FAILED, msg());
        assertEquals("$1000.00", element("balance").getAttribute("value"));
    }

    @ParameterizedTest
    @CsvSource({ "ACC-1003", "ACC-1004" }) // Closed, Unverified
    void sendDisabled(String id) {
        open("transfer.html", "?id=" + id);
        assertFalse(element("sendBtn").isEnabled());
    }
}