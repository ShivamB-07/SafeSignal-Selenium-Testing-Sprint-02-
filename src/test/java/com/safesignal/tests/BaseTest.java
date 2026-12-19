package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

/**
 * Reusable base test class following the Selenium + TestNG project methodology.
 * Configures visible (headed) ChromeDriver via Selenium Manager, explicit waits,
 * Render cold-start tolerance, configurable demo pauses, and safe UI helpers.
 */
@Listeners(TestExecutionListener.class)
public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String baseUrl;

    public WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        baseUrl = TestConfig.getBaseUrl();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(TestConfig.getPageLoadTimeoutSeconds()));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

        wait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.getExplicitWaitSeconds()));
        navigateTo("/");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            pauseSeconds(TestConfig.getPostTestDelaySeconds());
            driver.quit();
            driver = null;
        }
    }

    /**
     * Navigates to a SafeSignal relative path (e.g. "/quick-check") or full URL,
     * waiting through any Render free-tier cold-start loading interstitial.
     */
    protected void navigateTo(String pathOrUrl) {
        String target = pathOrUrl.startsWith("http") ? pathOrUrl : baseUrl + pathOrUrl;
        driver.get(target);
        waitForAppPageReady();
        demoPause();
    }

    protected void waitForAppPageReady() {
        waitForNonInterstitialReady();
        // Handle transient Render 502/503 proxy hiccups cleanly once without masking real app 404/500 pages
        String title = driver.getTitle();
        String bodyText = driver.findElement(By.tagName("body")).getText();
        if ("502".equals(title.trim()) || (bodyText.contains("Powered by") && bodyText.contains("Bad Gateway"))) {
            pauseSeconds(3.0);
            driver.navigate().refresh();
            waitForNonInterstitialReady();
        }
    }

    private void waitForNonInterstitialReady() {
        WebDriverWait coldWait = new WebDriverWait(driver, Duration.ofSeconds(TestConfig.getColdStartWaitSeconds()));
        coldWait.until(d -> {
            Object state = ((JavascriptExecutor) d).executeScript("return document.readyState");
            String title = d.getTitle();
            return "complete".equals(state)
                    && title != null
                    && !title.isBlank()
                    && !title.toLowerCase().contains("application loading")
                    && !title.toLowerCase().startsWith("render -");
        });
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void scrollToCenter(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'instant', block:'center'});", element
        );
    }

    protected void clickElement(By locator) {
        clickElementNoPause(locator);
        demoPause();
    }

    protected void clickElementNoPause(By locator) {
        WebElement element = waitForVisible(locator);
        scrollToCenter(element);
        waitForClickable(locator).click();
    }

    protected void clickElement(WebElement element) {
        scrollToCenter(element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        demoPause();
    }

    protected void typeText(By locator, String text) {
        WebElement element = waitForVisible(locator);
        scrollToCenter(element);
        element.clear();
        element.sendKeys(text);
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        WebElement element = waitForVisible(locator);
        scrollToCenter(element);
        new Select(element).selectByVisibleText(visibleText);
        demoPause(0.5);
    }

    protected String captureFlashMessage() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement flash = shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".flash .flash-message")
        ));
        return flash.getText().trim();
    }

    protected boolean isHtml5FieldInvalid(By locator) {
        WebElement el = waitForVisible(locator);
        Boolean valid = (Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].checkValidity();", el);
        return Boolean.FALSE.equals(valid);
    }

    protected String getHtml5ValidationMessage(By locator) {
        WebElement el = waitForVisible(locator);
        return String.valueOf(((JavascriptExecutor) driver)
                .executeScript("return arguments[0].validationMessage;", el));
    }

    protected boolean hasElement(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return !found.isEmpty();
    }

    protected String getTestDataPath(String fileName) {
        return Path.of("src", "test", "resources", "testdata", fileName).toAbsolutePath().toString();
    }

    protected void demoPause() {
        pauseSeconds(TestConfig.getDemoDelaySeconds());
    }

    protected void demoPause(double multiplier) {
        pauseSeconds(TestConfig.getDemoDelaySeconds() * multiplier);
    }

    private void pauseSeconds(double seconds) {
        if (seconds <= 0) {
            return;
        }
        try {
            Thread.sleep((long) (seconds * 1000));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
