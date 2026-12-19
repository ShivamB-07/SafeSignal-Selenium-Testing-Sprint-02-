package com.safesignal.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

/**
 * Automated security verification for protected route redirection,
 * unauthenticated session checks, CSRF tokens, and external link hardening.
 */
public class SecurityTest extends BaseTest {

    @DataProvider(name = "protectedAdminRoutes")
    public Object[][] adminRoutes() {
        return new Object[][]{
                {"TC-037a", "/admin", "/admin"},
                {"TC-037b", "/admin/dashboard", "/admin/dashboard"},
                {"TC-037c", "/admin/queries", "/admin/queries"},
                {"TC-037d", "/admin/reports", "/admin/reports"},
                {"TC-037e", "/admin/support", "/admin/support"}
        };
    }

    @Test(priority = 1, dataProvider = "protectedAdminRoutes")
    @TestMeta(
            id = "TC-037",
            module = "Security",
            title = "Verify unauthenticated access to protected admin routes redirects to /admin/login",
            steps = "1. Navigate directly to protected admin URL while unauthenticated. 2. Verify URL redirect and title.",
            expected = "Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'."
    )
    public void verifyProtectedAdminRoutesDenied(String tcId, String label, String protectedPath) {
        navigateTo(protectedPath);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/admin/login"),
                "Protected route " + protectedPath + " failed to redirect to /admin/login, got: " + driver.getCurrentUrl());
        Assert.assertEquals(driver.getTitle(), "Admin Login — SafeSignal");
        Assert.assertEquals(waitForVisible(By.cssSelector("main h1")).getText().trim(), "Administrator login");
    }

    @Test(priority = 2)
    @TestMeta(
            id = "TC-038",
            module = "Security",
            title = "Verify /my-queries access control and unauthenticated session-check endpoints",
            steps = "1. Navigate to /my-queries unauthenticated. 2. Verify redirect to /login?next=/my-queries. 3. Check /session-check and /admin/session-check.",
            expected = "/my-queries redirects to /login?next=/my-queries and session endpoints confirm authenticated=false."
    )
    public void verifyPrivateUserRouteAndSessionEndpoints() {
        navigateTo("/my-queries");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login") && driver.getCurrentUrl().contains("my-queries"),
                "Unauthenticated /my-queries should redirect to login with next param, got: " + driver.getCurrentUrl());

        JavascriptExecutor js = (JavascriptExecutor) driver;
        Object userSession = js.executeAsyncScript(
                "const cb = arguments[arguments.length - 1];" +
                "fetch('/session-check', {credentials:'same-origin'}).then(r=>r.text()).then(cb).catch(e=>cb('ERR:'+e));"
        );
        Object adminSession = js.executeAsyncScript(
                "const cb = arguments[arguments.length - 1];" +
                "fetch('/admin/session-check', {credentials:'same-origin'}).then(r=>r.text()).then(cb).catch(e=>cb('ERR:'+e));"
        );

        String userJson = String.valueOf(userSession);
        String adminJson = String.valueOf(adminSession);
        Assert.assertTrue(userJson.contains("false"), "Expected unauthenticated user session: " + userJson);
        Assert.assertTrue(adminJson.contains("false"), "Expected unauthenticated admin session: " + adminJson);
    }

    @Test(priority = 3)
    @TestMeta(
            id = "TC-039",
            module = "Security",
            title = "Verify CSRF protection tokens on POST forms and rel=noopener on external links",
            steps = "1. Inspect CSRF meta & hidden tokens across /quick-check, /submit, /check-query, /contact-human, /login, /admin/login. 2. Check /resources external links.",
            expected = "All POST forms include non-empty csrf_token fields and target=_blank external links include rel=noopener."
    )
    public void verifyCsrfTokensAndExternalLinkSecurity() {
        String[] postFormRoutes = {"/quick-check", "/submit", "/check-query", "/contact-human", "/login", "/admin/login"};
        for (String route : postFormRoutes) {
            navigateTo(route);
            String metaToken = driver.findElement(By.cssSelector("meta[name='csrf-token']")).getAttribute("content");
            Assert.assertTrue(metaToken != null && !metaToken.isBlank(),
                    "Missing meta csrf-token on " + route);

            WebElement formToken = driver.findElement(By.cssSelector("form input[name='csrf_token'][type='hidden']"));
            String formTokenVal = formToken.getAttribute("value");
            Assert.assertTrue(formTokenVal != null && !formTokenVal.isBlank(),
                    "Missing hidden form csrf_token on " + route);
        }

        navigateTo("/resources");
        List<WebElement> externalLinks = driver.findElements(By.cssSelector("a[target='_blank']"));
        Assert.assertFalse(externalLinks.isEmpty(), "Expected external target=_blank links on /resources");
        for (WebElement link : externalLinks) {
            String rel = link.getAttribute("rel");
            Assert.assertTrue(rel != null && rel.contains("noopener"),
                    "External link missing rel=noopener: " + link.getAttribute("href"));
        }
    }
}
