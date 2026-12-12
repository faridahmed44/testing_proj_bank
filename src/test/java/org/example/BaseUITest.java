package org.example;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.net.URL;
import static org.junit.jupiter.api.Assertions.*;

// Shared setup for all UI test classes
public abstract class BaseUITest {
    protected static WebDriver driver;

    @BeforeAll static void start() { driver = new ChromeDriver(); }
    @AfterAll  static void stop()  { driver.quit(); }

    // NEW: clears saved data after each test
    @AfterEach void clearData() { ((JavascriptExecutor) driver).executeScript("localStorage.clear()"); }

    // Opens a page from resources/ui with an optional query, e.g. "?status=Closed"
    protected void open(String page, String query) {
        URL url = BaseUITest.class.getResource("/ui/" + page);
        assertNotNull(url, "Page not found: " + page);
        driver.get(url.toString() + query);
    }
    protected WebElement element(String id) { return driver.findElement(By.id(id)); }
    protected String msg() { return element("msg").getText(); }
    protected void type(String id, String text) { element(id).clear(); element(id).sendKeys(text); }
}