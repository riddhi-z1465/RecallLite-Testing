
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class TC01_CreateAccount extends BaseTest {

    @Test
    public void createAccountTest() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        // STEP 1: Open login page
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));

        System.out.println("STEP 1: Login page opened");

        // STEP 2: Click Create Account tab
        WebElement createAccountTab = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Create Account']")
                )
        );

        createAccountTab.click();

        System.out.println("STEP 2: Create Account tab clicked");

        // STEP 3: Find registration fields
        WebElement emailField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='email']")
                )
        );

        WebElement passwordField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='password']")
                )
        );

        System.out.println("STEP 3: Registration form displayed");

        // STEP 4: Enter registration details
        String email = "recalltest"
                + System.currentTimeMillis()
                + "@gmail.com";

        String password = "Test@12345";

        emailField.clear();
        emailField.sendKeys(email);

        passwordField.clear();
        passwordField.sendKeys(password);

        System.out.println("STEP 4: Registration details entered");
        System.out.println("Email used: " + email);

        // STEP 5: Locate the actual form
        WebElement registrationForm =
                emailField.findElement(
                        By.xpath("./ancestor::form")
                );

        // STEP 6: Find submit button INSIDE the form
        List<WebElement> submitButtons =
                registrationForm.findElements(
                        By.cssSelector("button[type='submit']")
                );

        WebElement submitButton;

        if (!submitButtons.isEmpty()) {
            submitButton = submitButtons.get(0);
        } else {
            // Fallback: use the last button inside the form
            List<WebElement> formButtons =
                    registrationForm.findElements(
                            By.tagName("button")
                    );

            Assert.assertFalse(
                    formButtons.isEmpty(),
                    "No submit button found inside registration form"
            );

            submitButton =
                    formButtons.get(formButtons.size() - 1);
        }

        Assert.assertTrue(
                submitButton.isDisplayed()
                        && submitButton.isEnabled(),
                "Registration submit button is not clickable"
        );

        // STEP 7: Submit registration form
        submitButton.click();

        System.out.println("STEP 5: Registration form submitted");

        // STEP 8: Wait for navigation or visible response
        try {
            wait.until(driver ->
                    !driver.getCurrentUrl().contains("/login")
                            || hasVisibleError()
            );
        } catch (TimeoutException e) {
            System.out.println(
                    "No navigation or visible error detected within timeout."
            );
        }

        // STEP 9: Print final page details
        String finalUrl = driver.getCurrentUrl();

        String pageText =
                driver.findElement(By.tagName("body")).getText();

        System.out.println("\n========== REGISTRATION RESULT ==========");
        System.out.println("Final URL: " + finalUrl);
        System.out.println("Page content:");
        System.out.println(pageText);
        System.out.println("=========================================");

        // STEP 10: Check result
        boolean registrationError = hasVisibleError();

        if (registrationError) {
            Assert.fail(
                    "Registration failed. Website error: " + pageText
            );
        }

        Assert.assertFalse(
                finalUrl.contains("/login"),
                "Registration was not confirmed. The page is still on login."
        );

        System.out.println(
                "TC01 PASSED: Registration navigated away from login."
        );
    }

    private boolean hasVisibleError() {

        List<WebElement> elements = driver.findElements(
                By.cssSelector(
                        "[role='alert'], .error, .error-message"
                )
        );

        for (WebElement element : elements) {
            if (element.isDisplayed()
                    && !element.getText().trim().isEmpty()) {
                return true;
            }
        }

        return false;
    }
}
