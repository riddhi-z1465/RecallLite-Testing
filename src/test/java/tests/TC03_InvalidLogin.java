
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class TC03_InvalidLogin extends BaseTest {

    @Test
    public void invalidLoginTest() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        // STEP 1: Open login page
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        ));

        System.out.println("STEP 1: Login page opened");

        // STEP 2: Select Sign In tab
        WebElement signInTab = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[normalize-space()='Sign In']")
                )
        );

        signInTab.click();

        System.out.println("STEP 2: Sign In selected");

        // STEP 3: Locate email and password fields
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

        System.out.println("STEP 3: Login form displayed");

        // STEP 4: Enter invalid credentials
        String invalidEmail = "wronguser987654@gmail.com";
        String invalidPassword = "WrongPassword@999";

        emailField.clear();
        emailField.sendKeys(invalidEmail);

        passwordField.clear();
        passwordField.sendKeys(invalidPassword);

        System.out.println("STEP 4: Invalid credentials entered");

        // STEP 5: Locate login form
        WebElement loginForm =
                emailField.findElement(
                        By.xpath("./ancestor::form")
                );

        // STEP 6: Locate submit button
        List<WebElement> submitButtons =
                loginForm.findElements(
                        By.cssSelector("button[type='submit']")
                );

        Assert.assertFalse(
                submitButtons.isEmpty(),
                "Sign In submit button not found"
        );

        WebElement submitButton = submitButtons.get(0);

        wait.until(ExpectedConditions.elementToBeClickable(
                submitButton
        ));

        // STEP 7: Click Sign In
        submitButton.click();

        System.out.println("STEP 5: Sign In button clicked");

        // STEP 8: Wait for application response
        try {
            wait.until(driver ->
                    hasVisibleError()
                            || !driver.getCurrentUrl().contains("/login")
            );
        } catch (org.openqa.selenium.TimeoutException e) {
            System.out.println("No response detected within timeout.");
        }

        // STEP 9: Capture result
        String finalUrl = driver.getCurrentUrl();

        String pageText =
                driver.findElement(By.tagName("body")).getText();

        System.out.println("\n========== INVALID LOGIN RESULT ==========");
        System.out.println("Final URL: " + finalUrl);
        System.out.println("Page content:");
        System.out.println(pageText);
        System.out.println("==========================================");

        // STEP 10: Verify invalid login was rejected
        boolean errorDisplayed = hasVisibleError();

        boolean remainedOnLogin =
                finalUrl.contains("/login");

        Assert.assertTrue(
                errorDisplayed || remainedOnLogin,
                "Invalid login was accepted. User navigated away from login."
        );

        System.out.println(
                "TC03 PASSED: Invalid login was not accepted."
        );
    }

    // Check whether an error message is displayed
    private boolean hasVisibleError() {

        List<WebElement> errorElements =
                driver.findElements(
                        By.cssSelector(
                                "[role='alert'], .error, .error-message"
                        )
                );

        for (WebElement element : errorElements) {

            if (element.isDisplayed()
                    && !element.getText().trim().isEmpty()) {

                return true;
            }
        }

        return false;
    }
}
