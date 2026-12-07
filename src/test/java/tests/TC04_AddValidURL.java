
package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class TC04_AddValidURL extends BaseTest {

    @Test
    public void addValidURLTest() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(30));

        // STEP 1: Login
        loginToApplication();

        System.out.println("STEP 1: Login successful");

        // STEP 2: Open dashboard
        wait.until(ExpectedConditions.urlContains("/dashboard"));

        System.out.println("STEP 2: Dashboard opened");

        // STEP 3: Enter valid URL
        String validURL =
                "https://www.geeksforgeeks.org/python/python-string-methods/";

        WebElement urlField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("input[type='url']")
                )
        );

        urlField.clear();
        urlField.sendKeys(validURL);

        System.out.println("STEP 3: URL entered: " + validURL);

        // STEP 4: Find Add Article button
        WebElement articleForm =
                urlField.findElement(By.xpath("./ancestor::form"));

        WebElement addArticleButton =
                articleForm.findElement(
                        By.cssSelector("button[type='submit']")
                );

        wait.until(
                ExpectedConditions.elementToBeClickable(addArticleButton)
        );

        // STEP 5: Submit URL
        addArticleButton.click();

        System.out.println("STEP 4: Add Article button clicked");

        // STEP 6: Wait for successful processing or error
        WebDriverWait processingWait =
                new WebDriverWait(driver, Duration.ofSeconds(120));

        try {
            processingWait.until(d -> {

                String text = d.findElement(By.tagName("body"))
                        .getText().toLowerCase();

                return text.contains(
                        "article scraped and indexed"
                ) || text.contains("failed to scrape")
                        || text.contains("scraping failed")
                        || text.contains("error extracting");
            });

        } catch (org.openqa.selenium.TimeoutException e) {

            Assert.fail(
                    "Article processing did not finish within 120 seconds."
            );
        }

        // STEP 7: Verify success message
        String pageContent =
                driver.findElement(By.tagName("body")).getText();

        String lowerPageContent = pageContent.toLowerCase();

        boolean successMessage =
                lowerPageContent.contains(
                        "article scraped and indexed"
                );

        System.out.println("\n========== TC04 RESULT ==========");
        System.out.println("URL: " + validURL);
        System.out.println("Success message: " + successMessage);
        System.out.println("\nDashboard content:");
        System.out.println(pageContent);
        System.out.println("=================================");

        // STEP 8: Assert result
        Assert.assertTrue(
                successMessage,
                "Article was not successfully scraped and indexed."
        );

        System.out.println(
                "TC04 PASSED: Valid URL submitted and article indexed successfully."
        );
    }
}
