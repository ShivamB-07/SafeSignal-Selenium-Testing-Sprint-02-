package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal Public Scam Reports archive, search, and privacy guarantees.
 */
public class PublicReportsTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-026",
            module = "Public Reports",
            title = "Verify Public Reports page loading, search bar, and privacy notice",
            steps = "1. Navigate to /reports. 2. Verify page title, heading, search input, and PII-redaction policy text.",
            expected = "Public Reports page loads with search form and privacy notice stating only resolved, consented, redacted reports appear."
    )
    public void verifyPublicReportsPageLoadsAndPrivacyStatement() {
        navigateTo("/reports");
        Assert.assertEquals(driver.getTitle(), "Scam Reports — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector("main h1")).getText().trim(), "Learn From Reported Scams");
        Assert.assertTrue(waitForVisible(By.cssSelector("form.search-form input[name='q']")).isDisplayed());

        String mainText = waitForVisible(By.cssSelector("main.main-content")).getText();
        String footerText = waitForVisible(By.cssSelector("footer")).getText();
        Assert.assertTrue(mainText.contains("explicit consent and administrator approval")
                        && footerText.contains("Personal details should be removed"),
                "Missing expected privacy/redaction guarantee text");
    }

    @DataProvider(name = "reportSearchQueries")
    public Object[][] reportSearchQueries() {
        return new Object[][]{
                {"TC-027a", "Empty Search", ""},
                {"TC-027b", "Non-Matching Query", "zzznonexistentreport999"}
        };
    }

    @Test(priority = 2, dataProvider = "reportSearchQueries")
    @TestMeta(
            id = "TC-027",
            module = "Public Reports",
            title = "Verify Public Reports search handles empty and non-matching terms cleanly",
            steps = "1. Navigate to /reports. 2. Enter search term and click Search. 3. Verify page loads cleanly with empty-state message.",
            expected = "Search URL updates with ?q= parameter and displays 'No matching public reports' without server errors."
    )
    public void verifyEmptyAndNonMatchingSearch(String tcId, String label, String query) {
        navigateTo("/reports");
        WebElement input = waitForVisible(By.cssSelector("form.search-form input[name='q']"));
        scrollToCenter(input);
        input.clear();
        if (!query.isEmpty()) {
            input.sendKeys(query);
        }
        clickElement(By.cssSelector("form.search-form button"));
        waitForAppPageReady();

        Assert.assertFalse(driver.getTitle().startsWith("404") || driver.getTitle().startsWith("500"),
                "Search returned unexpected error title: " + driver.getTitle());
        String emptyText = waitForVisible(By.cssSelector(".empty-state")).getText();
        Assert.assertTrue(emptyText.contains("No matching public reports"),
                "Expected 'No matching public reports' message, got: " + emptyText);
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-028",
            module = "Public Reports",
            title = "Verify homepage public scam case detail links resolve without 404",
            steps = "1. Open homepage. 2. Locate 'Latest Approved Public Scam Cases' row links (.ss-real-report-row). 3. Click first 'Read case' link.",
            expected = "Clicking a listed public report link opens a valid public report detail page (not HTTP 404 Page not found)."
    )
    public void verifyHomepagePublicReportLinksResolve() {
        List<WebElement> reportRows = driver.findElements(By.cssSelector(".ss-real-report-row"));
        Assert.assertFalse(reportRows.isEmpty(), "Expected sample/public report rows on homepage");

        String href = reportRows.get(0).getAttribute("href");
        clickElement(reportRows.get(0));
        waitForAppPageReady();

        String title = driver.getTitle();
        String h1 = waitForVisible(By.cssSelector("main h1")).getText().trim();
        Assert.assertFalse(title.startsWith("404") || "Page not found".equalsIgnoreCase(h1),
                "Broken public report link (" + href + ") returned 404 Page not found. Title: " + title);
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-029",
            module = "Public Reports",
            title = "Verify homepage approved report cards render non-empty summaries",
            steps = "1. Open homepage and scroll to 'Latest Approved Public Scam Cases'. 2. Inspect summary paragraph text inside each .ss-real-report-row.",
            expected = "Each homepage public report card displays a non-empty case summary description."
    )
    public void verifyHomepageReportSummariesPopulated() {
        List<WebElement> summaries = driver.findElements(By.cssSelector(".ss-real-report-row p"));
        Assert.assertFalse(summaries.isEmpty(), "Expected public report card summary paragraphs on homepage");
        scrollToCenter(summaries.get(0));
        for (WebElement summary : summaries) {
            Assert.assertFalse(summary.getText().trim().isEmpty(),
                    "Homepage public report card contains an empty summary paragraph (<p></p>)");
        }
    }

    @Test(priority = 5)
    @TestMeta(
            id = "TC-043",
            module = "Public Reports",
            title = "Verify homepage advertised approved report count matches /reports archive",
            steps = "1. Read Approved Public Scam Reports metric on homepage. 2. Navigate to /reports. 3. Verify report cards are listed when count > 0.",
            expected = "When homepage advertises > 0 resolved & anonymized public cases, /reports lists matching public report entries."
    )
    public void verifyHomepageReportCountMatchesArchive() {
        String metricText = waitForVisible(By.cssSelector(".ss-mock-card .ss-metric-big span")).getText().trim();
        int advertisedCount = Integer.parseInt(metricText);

        navigateTo("/reports");
        if (advertisedCount > 0) {
            Assert.assertFalse(hasElement(By.cssSelector(".empty-state")),
                    "Homepage advertises " + advertisedCount
                            + " resolved & anonymized public cases, but /reports shows 'No matching public reports'");
        }
    }
}
