package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated tests for SafeSignal Homepage, Emergency Helpline, and Primary Navigation.
 */
public class HomePageTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-001",
            module = "Homepage & Navigation",
            title = "Verify homepage loading, title, and hero content",
            steps = "1. Open SafeSignal root URL. 2. Verify page title and primary H1 heading.",
            expected = "Homepage loads with SafeSignal title, hero H1 heading, and local triage badge."
    )
    public void verifyHomepageLoadingAndTitle() {
        String title = driver.getTitle();
        Assert.assertTrue(title.contains("SafeSignal"), "Unexpected title: " + title);
        Assert.assertTrue(driver.getCurrentUrl().startsWith(baseUrl), "Unexpected URL: " + driver.getCurrentUrl());

        WebElement heroH1 = waitForVisible(By.cssSelector(".ss-hero-copy h1"));
        Assert.assertTrue(heroH1.getText().contains("message is a scam"),
                "Hero H1 text mismatch: " + heroH1.getText());

        WebElement heroBadge = waitForVisible(By.cssSelector(".ss-hero-badge"));
        Assert.assertTrue(heroBadge.getText().contains("Local scam triage"),
                "Hero badge text missing: " + heroBadge.getText());
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-002",
            module = "Homepage & Navigation",
            title = "Verify emergency cybercrime helpline 1930 banner and dismiss control",
            steps = "1. Locate emergency banner on homepage. 2. Verify 1930 helpline text and tel:1930 link. 3. Click dismiss button.",
            expected = "Emergency 1930 24x7 notice and Call 1930 link are visible and dismiss button hides banner."
    )
    public void verifyEmergencyHelplineBanner() {
        WebElement banner = waitForVisible(By.id("emergencyBanner"));
        Assert.assertTrue(banner.isDisplayed(), "Emergency banner should be visible");
        String bannerText = banner.getText();
        Assert.assertTrue(bannerText.contains("1930") && bannerText.contains("24×7"),
                "Emergency banner missing 1930 or 24x7 info: " + bannerText);

        WebElement callLink = banner.findElement(By.cssSelector("a[href='tel:1930']"));
        Assert.assertEquals(callLink.getText().trim(), "Call 1930");

        clickElement(By.id("dismissEmergency"));
        Assert.assertFalse(banner.isDisplayed(), "Emergency banner should hide after clicking dismiss");
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-003",
            module = "Homepage & Navigation",
            title = "Verify external official cybercrime portal links",
            steps = "1. Locate official cybercrime.gov.in links in emergency banner and footer. 2. Check href, target, and rel attributes.",
            expected = "Links point to https://cybercrime.gov.in/ with target=_blank and rel=noopener."
    )
    public void verifyExternalOfficialCybercrimeLink() {
        List<WebElement> links = driver.findElements(By.cssSelector("a[href='https://cybercrime.gov.in/']"));
        Assert.assertTrue(links.size() >= 2, "Expected cybercrime.gov.in links in emergency banner and footer");

        for (WebElement link : links) {
            Assert.assertEquals(link.getAttribute("target"), "_blank", "External portal link should open in new tab");
            String rel = link.getAttribute("rel");
            Assert.assertTrue(rel != null && rel.contains("noopener"), "Missing noopener on external link: " + rel);
        }
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-004",
            module = "Homepage & Navigation",
            title = "Verify primary header navigation and menu drawer links",
            steps = "1. Verify primary header nav links. 2. Open Menu toggle and verify secondary links. 3. Click Quick Check.",
            expected = "All expected nav and menu routes exist and Quick Check navigation succeeds."
    )
    public void verifyNavigationLinksAndMenu() {
        String[] headerPaths = {"/about", "/quick-check", "/assistant", "/reports", "/resources", "/submit"};
        for (String path : headerPaths) {
            Assert.assertTrue(hasElement(By.cssSelector("header a[href='" + path + "']")),
                    "Missing header navigation link for: " + path);
        }

        clickElement(By.id("menuToggle"));
        WebElement menu = waitForVisible(By.id("siteMenu"));
        Assert.assertTrue(menu.isDisplayed(), "Dropdown site menu should be visible after toggle");

        String[] menuPaths = {"/quiz", "/faq", "/check-query", "/contact-human", "/login", "/register"};
        for (String path : menuPaths) {
            Assert.assertTrue(!menu.findElements(By.cssSelector("a[href='" + path + "']")).isEmpty(),
                    "Missing menu link for: " + path);
        }

        clickElement(By.cssSelector(".header-nav a[href='/quick-check']"));
        waitForAppPageReady();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/quick-check"),
                "Did not navigate to /quick-check: " + driver.getCurrentUrl());
    }

    @Test(priority = 5)
    @TestMeta(
            id = "TC-005",
            module = "Homepage & Navigation",
            title = "Verify homepage hero capture form empty redirect and message submission",
            steps = "1. Click Check Message with empty hero input. 2. Verify redirect to /submit. 3. Return home, enter scam text, submit.",
            testData = "URGENT: Bank account will be frozen. Verify PAN now at https://bit.ly/kyc",
            expected = "Empty hero input routes to /submit; non-empty text submits to /quick-check and renders triage result."
    )
    public void verifyHeroCaptureFormBehavior() {
        clickElement(By.cssSelector("#heroCaptureForm .ss-capture-btn"));
        waitForAppPageReady();
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/submit"),
                "Empty hero capture submission should redirect to /submit, got: " + driver.getCurrentUrl());

        navigateTo("/");
        typeText(By.id("heroMessageInput"), "URGENT: Bank account will be frozen. Verify PAN now at https://bit.ly/kyc");
        demoPause(0.5);
        clickElement(By.cssSelector("#heroCaptureForm .ss-capture-btn"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().contains("/quick-check"),
                "Hero submission should navigate to /quick-check, got: " + driver.getCurrentUrl());
        WebElement resultPanel = waitForVisible(By.cssSelector("section.result-panel"));
        Assert.assertTrue(resultPanel.isDisplayed(), "Quick Check result panel should be displayed");
    }
}
