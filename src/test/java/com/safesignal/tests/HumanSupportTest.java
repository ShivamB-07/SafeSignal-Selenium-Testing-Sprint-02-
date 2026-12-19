package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal Human Support availability, actions, and request validation.
 */
public class HumanSupportTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-024",
            module = "Human Support",
            title = "Verify Human Support page loading, availability status, and support actions",
            steps = "1. Navigate to /contact-human. 2. Check availability status card, 1930/cybercrime.gov.in guidance, and action links.",
            expected = "Human Support page displays live availability/queue status, 1930 emergency advice, and Assistant/Quick Check links."
    )
    public void verifyHumanSupportPageAndAvailability() {
        navigateTo("/contact-human");
        Assert.assertEquals(driver.getTitle(), "Contact Human Support — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector("main h1")).getText().trim(), "Contact Human Support");

        WebElement infoPanel = waitForVisible(By.cssSelector("aside.ss-info-panel"));
        String panelText = infoPanel.getText();
        Assert.assertTrue(panelText.contains("DESK AVAILABILITY")
                        && (panelText.contains("QUEUE ACTIVE") || panelText.toLowerCase().contains("online")),
                "Missing live desk availability or queue status: " + panelText);
        Assert.assertTrue(panelText.contains("1930") && panelText.contains("cybercrime.gov.in"),
                "Missing emergency 1930 / cybercrime.gov.in warning: " + panelText);

        Assert.assertTrue(!infoPanel.findElements(By.cssSelector("a[href='/assistant']")).isEmpty(),
                "Missing Ask AI Assistant action link");
        Assert.assertTrue(!infoPanel.findElements(By.cssSelector("a[href='/quick-check']")).isEmpty(),
                "Missing Quick Check action link");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-025",
            module = "Human Support",
            title = "Verify support request form controls and empty/whitespace validation",
            steps = "1. Navigate to /contact-human. 2. Verify form fields and 9 topic options. 3. Test empty and whitespace description validation.",
            testData = "Empty description & 15 spaces ('               ')",
            expected = "Form has optional contact/proof fields, 9 topics, required description, and rejects empty/whitespace input."
    )
    public void verifyHumanSupportFormAndValidation() {
        navigateTo("/contact-human");
        Assert.assertNull(waitForVisible(By.id("name")).getAttribute("required"));
        Assert.assertNull(waitForVisible(By.id("email")).getAttribute("required"));
        Assert.assertEquals(driver.findElement(By.id("proof_files")).getAttribute("type"), "file");

        List<WebElement> topics = new Select(waitForVisible(By.id("topic"))).getOptions();
        Assert.assertEquals(topics.size(), 9, "Expected 9 support topic options");

        By submitBtn = By.cssSelector("form.form-panel button[type='submit']");
        clickElement(submitBtn);
        Assert.assertTrue(isHtml5FieldInvalid(By.id("description")),
                "Empty support description should fail HTML5 required validation");

        typeText(By.id("description"), "               ");
        clickElementNoPause(submitBtn);
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/contact-human"),
                "Whitespace support submission should remain on /contact-human");
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertFalse(flash.isBlank(), "Expected validation flash message on whitespace submission");
    }
}
