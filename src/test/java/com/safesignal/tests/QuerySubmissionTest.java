package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Automated tests for SafeSignal cyber-safety query submission and validation.
 */
public class QuerySubmissionTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-016",
            module = "Query Submission",
            title = "Verify query submission form fields, optional/required markers, and categories",
            steps = "1. Navigate to /submit. 2. Verify optional name/email/file/consent fields, required description, and 9 scam categories.",
            expected = "Form displays all expected inputs with required minlength=15 on description and 9 category options."
    )
    public void verifyQueryFormFieldsAndCategories() {
        navigateTo("/submit");
        Assert.assertEquals(driver.getTitle(), "Submit a Query — SafeSignal");

        WebElement name = waitForVisible(By.id("name"));
        WebElement email = waitForVisible(By.id("email"));
        WebElement description = waitForVisible(By.id("description"));
        WebElement proofFiles = driver.findElement(By.id("proof_files"));
        WebElement consent = driver.findElement(By.cssSelector("input[name='consent'][type='checkbox']"));

        Assert.assertNull(name.getAttribute("required"), "Name should be optional");
        Assert.assertNull(email.getAttribute("required"), "Email should be optional");
        Assert.assertNotNull(description.getAttribute("required"), "Description should be required");
        Assert.assertEquals(description.getAttribute("minlength"), "15");
        Assert.assertFalse(consent.isSelected(), "Public report consent should be opt-in (unchecked by default)");
        Assert.assertEquals(proofFiles.getAttribute("type"), "file");

        List<WebElement> options = new Select(waitForVisible(By.id("category"))).getOptions();
        Assert.assertEquals(options.size(), 9, "Expected 9 scam category dropdown options");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-017",
            module = "Query Submission",
            title = "Verify empty and whitespace-only description validation",
            steps = "1. Submit empty form to check HTML5 required validation. 2. Enter 15 spaces and submit.",
            testData = "Empty description & 15 whitespace characters",
            expected = "Empty field triggers HTML5 validation; 15 spaces triggers server error 'Choose a category and provide at least 15 characters of detail.'."
    )
    public void verifyEmptyAndWhitespaceValidation() {
        navigateTo("/submit");
        By submitBtn = By.cssSelector("button.query-submit");
        clickElement(submitBtn);
        Assert.assertTrue(isHtml5FieldInvalid(By.id("description")),
                "Empty description should fail HTML5 validation");

        typeText(By.id("description"), "               ");
        clickElementNoPause(submitBtn);
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/submit"),
                "Whitespace description should remain on /submit");
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertTrue(flash.contains("at least 15 characters"),
                "Expected minimum detail error message, got: " + flash);
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-018",
            module = "Query Submission",
            title = "Verify unsupported proof file type upload is rejected",
            steps = "1. Navigate to /submit. 2. Attach invalid_proof.txt. 3. Enter valid description and submit.",
            testData = "invalid_proof.txt + [QA TEST] description",
            expected = "Server rejects unsupported .txt proof file with flash error listing supported image/audio/video formats."
    )
    public void verifyInvalidProofFileRejection() {
        navigateTo("/submit");
        WebElement fileInput = driver.findElement(By.id("proof_files"));
        scrollToCenter(fileInput);
        fileInput.sendKeys(getTestDataPath("invalid_proof.txt"));
        demoPause(0.5);

        typeText(By.id("description"), "[QA TEST - SAFE IGNORE] Verifying invalid .txt proof file rejection on SafeSignal.");
        clickElementNoPause(By.cssSelector("button.query-submit"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/submit"),
                "Invalid proof file upload should stay on /submit");
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertTrue(flash.contains("Supported proof files:"),
                "Expected supported proof file error flash, got: " + flash);
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-019",
            module = "Query Submission",
            title = "Verify valid anonymous query submission with valid PNG proof file",
            steps = "1. Navigate to /submit. 2. Select Phishing, attach sample_proof.png, enter QA test description (leave consent unchecked). 3. Submit.",
            testData = "Category=Phishing, File=sample_proof.png, Consent=false",
            expected = "Displays 'Your query was submitted successfully.' and generates SS-XXXXXXXX Reference ID and 10-char Access Code."
    )
    public void verifyValidAnonymousSubmissionWithPngProof() {
        navigateTo("/submit");
        selectByVisibleText(By.id("category"), "Phishing");

        WebElement fileInput = driver.findElement(By.id("proof_files"));
        scrollToCenter(fileInput);
        fileInput.sendKeys(getTestDataPath("sample_proof.png"));
        demoPause(0.5);

        String selectedList = waitForVisible(By.cssSelector(".proof-selected-list")).getText();
        Assert.assertTrue(selectedList.contains("sample_proof.png"),
                "File selection counter did not display sample_proof.png: " + selectedList);

        typeText(By.id("description"),
                "[QA AUTOMATION TEST - SAFE IGNORE] Verifying valid anonymous query submission with PNG proof upload.");
        demoPause(0.5);
        clickElementNoPause(By.cssSelector("button.query-submit"));
        waitForAppPageReady();

        String flash = captureFlashMessage();
        demoPause();
        Assert.assertEquals(flash, "Your query was submitted successfully.");
        Assert.assertEquals(driver.getTitle(), "Query Submitted — SafeSignal");

        WebElement ticketPanel = waitForVisible(By.cssSelector(".anonymous-ticket-panel"));
        List<WebElement> creds = ticketPanel.findElements(By.cssSelector(".ticket-credentials strong"));
        Assert.assertEquals(creds.size(), 2, "Expected Reference ID and Private Access Code elements");

        String referenceId = creds.get(0).getText().trim();
        String accessCode = creds.get(1).getText().trim();
        Assert.assertTrue(Pattern.matches("SS-[A-Z0-9]{8}", referenceId),
                "Invalid Reference ID format: " + referenceId);
        Assert.assertEquals(accessCode.length(), 10,
                "Expected 10-character private access code, got: " + accessCode);
    }
}
