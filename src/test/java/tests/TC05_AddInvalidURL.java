
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC05_AddInvalidURL extends BaseTest {

    @Test
    public void addInvalidURLTest() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        // STEP 1: Login
        loginToApplication();

        System.out.println("STEP 1: Login successful");

        // STEP 2: Wait for dashboard
        wait.until(ExpectedConditions.urlContains("/dashboard"));

        System.out.println("STEP 2: Dashboard opened");

        // STEP 3: Locate URL input field
        WebElement urlField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='url']")
                )
        );

        System.out.println("STEP 3: URL input field found");

        // STEP 4: Enter invalid URL
        String invalidURL = "www.example.com";

        urlField.clear();
        urlField.sendKeys(invalidURL);

        System.out.println("STEP 4: Invalid URL entered: " + invalidURL);

        // STEP 5: Check browser URL validation
        JavascriptExecutor js =
                (JavascriptExecutor) driver;

        Boolean isValid = (Boolean) js.executeScript(
                "return arguments[0].checkValidity();",
                urlField
        );

        System.out.println("STEP 5: Browser URL validity: " + isValid);

        // STEP 6: Find Add Article button
        WebElement articleForm =
                urlField.findElement(By.xpath("./ancestor::form"));

        WebElement addArticleButton =
                articleForm.findElement(
                        By.cssSelector("button[type='submit']")
                );

        // STEP 7: Attempt form submission
        addArticleButton.click();

        System.out.println("STEP 6: Add Article button clicked");

        // STEP 8: Verify invalid URL was rejected
        Boolean validationAfterClick = (Boolean) js.executeScript(
                "return arguments[0].checkValidity();",
                urlField
        );

        boolean stayedOnDashboard =
                driver.getCurrentUrl().contains("/dashboard");

        System.out.println("\n========== TC05 RESULT ==========");
        System.out.println("Invalid URL: " + invalidURL);
        System.out.println("URL validity: " + validationAfterClick);
        System.out.println("Stayed on dashboard: " + stayedOnDashboard);
        System.out.println("=================================");

        Assert.assertFalse(
                validationAfterClick,
                "Invalid URL was accepted by browser validation."
        );

        Assert.assertTrue(
                stayedOnDashboard,
                "Unexpected navigation after invalid URL submission."
        );

        System.out.println(
                "TC05 PASSED: Invalid URL was rejected successfully."
        );
    }
}
