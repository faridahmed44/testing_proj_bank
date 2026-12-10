package org.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.JavascriptExecutor;

import static org.junit.jupiter.api.Assertions.*;

class AccountStateUITest extends BaseUITest {
    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedDashboardRejectsDirectTransactionInvocations(String status) {
        open("dashboard.html", "?status=" + status + "&balance=1000");
        type("amount", "50");
        for (String button : new String[]{"depositBtn", "withdrawBtn", "transferBtn"}) {
            assertFalse(element(button).isEnabled());
            invokeHandler(button);
            assertEquals("Transactions are not allowed for " + status + " accounts", msg());
            assertEquals("$1,000.00", element("balance").getAttribute("value"));
            assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
        }
        assertTrue(element("statementBtn").isEnabled());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Unverified", "Suspended", "Closed"})
    void restrictedTransferPageRejectsDirectSendInvocation(String status) {
        open("transfer.html", "?status=" + status + "&balance=1000");
        type("toAccount", "987654321");
        type("amount", "50");
        assertFalse(element("sendBtn").isEnabled());
        invokeHandler("sendBtn");
        assertEquals("Transfers are not allowed for " + status + " accounts", msg());
        assertEquals("$1000.00", element("balance").getAttribute("value"));
    }

    private void invokeHandler(String buttonId) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].onclick()", element(buttonId));
    }
}
