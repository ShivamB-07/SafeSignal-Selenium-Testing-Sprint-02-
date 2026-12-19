package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.regex.Pattern;

/**
 * End-to-End user journey tests across multiple SafeSignal modules.
 */
public class EndToEndTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-040",
            module = "End-to-End Workflows",
            title = "E2E Journey 1: Homepage Quick Check triage followed by AI Assistant guidance",
            steps = "1. Submit suspicious KYC message from homepage hero bar. 2. Verify High caution result. 3. Navigate to AI Assistant and ask follow-up.",
            testData = "URGENT: Your bank account will be frozen. Verify KYC now at https://bit.ly/kyc-e2e",
            expected = "Quick Check flags High caution, navigates cleanly to AI Assistant, and assistant responds with grounded OTP/phishing guidance and sources."
    )
    public void e2eQuickCheckToAiAssistantFlow() {
        typeText(By.id("heroMessageInput"),
                "URGENT: Your bank account will be frozen. Verify KYC now at https://bit.ly/kyc-e2e");
        clickElement(By.cssSelector("#heroCaptureForm .ss-capture-btn"));
        waitForAppPageReady();

        WebElement resultPanel = waitForVisible(By.cssSelector("section.result-panel.risk-high"));
        Assert.assertTrue(resultPanel.getText().contains("High caution"));

        clickElement(By.cssSelector("section.result-panel a[href='/assistant']"));
        waitForAppPageReady();
        Assert.assertEquals(driver.getTitle(), "AI Safety Assistant — SafeSignal");

        typeText(By.id("chatMessage"), "I received a suspicious bank KYC link. How should I verify if it is genuine?");
        clickElement(By.id("chatSend"));
        wait.until(d -> d.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)")).size() >= 2);
        demoPause();

        List<WebElement> replies = driver.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)"));
        WebElement reply = replies.get(replies.size() - 1);
        String replyText = reply.getText().toLowerCase();
        Assert.assertTrue(replyText.contains("official") && (replyText.contains("phishing") || replyText.contains("bank")),
                "Assistant E2E reply did not give relevant official verification guidance: " + replyText);
        Assert.assertFalse(reply.findElements(By.cssSelector(".chat-sources-item")).isEmpty(),
                "Expected RAG source citations in E2E assistant response");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-041",
            module = "End-to-End Workflows",
            title = "E2E Journey 2: Anonymous Query Submission followed by Private Query Tracking",
            steps = "1. Click 'Submit a Query' from homepage. 2. Fill Fake Delivery query ([QA E2E TEST]). 3. Capture SS-XXXXXXXX & Access Code. 4. Track on /check-query.",
            testData = "Category=Fake Delivery, Name=QA E2E Tester, Consent=false",
            expected = "Query submission produces SS-XXXXXXXX & 10-char code, which retrieves Open status and exact details on /query-status/SS-XXXXXXXX."
    )
    public void e2eQuerySubmissionToTrackingFlow() {
        clickElement(By.cssSelector("a.header-cta[href='/submit']"));
        waitForAppPageReady();
        Assert.assertEquals(driver.getTitle(), "Submit a Query — SafeSignal");

        String e2eDesc = "[QA E2E TEST - SAFE IGNORE] Fake courier SMS asking ₹25 redelivery fee via unknown shortened URL.";
        typeText(By.id("name"), "QA E2E Tester");
        typeText(By.id("email"), "qa.e2e.test@example.com");
        selectByVisibleText(By.id("category"), "Fake Delivery");
        typeText(By.id("description"), e2eDesc);
        demoPause(0.5);

        clickElement(By.cssSelector("button.query-submit"));
        waitForAppPageReady();

        Assert.assertEquals(driver.getTitle(), "Query Submitted — SafeSignal");
        List<WebElement> creds = waitForVisible(By.cssSelector(".ticket-credentials"))
                .findElements(By.tagName("strong"));
        String refId = creds.get(0).getText().trim();
        String accessCode = creds.get(1).getText().trim();

        Assert.assertTrue(Pattern.matches("SS-[A-Z0-9]{8}", refId), "Invalid Reference ID: " + refId);
        Assert.assertEquals(accessCode.length(), 10, "Invalid Access Code length");

        clickElement(By.cssSelector(".ticket-actions a[href='/check-query']"));
        waitForAppPageReady();

        typeText(By.id("reference"), refId);
        typeText(By.id("access_code"), accessCode);
        demoPause(0.5);
        clickElement(By.cssSelector("form.anonymous-query-form button[type='submit']"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().contains("/query-status/" + refId));
        Assert.assertEquals(waitForVisible(By.cssSelector(".status-pill")).getText().trim(), "Open");
        String statusCardText = waitForVisible(By.cssSelector(".query-status-card")).getText();
        Assert.assertTrue(statusCardText.contains("Fake Delivery") && statusCardText.contains(e2eDesc),
                "Tracked status card did not match submitted E2E query: " + statusCardText);
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-042",
            module = "End-to-End Workflows",
            title = "E2E Journey 3: Homepage Menu navigation to Cyber-Safety Quiz completion and restart",
            steps = "1. Open Menu on homepage and click Cyber-Safety Quiz. 2. Complete all 6 scenarios accurately. 3. Assert 6 / 6 score and click Try again.",
            expected = "User navigates from homepage menu, scores 6 / 6 ('Cyber Safe.'), and restarts cleanly at Scenario 1 of 6."
    )
    public void e2eHomepageMenuToQuizCompletionFlow() {
        clickElement(By.id("menuToggle"));
        clickElement(By.cssSelector("#siteMenu a[href='/quiz']"));
        waitForAppPageReady();
        Assert.assertEquals(driver.getTitle(), "Cyber-Safety Quiz — SafeSignal");

        int[] correctOptionIndices = {0, 1, 1, 0, 1, 1};
        for (int i = 0; i < correctOptionIndices.length; i++) {
            List<WebElement> options = driver.findElements(By.cssSelector("#answers .answer-option"));
            clickElement(options.get(correctOptionIndices[i]));
            Assert.assertTrue(waitForVisible(By.id("explanation")).getText().startsWith("Correct."));
            clickElement(By.id("nextQuestion"));
        }

        Assert.assertEquals(waitForVisible(By.id("scoreTitle")).getText().trim(), "You scored 6 / 6");
        Assert.assertTrue(waitForVisible(By.id("scoreMessage")).getText().contains("Cyber Safe."));
        clickElement(By.id("tryAgain"));
        Assert.assertEquals(waitForVisible(By.id("quizProgress")).getText().trim(), "Scenario 1 of 6");
    }
}
