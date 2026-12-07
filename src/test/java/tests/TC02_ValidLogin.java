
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

public class TC02_ValidLogin extends BaseTest {

    @Test
    public void validLoginTest() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(20));

        // Use an account that has ALREADY been registered successfully.
        // Replace these values with your own test account credentials.
        String email = "riddhizunjarrao669@gmail.com";
        String password = "123456";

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

        // STEP 4: Enter valid credentials
        emailField.clear();
        emailField.sendKeys(email);

        passwordField.clear();
        passwordField.sendKeys(password);

        System.out.println("STEP 3: Valid credentials entered");

        // STEP 5: Locate login form
        WebElement loginForm =
                emailField.findElement(
                        By.xpath("./ancestor::form")
                );

        // STEP 6: Locate submit button inside form
        List<WebElement> submitButtons =
                loginForm.findElements(
                        By.cssSelector("button[type='submit']")
                );

        Assert.assertFalse(
                submitButtons.isEmpty(),
                "Sign In submit button was not found"
        );

        WebElement submitButton = submitButtons.get(0);

        wait.until(ExpectedConditions.elementToBeClickable(
                submitButton
        ));

        // STEP 7: Click Sign In
        submitButton.click();

        System.out.println("STEP 4: Sign In clicked");

        // STEP 8: Wait for navigation or an error
        try {
            wait.until(driver ->
                    !driver.getCurrentUrl().contains("/login")
                            || hasVisibleError()
            );
        } catch (TimeoutException e) {
            System.out.println(
                    "No navigation or visible error detected."
            );
        }

        // STEP 9: Capture actual result
        String finalUrl = driver.getCurrentUrl();

        String pageText =
                driver.findElement(By.tagName("body")).getText();

        System.out.println("\n========== LOGIN RESULT ==========");
        System.out.println("Final URL: " + finalUrl);
        System.out.println("Page content:");
        System.out.println(pageText);
        System.out.println("==================================");

        // STEP 10: Verify login
        Assert.assertFalse(
                hasVisibleError(),
                "Login error displayed: " + pageText
        );

        Assert.assertFalse(
                finalUrl.contains("/login"),
                "Login was not confirmed. Still on login page."
        );

        System.out.println(
                "TC02 PASSED: User logged in and navigated away from login."
        );
    }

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
