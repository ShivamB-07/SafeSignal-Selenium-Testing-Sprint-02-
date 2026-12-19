package com.safesignal.tests;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Loads execution configuration from config.properties with overrides from
 * Java system properties (-DDEMO_DELAY_SECONDS=...) or environment variables.
 */
public final class TestConfig {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = TestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (is != null) {
                PROPS.load(is);
            } else {
                Path fallback = Path.of("src", "test", "resources", "config.properties");
                if (Files.exists(fallback)) {
                    try (InputStream fis = Files.newInputStream(fallback)) {
                        PROPS.load(fis);
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private TestConfig() {
    }

    private static String resolve(String sysPropKey, String envKey, String propKey, String defaultValue) {
        String value = System.getProperty(sysPropKey);
        if (isUsable(value)) {
            return value.trim();
        }
        if (envKey != null) {
            value = System.getenv(envKey);
            if (isUsable(value)) {
                return value.trim();
            }
        }
        value = PROPS.getProperty(propKey);
        if (isUsable(value)) {
            return value.trim();
        }
        return defaultValue;
    }

    private static boolean isUsable(String value) {
        return value != null && !value.isBlank() && !value.trim().startsWith("${");
    }

    private static double parseDouble(String raw, double fallback) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static String getBaseUrl() {
        String url = resolve("BASE_URL", "SAFESIGNAL_BASE_URL", "base.url", "https://safesignal-io18.onrender.com");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static double getDemoDelaySeconds() {
        String raw = resolve("DEMO_DELAY_SECONDS", "DEMO_DELAY_SECONDS", "demo.delay.seconds", "1.2");
        return Math.max(0.0, parseDouble(raw, 1.2));
    }

    public static double getPostTestDelaySeconds() {
        String raw = resolve("POST_TEST_DELAY_SECONDS", "POST_TEST_DELAY_SECONDS", "post.test.delay.seconds", "1.5");
        double base = Math.max(0.0, parseDouble(raw, 1.5));
        if (isKeepBrowserOpen()) {
            return Math.max(base, 5.0);
        }
        return base;
    }

    public static boolean isKeepBrowserOpen() {
        String raw = resolve("KEEP_BROWSER_OPEN", "KEEP_BROWSER_OPEN", "keep.browser.open", "false");
        return Boolean.parseBoolean(raw);
    }

    public static int getExplicitWaitSeconds() {
        return parseInt(resolve("EXPLICIT_WAIT_SECONDS", null, "explicit.wait.seconds", "20"), 20);
    }

    public static int getColdStartWaitSeconds() {
        return parseInt(resolve("COLD_START_WAIT_SECONDS", null, "cold.start.wait.seconds", "120"), 120);
    }

    public static int getPageLoadTimeoutSeconds() {
        return parseInt(resolve("PAGE_LOAD_TIMEOUT_SECONDS", null, "page.load.timeout.seconds", "120"), 120);
    }

    public static String getScreenshotDir() {
        return resolve("SCREENSHOT_DIR", null, "screenshot.dir", "screenshots");
    }

    public static String getReportDir() {
        return resolve("REPORT_DIR", null, "report.dir", "reports");
    }
}
