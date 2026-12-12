package org.example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

public class LoginUITest extends BaseUITest {
    private void login(String clientId, String password, String role) {
        open("login.html", "");
        type("clientId", clientId); type("password", password);
        if (role != null) element(role).click();
        element("loginBtn").click();
    }
    @ParameterizedTest
    @CsvSource({
            "'',       pass123,   Client ID cannot be blank.",
            "ACC-12,   pass123,   Invalid format. Expected format: ACC-XXXX.",
            "ACC-1001, 123,       Password must be at least 4 characters long.",
            "ACC-1001, 123456789, Password cannot exceed 8 characters.",
            "ACC-1001, pass@1,    Password must contain alphanumeric characters only.",
            "ACC-1001, wrong1,    Invalid username or password"
    })
    void invalidLogin(String clientId, String password, String expected) {
        login(clientId, password, "roleClient");
        assertEquals(expected, msg());
    }
    @Test void roleIsRequired() {
        login("ACC-1001", "pass123", null);
        assertEquals("Please select a user role.", msg());
    }
    @Test void clientGoesToDashboard() {
        login("ACC-1001", "pass123", "roleClient");
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
    }
    @Test void adminGoesToAdminPage() {
        login("ACC-9001", "admin123", "roleAdmin");
        assertTrue(driver.getCurrentUrl().contains("admin.html"));
    }
    @Test void passwordIsMasked() {
        open("login.html", "");
        assertEquals("password", element("password").getAttribute("type"));
    }
}