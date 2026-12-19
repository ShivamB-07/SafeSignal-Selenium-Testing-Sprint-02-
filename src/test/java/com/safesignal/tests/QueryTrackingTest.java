package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal anonymous query tracking module.
 */
public class QueryTrackingTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-020",
            module = "Query Tracking",
            title = "Verify Check My Query page loading and format instructions",
            steps = "1. Navigate to /check-query. 2. Verify heading, reference ID pattern, access code field, and recovery note.",
            expected = "Check My Query page loads with SS-[A-Z0-9]{8} input pattern and privacy recovery guidance."
    )
    public void verifyTrackingPageLoads() {
        navigateTo("/check-query");
        Assert.assertEquals(driver.getTitle(), "Check My Query — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector(".anonymous-query-page h1")).getText().trim(),
                "Check your query status.");

        WebElement refInput = waitForVisible(By.id("reference"));
        Assert.assertEquals(refInput.getAttribute("pattern"), "SS-[A-Z0-9]{8}");
        Assert.assertNotNull(refInput.getAttribute("required"));
        Assert.assertNotNull(waitForVisible(By.id("access_code")).getAttribute("required"));
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-021",
            module = "Query Tracking",
            title = "Verify empty and malformed reference format validation",
            steps = "1. Click Check status with empty fields. 2. Enter malformed lowercase 'ss-badref' and check HTML5 pattern validity.",
            testData = "Empty fields & 'ss-badref'",
            expected = "HTML5 required and pattern validation block empty and malformed submissions on /check-query."
    )
    public void verifyEmptyAndMalformedTrackingFields() {
        navigateTo("/check-query");
        By submitBtn = By.cssSelector("form.anonymous-query-form button[type='submit']");
        clickElement(submitBtn);
        Assert.assertTrue(isHtml5FieldInvalid(By.id("reference")),
                "Empty reference ID should fail HTML5 validation");

        typeText(By.id("reference"), "ss-badref");
        typeText(By.id("access_code"), "INVALID123");
        clickElement(submitBtn);
        Assert.assertTrue(isHtml5FieldInvalid(By.id("reference")),
                "Malformed lowercase reference ID should fail pattern SS-[A-Z0-9]{8}");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/check-query"));
    }

    @DataProvider(name = "invalidTrackingCredentials")
    public Object[][] invalidTrackingData() {
        return new Object[][]{
                {"TC-022a", "SS-TEST0000 + INVALID123", "SS-TEST0000", "INVALID123"},
                {"TC-022b", "SS-99999999 + WRONG00000", "SS-99999999", "WRONG00000"}
        };
    }

    @Test(priority = 3, dataProvider = "invalidTrackingCredentials")
    @TestMeta(
            id = "TC-022",
            module = "Query Tracking",
            title = "Verify invalid reference credentials display error message",
            steps = "1. Navigate to /check-query. 2. Enter non-matching SS reference ID and access code. 3. Submit.",
            expected = "Stays on /check-query and displays flash error 'We could not verify that reference and access code...'."
    )
    public void verifyInvalidTrackingCredentials(String tcId, String label, String refId, String accessCode) {
        navigateTo("/check-query");
        typeText(By.id("reference"), refId);
        typeText(By.id("access_code"), accessCode);
        demoPause(0.4);
        clickElementNoPause(By.cssSelector("form.anonymous-query-form button[type='submit']"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/check-query"),
                "Invalid tracking credentials should remain on /check-query");
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertTrue(flash.contains("We could not verify that reference and access code"),
                "Unexpected tracking error flash: " + flash);
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-023",
            module = "Query Tracking",
            title = "Verify valid reference credentials retrieve live query status",
            steps = "1. Submit an identifiable QA query to obtain live Reference ID & Access Code. 2. Enter them on /check-query. 3. Verify status card.",
            testData = "Freshly generated SS-XXXXXXXX & 10-char access code",
            expected = "Navigates to /query-status/SS-XXXXXXXX showing Open status, category, and exact submitted description."
    )
    public void verifyValidTrackingCredentials() {
        navigateTo("/submit");
        selectByVisibleText(By.id("category"), "OTP Fraud");
        String uniqueDesc = "[QA TRACKING TEST - SAFE IGNORE] Verifying valid anonymous query tracking status retrieval.";
        typeText(By.id("description"), uniqueDesc);
        clickElement(By.cssSelector("button.query-submit"));
        waitForAppPageReady();

        List<WebElement> creds = waitForVisible(By.cssSelector(".ticket-credentials"))
                .findElements(By.tagName("strong"));
        String refId = creds.get(0).getText().trim();
        String accessCode = creds.get(1).getText().trim();

        navigateTo("/check-query");
        typeText(By.id("reference"), refId);
        typeText(By.id("access_code"), accessCode);
        demoPause(0.5);
        clickElement(By.cssSelector("form.anonymous-query-form button[type='submit']"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().contains("/query-status/" + refId),
                "Expected redirect to /query-status/" + refId + ", got: " + driver.getCurrentUrl());
        Assert.assertEquals(driver.getTitle(), "Query Status — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector(".anonymous-query-page h1")).getText().trim(), refId);
        Assert.assertEquals(waitForVisible(By.cssSelector(".status-pill")).getText().trim(), "Open");
        Assert.assertTrue(waitForVisible(By.cssSelector(".submitted-query-details")).getText().contains(uniqueDesc));
    }
}
