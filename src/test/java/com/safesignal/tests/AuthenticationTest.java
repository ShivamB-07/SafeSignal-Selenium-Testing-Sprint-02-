package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Automated tests for SafeSignal User Login, Registration validation, and Admin Login forms.
 */
public class AuthenticationTest extends BaseTest {

    @Test(priority = 1)
    @TestMeta(
            id = "TC-033",
            module = "Authentication",
            title = "Verify Login page loading, password visibility toggle, and register link",
            steps = "1. Navigate to /login. 2. Verify email/password fields. 3. Click Show/Hide password toggle. 4. Verify Create an account link.",
            expected = "Login page renders properly and Show/Hide button toggles password input type between password and text."
    )
    public void verifyLoginPageAndPasswordToggle() {
        navigateTo("/login");
        Assert.assertEquals(driver.getTitle(), "Log in — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector("main h1")).getText().trim(), "Welcome back");

        WebElement passwordInput = waitForVisible(By.id("password"));
        WebElement toggleBtn = waitForVisible(By.cssSelector(".password-toggle"));
        Assert.assertEquals(passwordInput.getAttribute("type"), "password");
        Assert.assertEquals(toggleBtn.getText().trim(), "Show");

        clickElement(toggleBtn);
        Assert.assertEquals(passwordInput.getAttribute("type"), "text");
        Assert.assertEquals(toggleBtn.getText().trim(), "Hide");

        clickElement(toggleBtn);
        Assert.assertEquals(passwordInput.getAttribute("type"), "password");
        Assert.assertTrue(hasElement(By.cssSelector("a[href='/register']")));
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-034",
            module = "Authentication",
            title = "Verify empty login credentials and short registration password validation",
            steps = "1. Submit empty login form and assert HTML5 validation. 2. Navigate to /register, enter 5-char password, assert minlength=8 invalid.",
            testData = "Empty login fields; Register password='12345'",
            expected = "Empty login fields fail HTML5 required check; /register rejects password shorter than 8 characters."
    )
    public void verifyEmptyLoginAndRegisterPasswordPolicy() {
        navigateTo("/login");
        clickElement(By.cssSelector("form.auth-panel button[type='submit']"));
        Assert.assertTrue(isHtml5FieldInvalid(By.id("email")),
                "Empty login email should fail HTML5 required validation");
        Assert.assertTrue(isHtml5FieldInvalid(By.id("password")),
                "Empty login password should fail HTML5 required validation");
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        navigateTo("/register");
        Assert.assertEquals(driver.getTitle(), "Create account — SafeSignal");
        typeText(By.id("name"), "QA Test User");
        typeText(By.id("email"), "qa.policy.check@example.com");
        typeText(By.id("password"), "12345");
        Assert.assertEquals(waitForVisible(By.id("password")).getAttribute("minlength"), "8");
        Assert.assertTrue(isHtml5FieldInvalid(By.id("password")),
                "5-character registration password should violate minlength=8");
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginCredentials() {
        return new Object[][]{
                {"TC-035a", "Nonexistent User", "qa.nonexistent.user@example.com", "WrongPass123!"},
                {"TC-035b", "Invalid Account Creds", "qa.unknown.tester@example.com", "InvalidSecret99"}
        };
    }

    @Test(priority = 3, dataProvider = "invalidLoginData")
    @TestMeta(
            id = "TC-035",
            module = "Authentication",
            title = "Verify invalid user login credentials are rejected cleanly",
            steps = "1. Navigate to /login. 2. Enter unrecognized email and password. 3. Submit and inspect flash message.",
            expected = "Remains on /login and displays flash error 'Email or password was not recognised.'."
    )
    public void verifyInvalidUserLoginRejected(String tcId, String label, String email, String password) {
        navigateTo("/login");
        typeText(By.id("email"), email);
        typeText(By.id("password"), password);
        demoPause(0.4);
        clickElementNoPause(By.cssSelector("form.auth-panel button[type='submit']"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"),
                "Invalid login should stay on /login");
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertEquals(flash, "Email or password was not recognised.");
    }

    @Test(priority = 4)
    @TestMeta(
            id = "TC-036",
            module = "Authentication",
            title = "Verify Admin Login page separation and invalid admin credentials rejection",
            steps = "1. Navigate to /admin/login. 2. Verify restricted admin heading. 3. Submit invalid admin credentials and verify flash error.",
            testData = "qa.invalid.admin@example.com / WrongAdminPass123!",
            expected = "Admin login displays restricted notice and rejects invalid credentials with 'Admin credentials were not recognised.'."
    )
    public void verifyAdminLoginInvalidCredentials() {
        navigateTo("/admin/login");
        Assert.assertEquals(driver.getTitle(), "Admin Login — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector("main h1")).getText().trim(), "Administrator login");
        Assert.assertTrue(waitForVisible(By.cssSelector("form.auth-panel")).getText()
                .contains("Admin access is separate from public accounts"));

        typeText(By.id("email"), "qa.invalid.admin@example.com");
        typeText(By.id("password"), "WrongAdminPass123!");
        demoPause(0.4);
        clickElementNoPause(By.cssSelector("form.auth-panel button.primary-button"));
        waitForAppPageReady();

        Assert.assertTrue(driver.getCurrentUrl().endsWith("/admin/login"));
        String flash = captureFlashMessage();
        demoPause();
        Assert.assertEquals(flash, "Admin credentials were not recognised.");
    }
}
