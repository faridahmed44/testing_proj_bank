package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class AdminUITest extends BaseUITest {
    @Test void violationLocksDashboard() {
        open("admin.html", "");
        element("Violation-ACC-1001").click();
        assertEquals("Suspended", element("status-ACC-1001").getText());
        open("dashboard.html", "?id=ACC-1001");
        assertFalse(element("withdrawBtn").isEnabled());
    }
    @Test void closedAccountHasNoActions() {
        open("admin.html", "");
        for (String trigger : new String[]{"AdminVerify", "AdminReject", "Violation", "AdminClose", "Appeal"})
            assertFalse(element(trigger + "-ACC-1003").isEnabled());
    }

    @ParameterizedTest   // trigger, user, from, to
    @CsvSource({
            "AdminVerify, ACC-1004, Unverified, Verified",
            "AdminReject, ACC-1004, Unverified, Closed",
            "AdminClose,  ACC-1001, Verified,   Closed",
            "Appeal,      ACC-1002, Suspended,  Verified"
    })
    void validTransition(String trigger, String id, String from, String to) {
        open("admin.html", "");
        element(trigger + "-" + id).click();
        assertEquals(to, element("status-" + id).getText());
        String entry = id + ": " + trigger + " (" + from + " to " + to + ")";
        assertTrue(element("audit").getText().contains(entry));
    }
}