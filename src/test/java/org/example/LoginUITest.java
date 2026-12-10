package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginUITest extends BaseUITest {
    @Test void emptyFieldsShowError() {
        open("login.html", "");
        element("loginBtn").click();
        assertEquals("Username and password are required", msg());
    }
    @Test void wrongPasswordShowsError() {
        open("login.html", "");
        type("username", "john"); type("password", "wrong");
        element("loginBtn").click();
        assertEquals("Invalid username or password", msg());
    }
    @Test void validLoginOpensDashboard() {
        open("login.html", "");
        type("username", "john"); type("password", "pass123");
        element("loginBtn").click();
        assertTrue(driver.getCurrentUrl().contains("dashboard.html"));
        assertEquals("Verified", element("status").getText());
    }
    @Test void passwordIsMasked() {
        open("login.html", "");
        assertEquals("password", element("password").getAttribute("type"));
    }
}
