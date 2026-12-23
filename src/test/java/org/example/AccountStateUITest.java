package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AccountStateUITest extends BaseUITest {

    @ParameterizedTest
    @CsvSource({
        "ACC-1002, Suspended",
        "ACC-1003, Closed",
        "ACC-1004, Unverified"
    })
    void restrictedDashboardDisablesTransactions(
            String id, String status) {

        open("dashboard.html", "?id=" + id + "&balance=1000");

        assertEquals(status, element("status").getText());
        assertDashboardAccess(false);
        assertEquals("$1,000.00",
                element("balance").getAttribute("value"));

        element("statementBtn").click();
        assertEquals("No transactions yet",
                element("statement").getText());
    }

    @ParameterizedTest
    @CsvSource({
        "ACC-1002, Suspended",
        "ACC-1003, Closed",
        "ACC-1004, Unverified"
    })
    void restrictedTransferPageDisablesSend(
            String id, String status) {

        open("transfer.html", "?id=" + id + "&balance=1000");

        assertFalse(element("sendBtn").isEnabled());
        assertEquals("$1000.00",
                element("balance").getAttribute("value"));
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
    void adminTransitionUpdatesDashboard(
            String id, String start, String event, String expected) {

        open("admin.html", "");

        assertEquals(start, element("status-" + id).getText());

        String button = event + "-" + id;
        boolean allowed = !start.equals(expected);

        assertEquals(allowed, element(button).isEnabled());

        if (allowed) {
            element(button).click();

            assertEquals("Status updated", msg());

            assertTrue(element("audit").getText().contains(
                id + ": " + event + " (" + start + " to " + expected + ")"
            ));
        }

        assertEquals(expected,
                element("status-" + id).getText());

        open("dashboard.html", "?id=" + id + "&balance=1000");

        assertEquals(expected, element("status").getText());
        assertDashboardAccess("Verified".equals(expected));

        assertEquals("$1,000.00",
                element("balance").getAttribute("value"));
    }

    @Test
    void verificationAndSuspensionUpdateDashboard() {
        open("admin.html", "");

        element("AdminVerify-ACC-1004").click();
        assertEquals("Verified",
                element("status-ACC-1004").getText());

        element("Violation-ACC-1004").click();
        assertEquals("Suspended",
                element("status-ACC-1004").getText());

        open("dashboard.html", "?id=ACC-1004&balance=1000");

        assertEquals("Suspended", element("status").getText());
        assertDashboardAccess(false);
    }

    @Test
    void appealRestoresDashboardAccess() {
        open("admin.html", "");

        element("Appeal-ACC-1002").click();

        assertEquals("Verified",
                element("status-ACC-1002").getText());

        open("dashboard.html", "?id=ACC-1002&balance=1000");

        assertEquals("Verified", element("status").getText());
        assertDashboardAccess(true);
    }

    private void assertDashboardAccess(boolean allowed) {
        assertEquals(allowed, element("depositBtn").isEnabled());
        assertEquals(allowed, element("withdrawBtn").isEnabled());
        assertEquals(allowed, element("transferBtn").isEnabled());

        assertTrue(element("statementBtn").isEnabled());
    }
}
