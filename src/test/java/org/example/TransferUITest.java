package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

public class TransferUITest extends BaseUITest {
    @ParameterizedTest(name = "to={0} amount={1}")
    @CsvSource({
            "12345,     100,  Account number must be 9 digits",
            "123456789, 100,  Cannot transfer to the same account",
            "987654321, -5,   Amount must be greater than 0",
            "987654321, 5001, Amount exceeds transfer limit of $5000",
            "987654321, 1500, Insufficient funds"
    })
    void invalidTransferShowsError(String to, String amount, String expected) {
        open("transfer.html", "?status=Verified&balance=1000");
        type("toAccount", to); type("amount", amount);
        element("sendBtn").click();
        assertEquals(expected, msg());
    }
    @Test void validTransfer() {
        open("transfer.html", "?status=Verified&balance=1000");
        type("toAccount", "987654321"); type("amount", "300");
        element("sendBtn").click();
        assertEquals("Transfer successful", msg());
        assertEquals("$700.00", element("balance").getAttribute("value"));
    }
    @Test void transferBlockedWhenSuspended() {
        open("transfer.html", "?status=Suspended&balance=1000");
        assertFalse(element("sendBtn").isEnabled());
        assertEquals("Transfers are not allowed for Suspended accounts", msg());
    }
    @Test void backReturnsToDashboard() {
        open("transfer.html", "?status=Verified&balance=1000");
        element("backBtn").click();
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }
}
