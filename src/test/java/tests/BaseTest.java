
package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;
import java.util.List;

public class BaseTest {

    protected WebDriver driver;

    protected final String BASE_URL =
            "https://recalllite.vercel.app/";

    // Replace with the email printed by your successful TC01 run.
    protected final String TEST_EMAIL =
            "riddhizunjarrao669@gmail.com";

    protected final String TEST_PASSWORD =
            "123456";

    @BeforeMethod
    public void setUp() {

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);

        driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(3));

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(30));

        driver.get(BASE_URL + "login");

        System.out.println("Browser opened successfully");
        System.out.println("Opened: " + driver.getCurrentUrl());
    }

    protected void loginToApplication() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='email']")
                )
        );

        WebElement passwordField =
                driver.findElement(
                        By.cssSelector("input[type='password']")
                );

        emailField.clear();
        emailField.sendKeys(TEST_EMAIL);

        passwordField.clear();
        passwordField.sendKeys(TEST_PASSWORD);

        WebElement form =
                emailField.findElement(
                        By.xpath("./ancestor::form")
                );

        List<WebElement> submitButtons =
                form.findElements(
                        By.cssSelector("button[type='submit']")
                );

        Assert.assertFalse(
                submitButtons.isEmpty(),
                "Login submit button not found"
        );

        submitButtons.get(0).click();

        wait.until(d ->
                !d.getCurrentUrl().contains("/login")
        );

        System.out.println("Login successful");
        System.out.println("Current URL: " + driver.getCurrentUrl());
    }

    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
            System.out.println("Browser closed successfully");
        }
    }
}
