package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal Quick Check local scam pattern detection module.
 */
public class QuickCheckTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-006",
            module = "Quick Check",
            title = "Verify Quick Check page loading, sample chips, and category coverage",
            steps = "1. Navigate to /quick-check. 2. Verify heading, textarea, counter, sample chips, and 6 scan vector tags.",
            expected = "Quick Check loads with 0/5000 counter, 3 sample chips, and 6 local pattern vector cards."
    )
    public void verifyQuickCheckPageLoads() {
        navigateTo("/quick-check");
        Assert.assertEquals(driver.getTitle(), "Quick Check — SafeSignal");
        Assert.assertTrue(waitForVisible(By.id("message")).isDisplayed());
        Assert.assertEquals(waitForVisible(By.id("messageCounter")).getText().trim(), "0/5000");

        List<WebElement> chips = driver.findElements(By.cssSelector(".ss-sample-chip"));
        Assert.assertEquals(chips.size(), 3, "Expected 3 sample message chips");

        List<WebElement> vectors = driver.findElements(By.cssSelector(".ss-vector-tag"));
        Assert.assertEquals(vectors.size(), 6, "Expected 6 local pattern scan categories");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-007",
            module = "Quick Check",
            title = "Verify sample prompt chips populate textarea and update counter",
            steps = "1. Navigate to /quick-check. 2. Click each sample chip. 3. Verify textarea value and character counter.",
            expected = "Clicking each sample chip fills the textarea with data-sample and updates N/5000 counter."
    )
    public void verifySamplePromptChips() {
        navigateTo("/quick-check");
        List<WebElement> chips = driver.findElements(By.cssSelector(".ss-sample-chip"));
        Assert.assertEquals(chips.size(), 3);

        for (WebElement chip : chips) {
            String expectedSample = chip.getAttribute("data-sample");
            clickElement(chip);
            String actualValue = waitForVisible(By.id("message")).getAttribute("value");
            String counterText = waitForVisible(By.id("messageCounter")).getText().trim();
            Assert.assertEquals(actualValue, expectedSample, "Textarea did not populate sample text");
            Assert.assertEquals(counterText, expectedSample.length() + "/5000", "Counter mismatch");
        }
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-008",
            module = "Quick Check",
            title = "Verify empty and whitespace-only input validation",
            steps = "1. Click Check Message with empty textarea. 2. Check HTML5 required validity. 3. Enter spaces and submit.",
            testData = "Empty string & spaces ('   ')",
            expected = "Empty field fails HTML5 validation; whitespace submission shows error flash 'Paste a message to check first.'."
    )
    public void verifyEmptyAndWhitespaceInput() {
        navigateTo("/quick-check");
        By submitBtn = By.cssSelector("form.check-panel button[type='submit']");
        clickElement(submitBtn);
        Assert.assertTrue(isHtml5FieldInvalid(By.id("message")),
                "Empty Quick Check textarea should trigger HTML5 required validation");

        typeText(By.id("message"), "   ");
        clickElementNoPause(submitBtn);
        waitForAppPageReady();

        String flash = captureFlashMessage();
        demoPause();
        Assert.assertTrue(flash.contains("Paste a message to check first"),
                "Unexpected flash message for whitespace input: " + flash);
    }

    @DataProvider(name = "scamPatterns")
    public Object[][] scamPatternData() {
        return new Object[][]{
                {
                        "TC-009a",
                        "Bank KYC Phishing",
                        "URGENT: Your bank account will be frozen within 24 hours. Verify your PAN and KYC immediately at https://bit.ly/verify-kyc-now or call back.",
                        "Phishing"
                },
                {
                        "TC-009b",
                        "Fake Delivery Fee",
                        "Your parcel could not be delivered. Pay a small ₹25 redelivery fee using this link to reschedule your courier today.",
                        "Delivery"
                },
                {
                        "TC-009c",
                        "UPI QR & PIN Trap",
                        "Hi, I accidentally sent money to your UPI. Please scan this QR code and enter your UPI PIN to receive ₹5,000.",
                        "QR"
                },
                {
                        "TC-009d",
                        "Fake Job Registration",
                        "Congratulations! Remote work-from-home job paying ₹50,000/month. Pay ₹999 registration fee urgently to confirm your offer.",
                        "Job"
                },
                {
                        "TC-009e",
                        "Remote Access Refund",
                        "Customer support calling: install AnyDesk app immediately and share the 9 digit screen share code to get your refund.",
                        "Caution"
                }
        };
    }

    @Test(priority = 4, dataProvider = "scamPatterns")
    @TestMeta(
            id = "TC-009",
            module = "Quick Check",
            title = "Verify scam pattern detection and warning guidance",
            steps = "1. Navigate to /quick-check. 2. Enter suspicious message. 3. Click Check Message. 4. Verify risk panel, warnings, and next steps.",
            expected = "Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer."
    )
    public void verifyKnownScamPatterns(String tcId, String label, String suspiciousMessage, String expectedHint) {
        navigateTo("/quick-check");
        typeText(By.id("message"), suspiciousMessage);
        demoPause(0.5);
        clickElement(By.cssSelector("form.check-panel button[type='submit']"));
        waitForAppPageReady();

        WebElement resultPanel = waitForVisible(By.cssSelector("section.result-panel"));
        String panelClass = resultPanel.getAttribute("class");
        Assert.assertFalse(panelClass.contains("risk-low"),
                label + " should not be classified as risk-low. Panel class: " + panelClass);

        String panelText = resultPanel.getText();
        Assert.assertTrue(panelText.toLowerCase().contains("caution"),
                "Expected caution verdict in result panel: " + panelText);
        Assert.assertTrue(panelText.toLowerCase().contains("why it may be suspicious")
                        && panelText.toLowerCase().contains("recommended next steps"),
                "Missing warning or next-step sections in result panel");
        Assert.assertTrue(panelText.toLowerCase().contains(expectedHint.toLowerCase()),
                "Expected hint '" + expectedHint + "' in Quick Check output: " + panelText);
        Assert.assertTrue(resultPanel.findElements(By.cssSelector("ul li")).size() >= 3,
                "Expected detailed warning and guidance bullet points");
    }

    @Test(priority = 5)
    @TestMeta(
            id = "TC-010",
            module = "Quick Check",
            title = "Verify benign non-suspicious message returns low-risk guidance",
            steps = "1. Navigate to /quick-check. 2. Enter benign team meeting message. 3. Submit and check verdict.",
            testData = "Hi team, let us meet tomorrow at 10am for our project review.",
            expected = "Result panel has class risk-low with 'No strong indicators detected' and safety reminder."
    )
    public void verifyBenignMessageLowRiskResult() {
        navigateTo("/quick-check");
        typeText(By.id("message"), "Hi team, let us meet tomorrow at 10am for our project review.");
        demoPause(0.5);
        clickElement(By.cssSelector("form.check-panel button[type='submit']"));
        waitForAppPageReady();

        WebElement resultPanel = waitForVisible(By.cssSelector("section.result-panel.risk-low"));
        String text = resultPanel.getText();
        Assert.assertTrue(text.contains("No strong indicators detected"),
                "Expected low-risk heading, got: " + text);
        Assert.assertTrue(text.contains("does not guarantee"),
                "Expected disclaimer about prototype limitation, got: " + text);
    }
}
