package com.safesignal.tests;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TestNG listener responsible for live console logging, automatic failure
 * screenshots, final console summary, HTML report generation, and test register CSV export.
 */
public class TestExecutionListener implements ITestListener, ISuiteListener {

    private static final DateTimeFormatter TS_FILE = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter TS_DISPLAY = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final List<TestRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());
    private static volatile long suiteStartMillis;
    private static volatile LocalDateTime suiteStartTime;

    public static final class TestRecord {
        public final String tcId;
        public final String module;
        public final String title;
        public final String preconditions;
        public final String steps;
        public final String testData;
        public final String expected;
        public final String actual;
        public final String status;
        public final long durationMs;
        public final String failureReason;
        public final String stackTrace;
        public final String screenshotPath;

        public TestRecord(String tcId, String module, String title, String preconditions,
                          String steps, String testData, String expected, String actual,
                          String status, long durationMs, String failureReason,
                          String stackTrace, String screenshotPath) {
            this.tcId = tcId;
            this.module = module;
            this.title = title;
            this.preconditions = preconditions;
            this.steps = steps;
            this.testData = testData;
            this.expected = expected;
            this.actual = actual;
            this.status = status;
            this.durationMs = durationMs;
            this.failureReason = failureReason;
            this.stackTrace = stackTrace;
            this.screenshotPath = screenshotPath;
        }
    }

    @Override
    public void onStart(ISuite suite) {
        RECORDS.clear();
        suiteStartMillis = System.currentTimeMillis();
        suiteStartTime = LocalDateTime.now();
        clearPreviousScreenshots();
        System.out.println();
        System.out.println("==========================================================================");
        System.out.println(" SAFESIGNAL SELENIUM AUTOMATION SUITE STARTED");
        System.out.println(" Target URL         : " + TestConfig.getBaseUrl());
        System.out.println(" Demo Delay (sec)   : " + TestConfig.getDemoDelaySeconds());
        System.out.println(" Post-Test Delay (s): " + TestConfig.getPostTestDelaySeconds());
        System.out.println(" Started At         : " + suiteStartTime.format(TS_DISPLAY));
        System.out.println("==========================================================================");
    }

    @Override
    public void onTestStart(ITestResult result) {
        ResolvedMeta meta = resolveMeta(result);
        System.out.println("[STARTED] " + meta.tcId + " - " + meta.title);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ResolvedMeta meta = resolveMeta(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        System.out.printf("[PASS] %s - %s (%.2fs)%n", meta.tcId, meta.title, duration / 1000.0);
        RECORDS.add(new TestRecord(
                meta.tcId, meta.module, meta.title, meta.preconditions, meta.steps,
                meta.testData, meta.expected, meta.expected, "PASS", duration, "", "", ""
        ));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ResolvedMeta meta = resolveMeta(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        Throwable err = result.getThrowable();
        String reason = extractReason(err);
        String stack = extractStackTrace(err);
        String screenshotPath = captureScreenshot(result, meta.tcId);

        StringBuilder msg = new StringBuilder();
        msg.append("[FAIL] ").append(meta.tcId).append(" - ").append(meta.title)
           .append(" | Reason: ").append(reason);
        if (!screenshotPath.isEmpty()) {
            msg.append(" | Screenshot: ").append(screenshotPath);
        }
        System.out.println(msg);

        RECORDS.add(new TestRecord(
                meta.tcId, meta.module, meta.title, meta.preconditions, meta.steps,
                meta.testData, meta.expected, "Failed: " + reason, "FAIL", duration,
                reason, stack, screenshotPath
        ));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ResolvedMeta meta = resolveMeta(result);
        long duration = result.getEndMillis() - result.getStartMillis();
        String reason = result.getThrowable() != null ? extractReason(result.getThrowable()) : "Skipped";
        System.out.println("[SKIP] " + meta.tcId + " - " + meta.title + " | Reason: " + reason);
        RECORDS.add(new TestRecord(
                meta.tcId, meta.module, meta.title, meta.preconditions, meta.steps,
                meta.testData, meta.expected, "Skipped: " + reason, "SKIP", duration,
                reason, "", ""
        ));
    }

    @Override
    public void onFinish(ISuite suite) {
        long totalMs = System.currentTimeMillis() - suiteStartMillis;
        Duration dur = Duration.ofMillis(totalMs);

        int total = RECORDS.size();
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        for (TestRecord r : RECORDS) {
            switch (r.status) {
                case "PASS" -> passed++;
                case "FAIL" -> failed++;
                default -> skipped++;
            }
        }

        System.out.println();
        System.out.println("========== SAFESIGNAL TEST SUMMARY ==========");
        System.out.println("Total Tests: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Skipped: " + skipped);
        System.out.println("Execution Duration: " + formatDuration(dur));
        System.out.println();
        for (TestRecord r : RECORDS) {
            String line = String.format("%s | %s | %s", r.tcId, r.title, r.status);
            if ("FAIL".equals(r.status)) {
                line += " | Reason: " + r.failureReason;
                if (!r.screenshotPath.isEmpty()) {
                    line += " | Screenshot: " + r.screenshotPath;
                }
            }
            System.out.println(line);
        }
        System.out.println("==============================================");

        try {
            writeHtmlReport(total, passed, failed, skipped, dur);
            writeCsvRegister();
        } catch (IOException e) {
            System.err.println("[WARN] Unable to write report files: " + e.getMessage());
        }
    }

    private void clearPreviousScreenshots() {
        try {
            Path dir = Path.of(TestConfig.getScreenshotDir());
            if (Files.exists(dir)) {
                try (var stream = Files.list(dir)) {
                    stream.filter(Files::isRegularFile)
                          .forEach(p -> {
                              try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                          });
                }
            }
        } catch (IOException ignored) {
        }
    }

    private String captureScreenshot(ITestResult result, String tcId) {
        Object instance = result.getInstance();
        if (!(instance instanceof BaseTest baseTest)) {
            return "";
        }
        WebDriver driver = baseTest.getDriver();
        if (driver == null) {
            return "";
        }
        try {
            Path dir = Path.of(TestConfig.getScreenshotDir());
            Files.createDirectories(dir);
            String safeId = tcId.replaceAll("[^a-zA-Z0-9_-]", "_");
            String safeMethod = result.getMethod().getMethodName().replaceAll("[^a-zA-Z0-9_-]", "_");
            String fileName = safeId + "_" + safeMethod + "_" + LocalDateTime.now().format(TS_FILE) + ".png";
            Path dest = dir.resolve(fileName);
            java.io.File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return TestConfig.getScreenshotDir() + "/" + fileName;
        } catch (Exception e) {
            System.err.println("[WARN] Screenshot capture failed for " + tcId + ": " + e.getMessage());
            return "";
        }
    }

    private void writeHtmlReport(int total, int passed, int failed, int skipped, Duration dur) throws IOException {
        Path reportDir = Path.of(TestConfig.getReportDir());
        Files.createDirectories(reportDir);
        Path htmlFile = reportDir.resolve("SafeSignal_Execution_Report.html");

        StringBuilder rows = new StringBuilder();
        for (TestRecord r : RECORDS) {
            String badgeClass = switch (r.status) {
                case "PASS" -> "badge-pass";
                case "FAIL" -> "badge-fail";
                default -> "badge-skip";
            };
            String screenshotCell = r.screenshotPath.isEmpty()
                    ? "<span class=\"muted\">—</span>"
                    : "<a href=\"../" + escapeHtml(r.screenshotPath) + "\" target=\"_blank\">View Screenshot</a>";
            String detailCell = "FAIL".equals(r.status)
                    ? "<div class=\"fail-reason\">" + escapeHtml(r.failureReason) + "</div>"
                    : escapeHtml(r.actual);

            rows.append("<tr>")
                .append("<td><code>").append(escapeHtml(r.tcId)).append("</code></td>")
                .append("<td>").append(escapeHtml(r.module)).append("</td>")
                .append("<td>").append(escapeHtml(r.title)).append("</td>")
                .append("<td>").append(escapeHtml(r.testData)).append("</td>")
                .append("<td><span class=\"badge ").append(badgeClass).append("\">").append(r.status).append("</span></td>")
                .append("<td>").append(String.format("%.2fs", r.durationMs / 1000.0)).append("</td>")
                .append("<td>").append(detailCell).append("</td>")
                .append("<td>").append(screenshotCell).append("</td>")
                .append("</tr>\n");
        }

        String template = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>SafeSignal Selenium Test Execution Report</title>
                  <style>
                    body { font-family: 'Segoe UI', Arial, sans-serif; background: #0b1220; color: #e2e8f0; margin: 0; padding: 28px; }
                    .container { max-width: 1280px; margin: 0 auto; }
                    h1 { margin: 0 0 6px; font-size: 26px; color: #f8fafc; }
                    .sub { color: #94a3b8; margin-bottom: 22px; font-size: 14px; }
                    .cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 14px; margin-bottom: 24px; }
                    .card { background: #131c31; border: 1px solid #24324d; border-radius: 10px; padding: 16px; }
                    .card .label { font-size: 12px; text-transform: uppercase; color: #94a3b8; letter-spacing: .06em; }
                    .card .val { font-size: 28px; font-weight: 700; margin-top: 6px; }
                    .pass { color: #34d399; } .fail { color: #f87171; } .skip { color: #fbbf24; } .info { color: #38bdf8; }
                    table { width: 100%; border-collapse: collapse; background: #131c31; border: 1px solid #24324d; border-radius: 10px; overflow: hidden; font-size: 13px; }
                    th, td { padding: 10px 12px; border-bottom: 1px solid #24324d; text-align: left; vertical-align: top; }
                    th { background: #19243d; color: #cbd5e1; font-weight: 600; }
                    tr:hover { background: #182238; }
                    .badge { display: inline-block; padding: 3px 9px; border-radius: 999px; font-weight: 700; font-size: 11px; }
                    .badge-pass { background: rgba(16,185,129,0.18); color: #34d399; border: 1px solid rgba(52,211,153,0.4); }
                    .badge-fail { background: rgba(239,68,68,0.18); color: #f87171; border: 1px solid rgba(248,113,113,0.4); }
                    .badge-skip { background: rgba(245,158,11,0.18); color: #fbbf24; border: 1px solid rgba(251,191,36,0.4); }
                    .fail-reason { color: #fca5a5; white-space: pre-wrap; max-width: 380px; }
                    .muted { color: #64748b; }
                    a { color: #38bdf8; text-decoration: none; } a:hover { text-decoration: underline; }
                    code { background: #1e293b; padding: 2px 6px; border-radius: 4px; color: #7dd3fc; }
                  </style>
                </head>
                <body>
                  <div class="container">
                    <h1>SafeSignal — Automated QA Execution Report</h1>
                    <div class="sub">
                      Target: <a href="{{BASE_URL}}" target="_blank">{{BASE_URL}}</a> |
                      Executed: {{EXECUTED_AT}} |
                      Duration: {{DURATION}} |
                      Browser: Google Chrome (Headed) |
                      Selenium 4.39.0 + TestNG 7.11.0 + Java 17
                    </div>
                    <div class="cards">
                      <div class="card"><div class="label">Total Executed</div><div class="val info">{{TOTAL}}</div></div>
                      <div class="card"><div class="label">Passed</div><div class="val pass">{{PASSED}}</div></div>
                      <div class="card"><div class="label">Failed</div><div class="val fail">{{FAILED}}</div></div>
                      <div class="card"><div class="label">Skipped</div><div class="val skip">{{SKIPPED}}</div></div>
                      <div class="card"><div class="label">Duration</div><div class="val">{{DURATION}}</div></div>
                    </div>
                    <table>
                      <thead>
                        <tr>
                          <th>Test Case ID</th>
                          <th>Module</th>
                          <th>Test Scenario</th>
                          <th>Test Data</th>
                          <th>Status</th>
                          <th>Duration</th>
                          <th>Actual Result / Failure Reason</th>
                          <th>Evidence</th>
                        </tr>
                      </thead>
                      <tbody>
                        {{ROWS}}
                      </tbody>
                    </table>
                  </div>
                </body>
                </html>
                """;

        String html = template
                .replace("{{BASE_URL}}", escapeHtml(TestConfig.getBaseUrl()))
                .replace("{{EXECUTED_AT}}", LocalDateTime.now().format(TS_DISPLAY))
                .replace("{{DURATION}}", formatDuration(dur))
                .replace("{{TOTAL}}", String.valueOf(total))
                .replace("{{PASSED}}", String.valueOf(passed))
                .replace("{{FAILED}}", String.valueOf(failed))
                .replace("{{SKIPPED}}", String.valueOf(skipped))
                .replace("{{ROWS}}", rows.toString());

        Files.writeString(htmlFile, html, StandardCharsets.UTF_8);
    }

    private void writeCsvRegister() throws IOException {
        Path reportDir = Path.of(TestConfig.getReportDir());
        Files.createDirectories(reportDir);
        Path csvFile = reportDir.resolve("SafeSignal_Test_Case_Register.csv");

        StringBuilder sb = new StringBuilder();
        sb.append("Test Case ID,Module,Test Scenario,Preconditions,Test Steps,Test Data,Expected Result,Actual Result,Execution Status,Screenshot\n");
        for (TestRecord r : RECORDS) {
            sb.append(csv(r.tcId)).append(',')
              .append(csv(r.module)).append(',')
              .append(csv(r.title)).append(',')
              .append(csv(r.preconditions)).append(',')
              .append(csv(r.steps)).append(',')
              .append(csv(r.testData)).append(',')
              .append(csv(r.expected)).append(',')
              .append(csv(r.actual)).append(',')
              .append(csv(r.status)).append(',')
              .append(csv(r.screenshotPath)).append('\n');
        }
        Files.writeString(csvFile, sb.toString(), StandardCharsets.UTF_8);
    }

    private static final class ResolvedMeta {
        final String tcId;
        final String module;
        final String title;
        final String preconditions;
        final String steps;
        final String testData;
        final String expected;

        ResolvedMeta(String tcId, String module, String title, String preconditions,
                     String steps, String testData, String expected) {
            this.tcId = tcId;
            this.module = module;
            this.title = title;
            this.preconditions = preconditions;
            this.steps = steps;
            this.testData = testData;
            this.expected = expected;
        }
    }

    private ResolvedMeta resolveMeta(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        TestMeta meta = method.getAnnotation(TestMeta.class);

        String tcId = meta != null ? meta.id() : method.getName();
        String module = meta != null ? meta.module() : result.getTestClass().getRealClass().getSimpleName();
        String title = meta != null ? meta.title() : method.getName();
        String preconditions = meta != null ? meta.preconditions() : "";
        String steps = meta != null ? meta.steps() : "";
        String testData = meta != null ? meta.testData() : "";
        String expected = meta != null ? meta.expected() : "";

        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            String p0 = String.valueOf(params[0]);
            if (p0.startsWith("TC-")) {
                tcId = p0;
                if (params.length > 1) {
                    title = title + " [" + params[1] + "]";
                    testData = String.valueOf(params[1]);
                }
            } else {
                title = title + " [" + p0 + "]";
                testData = p0;
            }
        }
        return new ResolvedMeta(tcId, module, title, preconditions, steps, testData, expected);
    }

    private static String extractReason(Throwable err) {
        if (err == null) {
            return "Unknown failure";
        }
        String msg = err.getMessage();
        if (msg == null || msg.isBlank()) {
            return err.getClass().getSimpleName();
        }
        int newline = msg.indexOf('\n');
        String firstLine = newline > 0 ? msg.substring(0, newline) : msg;
        return firstLine.length() > 260 ? firstLine.substring(0, 260) + "..." : firstLine;
    }

    private static String extractStackTrace(Throwable err) {
        if (err == null) {
            return "";
        }
        StringWriter sw = new StringWriter();
        err.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static String formatDuration(Duration d) {
        long secs = d.toSeconds();
        long mins = secs / 60;
        long rem = secs % 60;
        return mins > 0 ? String.format("%dm %02ds", mins, rem) : String.format("%ds", rem);
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String csv(String s) {
        if (s == null) return "\"\"";
        return "\"" + s.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\"";
    }
}
