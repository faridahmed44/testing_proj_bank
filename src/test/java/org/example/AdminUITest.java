package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
}