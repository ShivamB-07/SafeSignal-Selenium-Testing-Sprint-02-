package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal AI Safety Assistant and RAG-grounded guidance.
 */
public class AssistantTest extends BaseTest {

    private int getBotReplyCount() {
        return driver.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)")).size();
    }

    private WebElement sendAndWaitForReply(String message, int expectedBotCount) {
        typeText(By.id("chatMessage"), message);
        demoPause(0.4);
        clickElement(By.id("chatSend"));
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(30))
                .until(d -> getBotReplyCount() >= expectedBotCount);
        demoPause();
        List<WebElement> replies = driver.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)"));
        return replies.get(replies.size() - 1);
    }

    @Test(priority = 1)
    @TestMeta(
            id = "TC-011",
            module = "AI Assistant & RAG",
            title = "Verify AI Assistant page loading, RAG badge, and quick prompts",
            steps = "1. Navigate to /assistant. 2. Check heading, 16 guides badge, initial bot greeting, 4 chips, input, Send, and New chat.",
            expected = "Assistant interface loads with initial greeting, 4 sample prompt chips, and active chat controls."
    )
    public void verifyAssistantPageLoads() {
        navigateTo("/assistant");
        Assert.assertEquals(driver.getTitle(), "AI Safety Assistant — SafeSignal");
        Assert.assertTrue(waitForVisible(By.id("assistant")).getText().contains("16 local safety guides"));
        Assert.assertEquals(getBotReplyCount(), 1, "Expected initial bot greeting bubble");
        Assert.assertEquals(driver.findElements(By.cssSelector(".ss-sample-chip[data-prompt]")).size(), 4);
        Assert.assertTrue(waitForVisible(By.id("chatMessage")).isDisplayed());
        Assert.assertTrue(waitForVisible(By.id("chatSend")).isDisplayed());
        Assert.assertTrue(waitForVisible(By.id("chatReset")).isDisplayed());
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-012",
            module = "AI Assistant & RAG",
            title = "Verify OTP fraud scenario guidance and RAG source grounding",
            steps = "1. Navigate to /assistant. 2. Select 'Bank OTP call' chip and click Send. 3. Inspect reply content and displayed Sources.",
            testData = "Someone called claiming to be from my bank and asked for my OTP to prevent an account freeze.",
            expected = "Assistant warns against sharing OTP, advises contacting bank via official channel / 1930, and cites matching OTP/bank guides."
    )
    public void verifyOtpFraudScenarioAndSources() {
        navigateTo("/assistant");
        WebElement otpChip = driver.findElements(By.cssSelector(".ss-sample-chip[data-prompt]")).get(0);
        clickElement(otpChip);
        clickElement(By.id("chatSend"));
        wait.until(d -> getBotReplyCount() >= 2);
        demoPause();

        List<WebElement> botReplies = driver.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)"));
        WebElement reply = botReplies.get(botReplies.size() - 1);
        String bodyText = reply.findElement(By.cssSelector(".chat-bubble-body")).getText().toLowerCase();

        Assert.assertTrue(bodyText.contains("otp") && (bodyText.contains("bank") || bodyText.contains("official")),
                "Reply should directly address OTP and official bank verification: " + bodyText);
        Assert.assertTrue(bodyText.contains("1930") || bodyText.contains("cybercrime.gov.in"),
                "Reply should include emergency reporting guidance: " + bodyText);

        List<WebElement> sourceTitles = reply.findElements(By.cssSelector(".chat-sources .chat-source-title, .chat-sources .chat-source-link"));
        Assert.assertFalse(sourceTitles.isEmpty(), "Expected RAG source citations in .chat-sources");
        String joinedSources = sourceTitles.stream().map(WebElement::getText).reduce("", (a, b) -> a + " " + b).toLowerCase();
        Assert.assertTrue(joinedSources.contains("otp") || joinedSources.contains("bank"),
                "Displayed RAG sources should match OTP/bank fraud topic, got: " + joinedSources);
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-013",
            module = "AI Assistant & RAG",
            title = "Verify fake courier fee scenario and multi-turn follow-up guidance",
            steps = "1. Send parcel redelivery fee prompt. 2. Verify parcel/phishing guidance and sources. 3. Send follow-up question.",
            testData = "Parcel redelivery fee text + follow-up 'Should I pay the small redelivery fee or verify with the courier directly?'",
            expected = "Both initial and follow-up replies advise not paying via unfamiliar link, verifying with courier directly, and cite delivery guide."
    )
    public void verifyCourierLinkAndFollowUpConversation() {
        navigateTo("/assistant");
        WebElement parcelChip = driver.findElements(By.cssSelector(".ss-sample-chip[data-prompt]")).get(1);
        clickElement(parcelChip);
        clickElement(By.id("chatSend"));
        wait.until(d -> getBotReplyCount() >= 2);
        demoPause();

        WebElement firstReply = driver.findElements(By.cssSelector("#chatMessages .chat-bubble.bot:not(.typing)")).get(1);
        String firstBody = firstReply.findElement(By.cssSelector(".chat-bubble-body")).getText().toLowerCase();
        Assert.assertTrue(firstBody.contains("delivery") || firstBody.contains("parcel"),
                "Expected delivery/parcel guidance: " + firstBody);

        WebElement followUpReply = sendAndWaitForReply(
                "Should I pay the small redelivery fee or verify with the courier directly?", 3
        );
        String followText = followUpReply.findElement(By.cssSelector(".chat-bubble-body")).getText().toLowerCase();
        Assert.assertTrue(followText.contains("do not pay") && followText.contains("courier"),
                "Follow-up reply should explicitly advise not paying and verifying with courier: " + followText);

        String sourcesText = followUpReply.findElement(By.cssSelector(".chat-sources")).getText().toLowerCase();
        Assert.assertTrue(sourcesText.contains("delivery") || sourcesText.contains("parcel"),
                "Follow-up sources should cite Delivery and parcel scams guide: " + sourcesText);
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-014",
            module = "AI Assistant & RAG",
            title = "Verify empty input guard and out-of-scope gibberish handling",
            steps = "1. Click Send with empty input. 2. Enter whitespace and click Send. 3. Send gibberish text and check fallback response.",
            testData = "Empty, '   ', 'asdfghjkl 12345 xyz'",
            expected = "Empty triggers HTML5 required; whitespace is ignored; gibberish receives honest out-of-scope fallback."
    )
    public void verifyEmptyAndInvalidAssistantInput() {
        navigateTo("/assistant");
        clickElement(By.id("chatSend"));
        Assert.assertTrue(isHtml5FieldInvalid(By.id("chatMessage")),
                "Empty assistant input should fail HTML5 required validation");

        typeText(By.id("chatMessage"), "   ");
        clickElement(By.id("chatSend"));
        Assert.assertEquals(getBotReplyCount(), 1,
                "Whitespace-only input should not submit a chat message");

        WebElement reply = sendAndWaitForReply("asdfghjkl 12345 xyz", 2);
        String replyText = reply.getText().toLowerCase();
        Assert.assertTrue(replyText.contains("does not cover") || replyText.contains("provide details"),
                "Expected out-of-scope fallback message for gibberish input, got: " + replyText);
    }

    @Test(priority = 5)
    @TestMeta(
            id = "TC-015",
            module = "AI Assistant & RAG",
            title = "Verify New chat button clears conversation and restores initial greeting",
            steps = "1. Send a question and wait for reply. 2. Click New chat (#chatReset). 3. Verify chat bubble count and input reset.",
            testData = "A stranger wants me to scan a QR code to receive money.",
            expected = "Chat resets to 1 initial bot greeting bubble and clears user/bot history."
    )
    public void verifyNewChatReset() {
        navigateTo("/assistant");
        sendAndWaitForReply("A stranger wants me to scan a QR code to receive money.", 2);
        Assert.assertTrue(driver.findElements(By.cssSelector("#chatMessages .chat-bubble")).size() >= 3);

        clickElement(By.id("chatReset"));
        List<WebElement> bubblesAfterReset = driver.findElements(By.cssSelector("#chatMessages .chat-bubble"));
        Assert.assertEquals(bubblesAfterReset.size(), 1, "New chat should reset messages to initial greeting only");
        Assert.assertTrue(bubblesAfterReset.get(0).getText().contains("Tell me what happened"));
        Assert.assertEquals(waitForVisible(By.id("chatMessage")).getAttribute("value"), "");
    }
}
