package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class AccountStateUITest extends BaseUITest {
    private static final String TRANSFER_FAILED =
            "Transfer failed: Check status, balance, or transfer limit ($1,000.00)";

    @ParameterizedTest
    @CsvSource({"ACC-1002, Suspended", "ACC-1003, Closed", "ACC-1004, Unverified"})
    void restrictedDashboardRejectsDirectTransactionInvocations(String id, String status) {
        open("dashboard.html", "?id=" + id + "&balance=1000");
        assertEquals(status, element("status").getText());
        type("amount", "50");
        type("targetAccNo", "123456789");
        // Direct call lel handler 3ashan ne5taber el check wara el button.
        for (String button : new String[]{"depositBtn", "withdrawBtn", "transferBtn"}) {
            assertFalse(element(button).isEnabled());
            invokeHandler(button);
            assertEquals("$1,000.00", element("balance").getAttribute("value"));
            assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
        }
        element("statementBtn").click();
        assertEquals("No transactions yet", element("statement").getText());
    }

    @ParameterizedTest
    @CsvSource({"ACC-1002, Suspended", "ACC-1003, Closed", "ACC-1004, Unverified"})
    void restrictedTransferPageRejectsDirectSendInvocation(String id, String status) {
        open("transfer.html", "?id=" + id + "&balance=1000");
        type("targetAccNo", "123456789");
        type("amount", "50");
        assertFalse(element("sendBtn").isEnabled());
        invokeHandler("sendBtn");
        assertEquals(TRANSFER_FAILED, msg());
        assertEquals("$1000.00", element("balance").getAttribute("value"));
    }

    @ParameterizedTest(name = "{1} + {2} -> {3}")
    @CsvSource({
        "ACC-1004, Unverified, AdminVerify, Verified",
        "ACC-1004, Unverified, AdminReject, Closed",
        "ACC-1004, Unverified, Violation, Unverified",
        "ACC-1004, Unverified, AdminClose, Unverified",
        "ACC-1004, Unverified, Appeal, Unverified",
        "ACC-1001, Verified, AdminVerify, Verified",
        "ACC-1001, Verified, AdminReject, Verified",
        "ACC-1001, Verified, Violation, Suspended",
        "ACC-1001, Verified, AdminClose, Closed",
        "ACC-1001, Verified, Appeal, Verified",
        "ACC-1002, Suspended, AdminVerify, Suspended",
        "ACC-1002, Suspended, AdminReject, Suspended",
        "ACC-1002, Suspended, Violation, Suspended",
        "ACC-1002, Suspended, AdminClose, Closed",
        "ACC-1002, Suspended, Appeal, Verified",
        "ACC-1003, Closed, AdminVerify, Closed",
        "ACC-1003, Closed, AdminReject, Closed",
        "ACC-1003, Closed, Violation, Closed",
        "ACC-1003, Closed, AdminClose, Closed",
        "ACC-1003, Closed, Appeal, Closed"
    })
    void adminTransitionsUpdateDashboardAccess(String id, String start, String event, String end) {
        open("admin.html", "");
        assertEquals(start, element("status-" + id).getText());
        boolean allowed = !start.equals(end);
        String button = event + "-" + id;
        assertEquals(allowed, element(button).isEnabled());
        if (allowed) {
            element(button).click();
            assertEquals("Status updated", msg());
            assertTrue(element("audit").getText().contains(id + ": " + event + " (" + start + " to " + end + ")"));
        } else {
            invokeHandler(button);
            assertEquals("Illegal transition: " + event + " from " + start, msg());
            assertEquals("", element("audit").getText());
        }
        assertEquals(end, element("status-" + id).getText());

        open("dashboard.html", "?id=" + id + "&balance=1000");
        assertEquals(end, element("status").getText());
        assertDashboardAccess("Verified".equals(end));
        assertEquals("$1,000.00", element("balance").getAttribute("value"));
    }

    @Test
    void suspensionUpdatesAlreadyOpenDashboard() {
        open("dashboard.html", "?id=ACC-1001&balance=1000");
        String dashboard = driver.getWindowHandle();
        assertDashboardAccess(true);
        driver.switchTo().newWindow(WindowType.TAB);
        String admin = driver.getWindowHandle();
        try {
            open("admin.html", "");
            element("Violation-ACC-1001").click();
            assertEquals("Suspended", element("status-ACC-1001").getText());
            driver.switchTo().window(dashboard);
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> element("status").getText().equals("Suspended"));
            assertDashboardAccess(false);
        } finally {
            driver.switchTo().window(admin);
            driver.close();
            driver.switchTo().window(dashboard);
        }
    }

    @ParameterizedTest(name = "{1} dashboard cannot be unlocked by URL")
    @CsvSource({"ACC-1002, Suspended", "ACC-1003, Closed", "ACC-1004, Unverified"})
    void restrictedDashboardCannotBeUnlockedByStatusQuery(String id, String status) {
        open("dashboard.html", "?id=" + id + "&status=Verified&balance=1000");
        type("amount", "100");
        invokeHandler("depositBtn");
        assertAll(
            () -> assertEquals(status, element("status").getText()),
            () -> assertDashboardAccess(false),
            () -> assertEquals("$1,000.00", element("balance").getAttribute("value"))
        );
    }

    @ParameterizedTest(name = "{1} transfer cannot be unlocked by URL")
    @CsvSource({"ACC-1002, Suspended", "ACC-1003, Closed", "ACC-1004, Unverified"})
    void restrictedTransferCannotBeUnlockedByStatusQuery(String id, String status) {
        open("transfer.html", "?id=" + id + "&status=Verified&balance=1000");
        type("targetAccNo", "123456789");
        type("amount", "100");
        invokeHandler("sendBtn");
        assertAll(
            () -> assertFalse(element("sendBtn").isEnabled()),
            () -> assertEquals(TRANSFER_FAILED, msg()),
            () -> assertEquals("$1000.00", element("balance").getAttribute("value"))
        );
    }

    @ParameterizedTest(name = "Transfer to {1} should be rejected")
    @CsvSource({"223456789, Suspended", "323456789, Closed", "423456789, Unverified"})
    void transferToRestrictedRecipientIsRejected(String target, String status) {
        open("transfer.html", "?id=ACC-1001&balance=1000");
        type("targetAccNo", target);
        type("amount", "100");
        element("sendBtn").click();
        assertAll(
            () -> assertEquals(TRANSFER_FAILED, msg()),
            () -> assertEquals("$1000.00", element("balance").getAttribute("value"))
        );
    }

    private void assertDashboardAccess(boolean allowed) {
        assertEquals(allowed, element("depositBtn").isEnabled());
        assertEquals(allowed, element("withdrawBtn").isEnabled());
        assertEquals(allowed, element("transferBtn").isEnabled());
        assertTrue(element("statementBtn").isEnabled());
    }

    private void invokeHandler(String buttonId) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].onclick()", element(buttonId));
    }
}
