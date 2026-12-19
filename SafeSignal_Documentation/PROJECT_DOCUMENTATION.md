# PROJECT DOCUMENTATION

## SafeSignal Web Application Automation Testing Using Java, Selenium, Maven and TestNG

---

## 1. Project Documentation Cover / Details

| Field | Details |
| --- | --- |
| **Student Name** | Shivam Bhatt |
| **AF Code** | AF05376931 |
| **Project Type** | Automated Web UI Testing |
| **Project Name** | SafeSignal |
| **Project Description** | Community Helpdesk for Cyber Safety Queries |
| **Target Application** | [https://safesignal-io18.onrender.com](https://safesignal-io18.onrender.com) |
| **Application Technology** | Python, Flask, SQLite, HTML, CSS, Jinja2 |
| **Testing Technology** | Java 17, Selenium WebDriver 4.39.0, TestNG 7.11.0, Apache Maven |
| **Development Environment** | Eclipse IDE |
| **Browser** | Google Chrome |
| **Project Level** | Beginner |
| **Document Version** | 1.0 |

---

## 2. Project Overview

### 2.1 Project Title
**SafeSignal Web Application Automation Testing Using Java, Selenium, Maven and TestNG.**

### 2.2 Introduction
**SafeSignal** (`https://safesignal-io18.onrender.com`) is a community-run cyber-safety helpdesk prototype built with **Python, Flask, SQLite, HTML, CSS, and Jinja2**, hosted on Render's free tier. It enables citizens to evaluate suspicious SMS, WhatsApp, email, and payment messages using local scam pattern matching (**Quick Check**), consult an interactive **AI Safety Assistant** grounded in 16 local cyber-safety guides, submit anonymous or signed-in cyber-safety queries with proof attachments, track anonymous cases using reference credentials, request human support, browse anonymized public scam reports, and practice scam recognition via a 6-scenario quiz.

This automation project adapts the modular **Java + Selenium WebDriver + TestNG + Apache Maven** methodology from `SeleniumMiniProject2025.pdf` to verify SafeSignal's live web UI, form validations, RAG assistant behavior, access controls, and end-to-end journeys in **visible Google Chrome** inside **Eclipse IDE**.

### 2.3 Problem Statement
SafeSignal spans more than ten routes with interdependent client-side JavaScript (`main.js`, `submit.js`, `quiz.js`), HTML5 constraints, CSRF tokens, file-signature verification, and server-side Flask redirects. Manually testing every form, validation rule, scam pattern, tracking flow, and protected route after each deployment is slow, repetitive, and prone to human oversight—especially when free-tier hosting introduces cold-start delays. An automated TestNG + Selenium suite provides repeatable verification, observable execution, automatic failure screenshots, and structured QA reporting.

### 2.4 Objectives
- Automate verification of SafeSignal's core public modules, validation rules, access restrictions, and multi-step end-to-end workflows.
- Run tests in **visible (headed) Google Chrome** with configurable observation pauses (`DEMO_DELAY_SECONDS`, `POST_TEST_DELAY_SECONDS`) so actions can be watched live.
- Follow a beginner-friendly, Eclipse-importable Maven project structure (`pom.xml`, `testng.xml`, `BaseTest.java`, and module-specific `*Test.java` classes).
- Use explicit waits (`WebDriverWait`), `@DataProvider` parameterization, TestNG assertions (`Assert`), and a custom `TestExecutionListener` for live console output, failure screenshots, HTML reports, and CSV test registers.
- Distinguish genuine application defects from Render free-tier cold-start delays and document verified results honestly without inflating scope.

### 2.5 Project Scope

**In Scope:**
- Homepage rendering, National Cyber Crime Helpline `1930` banner/dismissal, navigation menus, official `cybercrime.gov.in` links, and hero quick-check capture (`/`, `/about`, `/resources`, `/faq`).
- Quick Check local rule engine, sample prompt chips, empty/whitespace validation, 5 scam vectors via `@DataProvider`, and benign text evaluation (`/quick-check`).
- AI Safety Assistant loading, OTP & parcel-link scenarios, multi-turn follow-up responses, displayed RAG guide citations (`.chat-sources`), gibberish fallback, and `New chat` reset (`/assistant`).
- Query submission form structure, whitespace rejection, invalid `.txt` proof rejection, and valid PNG proof upload generating `SS-XXXXXXXX` + 10-character access code (`/submit`).
- Anonymous query tracking validation and live status lookup (`/check-query`, `/query-status/<ref>`).
- Human support availability/queue display and form validation (`/contact-human`).
- Public scam reports search, empty/non-matching queries, privacy statements, and homepage showcase consistency (`/reports`, `/reports/1`).
- Interactive 6-scenario Cyber-Safety Quiz scoring and restart (`/quiz`).
- User/Admin login UI, password visibility toggles, registration `minlength="8"` policy, unauthenticated route redirects (`/admin/*`, `/my-queries`), `/session-check`, CSRF tokens, and `rel="noopener"` (`/login`, `/register`, `/admin/login`).
- Three multi-module End-to-End journeys.

**Out of Scope / Restricted:**
- Modifying the deployed Flask application, deleting/editing existing user records, or performing destructive database/load tests.
- Authenticated post-login admin dashboard operations (`/admin/dashboard` query resolution, public report approval/redaction, live desk presence toggling) and authenticated `/my-queries` workflows (blocked due to lack of test credentials and production data safety rules).
- Valid POST submission on `/contact-human` (omitted to avoid flooding the live human support queue).

---

## 3. Functional Requirements

| Module | Automated Functional Coverage |
| --- | --- |
| **Homepage & Navigation** | Verify homepage load, `1930` 24×7 helpline banner and dismissal, header/menu links, `cybercrime.gov.in` external links, and hero capture form routing. |
| **Quick Check** | Verify sample chips (`Bank KYC Lure`, `Fake Delivery Fee`, `UPI QR Trap`), empty/whitespace validation, 5 scam vectors, and benign message `risk-low` verdict. |
| **AI Assistant & RAG** | Verify initial greeting, OTP & courier-link responses, multi-turn follow-ups, displayed `.chat-sources` relevance, empty/gibberish handling, and `#chatReset`. |
| **Query Submission** | Verify optional vs. required inputs, 9 scam categories, whitespace rejection, `.txt` proof rejection, and valid PNG upload generating `SS-XXXXXXXX` + 10-char code. |
| **Query Tracking** | Verify `SS-[A-Z0-9]{8}` format check, invalid credential flash rejection, and live status retrieval (`Open` status, category, description). |
| **Human Support** | Verify live availability/queue indicator (`QUEUE ACTIVE`), `1930` escalation notice, form controls, 9 topics, and whitespace validation. |
| **Public Reports** | Verify `/reports` loading, search form (`?q=`), privacy policy text, empty/non-matching searches, and homepage sample report links/summaries. |
| **Cyber-Safety Quiz** | Verify Scenario 1–6 progression, correct (`Correct.`) vs. incorrect (`Not quite.`) feedback, button lock/unlock, `6 / 6` scoring, and `Try again` reset. |
| **Authentication** | Verify `/login` and `/admin/login` forms, `Show`/`Hide` password toggle, registration `minlength="8"`, and invalid credential flash messages. |
| **Security** | Verify unauthenticated redirects from `/admin/*` and `/my-queries`, unauthenticated session JSON checks, CSRF tokens on POST forms, and `rel="noopener"`. |
| **End-to-End Workflows** | Verify Hero→Quick Check→AI Assistant, Submit Query→Track Status, and Menu→Quiz Completion journeys. |

---

## 4. Non-Functional Requirements

- **Observability:** Visible (headed) Chrome execution by default with configurable `DEMO_DELAY_SECONDS` (`1.2s`) and `POST_TEST_DELAY_SECONDS` (`1.5s`) pauses plus live `[STARTED]` / `[PASS]` / `[FAIL]` console output.
- **Maintainability:** Shared setup, teardown, explicit waits, and browser helpers centralized in `BaseTest`, configuration in `TestConfig`/`config.properties`, metadata in `@TestMeta`, and reporting in `TestExecutionListener`.
- **Reliability & Cold-Start Tolerance:** `BaseTest.waitForAppPageReady()` waits up to `120s` through Render's `"Render - Application loading"` screen and performs a single safe retry on transient Render `502 Bad Gateway` proxy responses.
- **Repeatability:** Self-contained Maven configuration (`pom.xml` + `testng.xml`) using Selenium Manager (`4.39.0`) for automatic ChromeDriver management.
- **Safety & Privacy:** All submitted QA test queries use `[QA ... TEST - SAFE IGNORE]` labels with the public consent checkbox left unchecked so test data never pollutes public reports.

---

## 5. Technology Stack

### 5.1 Application Under Test (SafeSignal)

| Component | Technology | Role |
| --- | --- | --- |
| **Backend Language & Framework** | Python, Flask | Web routing, CSRF/session handling, Quick Check rules, `/api/chat` RAG endpoint |
| **Database** | SQLite | Persistence for queries, anonymous credentials, support requests, and users |
| **Frontend & Templating** | HTML, CSS, Jinja2, Vanilla JS (`main.js`, `submit.js`, `quiz.js`) | Server-rendered views, chat UI, quiz logic, client-side validation |
| **Hosting Platform** | Render (Free Tier) | Live deployment at `https://safesignal-io18.onrender.com` |

### 5.2 Automation Testing Stack

| Technology | Version | Purpose |
| --- | --- | --- |
| **Java / JDK** | Java 17 (target bytecode; executed on Oracle JDK `21.0.12.1`) | Test automation language |
| **Selenium WebDriver** | `4.39.0` | Browser automation, explicit waits, JS DOM checks, screenshots |
| **Selenium Manager** | `0.4.39` (bundled with Selenium 4.39.0) | Automatic ChromeDriver `159.0.8154.112` resolution |
| **TestNG** | `7.11.0` | `@BeforeMethod`, `@AfterMethod`, `@Test`, `@DataProvider`, `@Listeners` |
| **Apache Maven** | `3.9.16` (Eclipse `m2e` runtime `MavenCli`) | Dependency management, compilation, and test execution |
| **Maven Compiler Plugin** | `3.15.0` | Compiles Java 17 test sources |
| **Maven Surefire Plugin** | `3.5.4` | Executes `testng.xml` and generates Surefire/TestNG reports |
| **Google Chrome** | `159.0.8154.110` | Visible (headed) browser under test |
| **IDE** | Eclipse IDE | Maven import (`m2e`) and TestNG Suite runner |

---

## 6. System Architecture

The implemented project follows the direct modular TestNG pattern from `SeleniumMiniProject2025.pdf` (central `BaseTest` + module-specific test classes in `com.safesignal.tests`), augmented with `TestConfig`, `@TestMeta`, and `TestExecutionListener`.

```mermaid
flowchart TD
    A["testng.xml (SafeSignal Automation Suite)"] --> B["11 Test Classes in com.safesignal.tests (HomePageTest ... EndToEndTest)"]
    B -->|extends| C["BaseTest (@BeforeMethod, @AfterMethod, Waits, Scroll, Pauses)"]
    C -->|reads| D["TestConfig & config.properties (URL, Delays, Timeouts)"]
    B -->|annotated with| E["@TestMeta (TC-ID, Module, Steps, Expected)"]
    C -->|"@Listeners"| F["TestExecutionListener (Console Logs, Summary, Screenshots, HTML/CSV)"]
    C -->|drives| G["ChromeDriver via Selenium Manager 4.39.0 (Visible Chrome)"]
    G -->|HTTPS| H["SafeSignal Flask App (https://safesignal-io18.onrender.com)"]
    F -->|writes| I["screenshots/*.png & reports/SafeSignal_Execution_Report.html"]
```

### Actual Implemented Architecture vs. Proposed POM Extension
- **Implemented Today:** All 15 Java source files live in `src/test/java/com/safesignal/tests/`, where each module test class inherits shared WebDriver setup, explicit waits, centered scrolling, and demo pauses directly from `BaseTest`.
- **Proposed Page Object Model (POM) Refactoring (Not Yet Created):** A future version 2.0 could introduce a `BasePage` parent class and dedicated page classes (`HomePage`, `QuickCheckPage`, `AssistantPage`, `QuerySubmissionPage`, `QueryTrackingPage`, `HumanSupportPage`, `PublicReportsPage`, `QuizPage`, `AuthenticationPage`) under `com.safesignal.pages` to further decouple locators from assertions.

---

## 7. Program Execution Flow

1. Maven reads `pom.xml`, resolves `selenium-java:4.39.0` and `testng:7.11.0`, compiles test sources to `target/test-classes`, and invokes Surefire with `testng.xml`.
2. `TestExecutionListener.onStart(ISuite)` clears stale screenshots from `screenshots/`, records the suite start timestamp, and prints the suite header.
3. Before each `@Test` invocation, `BaseTest.setUp()` initializes a maximized visible `ChromeDriver`, configures `pageLoadTimeout` (`120s`) and `WebDriverWait` (`20s`), and opens `https://safesignal-io18.onrender.com/`.
4. `BaseTest.waitForAppPageReady()` waits past any Render `"Application loading"` interstitial (up to `120s`) and retries once if Render returns a transient `502 Bad Gateway` proxy page.
5. `TestExecutionListener.onTestStart()` logs `[STARTED] TC-xxx - <Title>`.
6. The test method executes user actions with `scrollToCenter()`, explicit waits, configurable `demoPause()` delays, and TestNG `Assert` checks.
7. `TestExecutionListener` logs `[PASS]` or `[FAIL]`; on failure (before `@AfterMethod` closes Chrome), it captures a PNG screenshot of the browser's live state into `screenshots/`.
8. `BaseTest.tearDown()` (`@AfterMethod(alwaysRun = true)`) pauses for `POST_TEST_DELAY_SECONDS` (`1.5s`) so the final screen remains observable, then quits Chrome.
9. After all 54 executions finish, `TestExecutionListener.onFinish(ISuite)` prints `========== SAFESIGNAL TEST SUMMARY ==========` and writes `reports/SafeSignal_Execution_Report.html` and `reports/SafeSignal_Test_Case_Register.csv`.

---

## 8. Class Design

### 8.1 `TestConfig.java`
Loads `src/test/resources/config.properties` with runtime overrides from JVM system properties (`-DDEMO_DELAY_SECONDS`, `-DPOST_TEST_DELAY_SECONDS`, `-DKEEP_BROWSER_OPEN`, `-DBASE_URL`) and environment variables, ignoring unexpanded `${...}` Maven placeholders.

### 8.2 `TestMeta.java`
Custom `@Retention(RetentionPolicy.RUNTIME)` annotation attaching `id`, `module`, `title`, `preconditions`, `steps`, `testData`, and `expected` to each `@Test` method so console logs, HTML reports, and CSV registers stay synchronized with the code.

### 8.3 `TestExecutionListener.java`
Implements TestNG `ITestListener` and `ISuiteListener`. Resolves `@TestMeta` (plus `@DataProvider` parameters like `TC-009a`), logs real-time execution status, captures `TakesScreenshot` PNG evidence on failure, prints the final suite summary, and exports `reports/SafeSignal_Execution_Report.html` and `reports/SafeSignal_Test_Case_Register.csv`.

### 8.4 `BaseTest.java`
Manages WebDriver lifecycle (`@BeforeMethod`, `@AfterMethod(alwaysRun = true)`), `@Listeners(TestExecutionListener.class)`, Render cold-start tolerance, centered scrolling (`scrollToCenter`), `clickElement()`, `clickElementNoPause()` (for fast `.flash-message` capture), `typeText()`, `selectByVisibleText()`, HTML5 validity helpers (`isHtml5FieldInvalid()`), and configurable `demoPause()` delays.

```java
protected void waitForAppPageReady() {
    waitForNonInterstitialReady();
    String title = driver.getTitle();
    String bodyText = driver.findElement(By.tagName("body")).getText();
    if ("502".equals(title.trim()) || (bodyText.contains("Powered by") && bodyText.contains("Bad Gateway"))) {
        pauseSeconds(3.0);
        driver.navigate().refresh();
        waitForNonInterstitialReady();
    }
}
```

### 8.5 Test Classes (`com.safesignal.tests`)

| Actual Test Class | Test Cases | Primary Responsibilities & TestNG Features |
| --- | --- | --- |
| `HomePageTest` | `TC-001`–`TC-005` | Homepage load, `1930` banner dismiss, `cybercrime.gov.in` link attrs, menu toggle, hero capture redirect/submit. |
| `QuickCheckTest` | `TC-006`–`TC-010` (`TC-009a`–`e`) | Sample chips, counter update, HTML5/whitespace checks, `@DataProvider` 5 scam vectors, benign `risk-low` scan. |
| `AssistantTest` | `TC-011`–`TC-015` | RAG chat load, OTP & parcel scenarios, multi-turn follow-up, `.chat-sources` verification, gibberish fallback, `#chatReset`. |
| `QuerySubmissionTest` | `TC-016`–`TC-019` | Form schema, 9 categories, empty/whitespace validation, `.txt` rejection, valid PNG upload & ticket credentials. |
| `QueryTrackingTest` | `TC-020`–`TC-023` (`TC-022a`–`b`) | `SS-[A-Z0-9]{8}` pattern validation, `@DataProvider` invalid credentials, live status retrieval via fresh submission. |
| `HumanSupportTest` | `TC-024`–`TC-025` | Desk availability (`QUEUE ACTIVE`), `1930` warning, 9 topics, empty/whitespace validation. |
| `PublicReportsTest` | `TC-026`–`TC-029`, `TC-043` (`TC-027a`–`b`) | `/reports` load, privacy notice, empty/non-matching search, homepage `/reports/1` link check, card summaries & archive sync. |
| `QuizTest` | `TC-030`–`TC-032` | Scenario 1 initial state, correct/incorrect feedback & CSS classes, 6/6 completion & `Try again` reset. |
| `AuthenticationTest` | `TC-033`–`TC-036` (`TC-035a`–`b`) | Login UI, `Show`/`Hide` password toggle, registration `minlength="8"`, `@DataProvider` invalid logins, `/admin/login`. |
| `SecurityTest` | `TC-037a`–`e`, `TC-038`, `TC-039` | `@DataProvider` unauthenticated `/admin/*` redirects, `/my-queries` redirect, session-check JSON, CSRF tokens, `noopener`. |
| `EndToEndTest` | `TC-040`–`TC-042` | 3 cross-module journeys (Hero→Quick Check→Assistant, Submit→Track, Menu→Quiz 6/6). |

### 8.6 Proposed Page Object Model (POM) Extension *(Future — Not Yet Implemented)*
While the current codebase follows the single-package structure of `SeleniumMiniProject2025.pdf`, the architecture can be extended into a full POM hierarchy by adding `BasePage` and dedicated page objects (`HomePage`, `QuickCheckPage`, `AssistantPage`, `QuerySubmissionPage`, `QueryTrackingPage`, `HumanSupportPage`, `PublicReportsPage`, `QuizPage`, `AuthenticationPage`). These classes are **proposed** enhancements and do not currently exist in `src/`.

---

## 9. Module Description

- **Homepage & Emergency Helpline (`/`):** Displays hero triage bar (`#heroCaptureForm`), `#emergencyBanner` with `tel:1930` (`Call 1930`) and `https://cybercrime.gov.in/` (`target="_blank" rel="noopener noreferrer"`), primary nav, `#menuToggle` drawer (`#siteMenu`), live workspace cards, and 6 feature cards. Verified working; note that clicking `Check Message →` with an empty hero input redirects to `/submit`.
- **Quick Check (`/quick-check`):** Local rule-based message scanner covering 9 scam categories across 6 UI cards, with 3 `.ss-sample-chip` prompts, `#message` textarea (`maxlength="5000"`), `#messageCounter`, and `.result-panel` (`risk-high` / `risk-low`). Verified working across all 5 tested scam vectors and benign messages.
- **AI Safety Assistant & RAG (`/assistant`):** Interactive chat (`#chatForm`, `#chatMessage`, `#chatSend`, `#chatReset`) posting JSON to `/api/chat` and rendering `.chat-bubble.bot` replies plus `.chat-sources` citations grounded in 16 safety guides. Core Q&A, follow-ups, and source grounding work cleanly; however, inspecting `/static/js/submit.js` and dynamic behavior revealed that `#chatReset` does not abort an in-flight `fetch('/api/chat')` request (a confirmed client-side race condition).
- **Cyber-Safety Query Submission (`/submit`):** Multipart form supporting optional `name`, `email`, `category` (9 options), up to 5 proof files (`#proof_files` with PNG/JPG/WebP/audio/video signature checks), required `#description` (`minlength="15"`), and opt-in `consent` checkbox. Anonymous submissions generate an `SS-XXXXXXXX` reference ID and 10-character private access code on `.anonymous-ticket-panel`. Verified working.
- **Anonymous Query Tracking (`/check-query`, `/query-status/<ref>`):** Validates `SS-[A-Z0-9]{8}` pattern on `#reference` and checks credentials against hashed access codes, displaying status pill (`Open`), category, UTC timestamp, and submitted details. Verified working.
- **Human Support (`/contact-human`):** Shows live administrator presence (`Human support is currently offline.` / `Status: QUEUE ACTIVE`), emergency `1930` warning, and a multipart support request form (`topic` dropdown, proof files, `description`). Availability display and validation verified.
- **Public Scam Reports (`/reports`):** Searchable archive (`form.search-form input[name='q']`) with PII-redaction policy text. Search page and empty-state rendering work, **but 3 confirmed defects were caught**: homepage `Read case →` links (`/reports/1`, `/reports/2`) return `404 Page not found`, homepage report cards render blank `<p></p>` summaries, and `/reports` (including all 6 homepage category chips) shows `No matching public reports` despite the homepage advertising `2 Resolved & anonymized cases`.
- **Cyber-Safety Quiz (`/quiz`):** Client-side 6-scenario quiz (`quiz.js`) with immediate explanations, `.correct`/`.incorrect` button styling, score summary (`You scored X / 6`), and `#tryAgain` restart. Verified working.
- **Authentication & Security (`/login`, `/register`, `/admin/login`, `/admin/*`, `/my-queries`):** Separate public user and restricted administrator login panels with `Show`/`Hide` password toggles, registration `minlength="8"`, CSRF tokens on all POST forms, `rel="noopener"` on external links, and reliable redirects for unauthenticated requests to `/admin/*` and `/my-queries`. Verified working within unauthenticated scope.

---

## 10. Project Folder Structure

```text
SafeSignal-Selenium-Testing/
├── pom.xml
├── testng.xml
├── README.md
├── SeleniumMiniProject2025.pdf
├── SafeSignal_Documentation/
│   ├── PROJECT_DOCUMENTATION.md
│   └── SafeSignal_Project_Documentation_Shivam_Bhatt.pdf
├── SafeSignal_Test_Reports/
│   ├── SafeSignal-Software-Test-Report.docx
│   ├── SafeSignal-Bug-Report.docx
│   └── Sprint-02.xlsx
├── reports/
│   ├── SafeSignal_Execution_Report.html
│   └── SafeSignal_Test_Case_Register.csv
├── screenshots/
│   ├── TC-028_verifyHomepagePublicReportLinksResolve_20261219_013110.png
│   ├── TC-029_verifyHomepageReportSummariesPopulated_20261219_013120.png
│   └── TC-043_verifyHomepageReportCountMatchesArchive_20261219_013129.png
└── src/
    └── test/
        ├── java/com/safesignal/tests/
        │   ├── BaseTest.java
        │   ├── TestConfig.java
        │   ├── TestMeta.java
        │   ├── TestExecutionListener.java
        │   ├── HomePageTest.java
        │   ├── QuickCheckTest.java
        │   ├── AssistantTest.java
        │   ├── QuerySubmissionTest.java
        │   ├── QueryTrackingTest.java
        │   ├── HumanSupportTest.java
        │   ├── PublicReportsTest.java
        │   ├── QuizTest.java
        │   ├── AuthenticationTest.java
        │   ├── SecurityTest.java
        │   └── EndToEndTest.java
        └── resources/
            ├── config.properties
            └── testdata/
                ├── sample_proof.png
                └── invalid_proof.txt
```

---

## 11. Description of Files

| File / Directory | Purpose |
| --- | --- |
| `pom.xml` | Maven build configuration (Java 17, Selenium `4.39.0`, TestNG `7.11.0`, Surefire `3.5.4`, delay property forwarding) |
| `testng.xml` | TestNG XML suite executing all 11 SafeSignal test classes sequentially |
| `README.md` | Eclipse import instructions, Maven run commands, and configurable pause documentation |
| `src/test/resources/config.properties` | Default URL, `demo.delay.seconds=1.2`, `post.test.delay.seconds=1.5`, timeouts, and report paths |
| `src/test/resources/testdata/*` | `sample_proof.png` (valid 10×10 PNG fixture) and `invalid_proof.txt` (rejected text upload fixture) |
| `TestConfig.java` | Reads `config.properties` and overrides from `-D` system properties and environment variables |
| `TestMeta.java` | Annotation capturing Test Case ID, module, title, preconditions, steps, test data, and expected result |
| `TestExecutionListener.java` | Prints live console logs and final summary; captures PNG screenshots on failures; exports HTML & CSV reports |
| `BaseTest.java` | Chrome setup/teardown, Render cold-start/502 wait, centered scroll, explicit waits, and demo pause helpers |
| `src/test/java/com/safesignal/tests/*Test.java` | 11 TestNG test classes covering functional modules, security checks, and 3 E2E workflows |
| `reports/SafeSignal_Execution_Report.html` | Self-contained dark-themed HTML execution report with KPI cards and screenshot links |
| `reports/SafeSignal_Test_Case_Register.csv` | Machine-readable CSV register of all 54 executed test cases |
| `screenshots/*.png` | Automatic browser screenshots captured at the exact moment of assertion failure |
| `SafeSignal_Test_Reports/SafeSignal-Software-Test-Report.docx` | Formal QA Software Test Report document (`10` sections + `57`-case register) |
| `SafeSignal_Test_Reports/SafeSignal-Bug-Report.docx` | Formal Bug Report detailing confirmed bugs, observations, untested scope, and Render env issues |
| `SafeSignal_Test_Reports/Sprint-02.xlsx` | Sprint 2 QA Test & Bug tracking Excel workbook (`Manual_Testing` + `Bug_Report` sheets) |

---

## 12. Development Methodology

1. **Methodology Alignment:** Studied `SeleniumMiniProject2025.pdf` to mirror its Maven layout, `BaseTest.java` lifecycle, `@Test(priority)` ordering, `@DataProvider` usage, explicit waits, and `testng.xml` suite execution.
2. **Live Application Reconnaissance:** Inspected all SafeSignal routes and client-side scripts (`main.js`, `submit.js`, `quiz.js`) in visible Chrome to record verified IDs, CSS selectors, validation rules, and Render cold-start interstitial behavior.
3. **Framework Implementation:** Built `TestConfig`, `@TestMeta`, `TestExecutionListener`, and `BaseTest` with visible Chrome execution, `DEMO_DELAY_SECONDS` pauses, automatic failure screenshots, and HTML/CSV report generation.
4. **Module & E2E Test Authoring:** Implemented all 11 test classes using clearly labeled QA test payloads (`[QA ... TEST - SAFE IGNORE]`) without modifying the deployed application or polluting public data.
5. **Stabilization & Debugging:** Resolved sticky `<header>` click interception using `scrollToCenter()`, excluded `.chat-bubble.typing` when waiting for AI replies, captured `.flash-message` prior to 3.8s/5.2s auto-dismissal via `clickElementNoPause()`, fixed CSS `%` escaping in HTML report generation, and added single-retry resilience for transient Render `502 Bad Gateway` errors.
6. **Full Suite Execution & Reporting:** Executed all 54 test invocations in visible Chrome, reviewed failure screenshots, and authored the test, bug, and project documentation deliverables.

---

## 13. Synchronization, Validation and Exception Handling

- **Explicit Waits (`WebDriverWait`):** Configured at `20s` (`EXPLICIT_WAIT_SECONDS`) in `BaseTest` for visibility and clickability (`ExpectedConditions.visibilityOfElementLocated`, `elementToBeClickable`), extended to `30s` for `/api/chat` responses in `AssistantTest`, and `120s` (`COLD_START_WAIT_SECONDS`) for Render wake-up.
- **Render Interstitial & 502 Recovery:** `BaseTest.waitForAppPageReady()` polls `document.readyState === "complete"` and waits until `driver.getTitle()` is neither blank nor `"Render - Application loading"`. If a transient `502` Bad Gateway proxy response occurs, it pauses 3 seconds and refreshes once—without masking genuine `404` application pages.
- **Sticky Header Click Prevention:** SafeSignal's fixed top `<header>` can intercept clicks on elements scrolled near the top edge (observed on `#chatReset`). `BaseTest.scrollToCenter()` executes `scrollIntoView({behavior:'instant', block:'center'})` prior to every click.
- **Auto-Dismissing Flash Capture:** `main.js` removes `.flash.success` after `3800ms` and `.flash.error` after `5200ms`. Tests validating flash banners use `clickElementNoPause()` followed immediately by `captureFlashMessage()` (`5s` wait) before calling `demoPause()`.
- **HTML5 Constraint Checking:** `isHtml5FieldInvalid()` evaluates `arguments[0].checkValidity()` via `JavascriptExecutor` to verify `required`, `minlength="15"`, `minlength="8"`, and `pattern="SS-[A-Z0-9]{8}"` enforcement cleanly.
- **Interrupt-Safe Demo Pauses:** `BaseTest.pauseSeconds()` catches `InterruptedException` and restores `Thread.currentThread().interrupt()`.

---

## 14. Testing

The full suite (`testng.xml`) was executed live in visible Chrome on **2026-12-18 (23:39:30–23:51:03 IST)** against `https://safesignal-io18.onrender.com`:

- **Total Executed:** `54`
- **Passed:** `51` (`94.44%`)
- **Failed:** `3` (`5.56%`) — `TC-028`, `TC-029`, `TC-043` (genuine defects in `PublicReportsTest`)
- **Skipped:** `0`
- **Blocked / Not Run (Outside Non-Destructive / Unauthenticated Scope):** Authenticated Admin dashboard operations, authenticated `/my-queries` flows, and valid `/contact-human` POST persistence.

---

## 15. Test Cases

### 15.1 Executed Automated Test Cases (`54` Invocations)

| Test ID | Test Class / Method | Module | Scenario | Expected Result | Actual Result | Status |
| :-: | --- | --- | --- | --- | --- | :-: |
| TC-001 | `HomePageTest.verifyHomepageLoadingAndTitle()` | Homepage & Navigation | Verify homepage loading, title, and hero content | Homepage loads with SafeSignal title, hero H1 heading, and local triage badge. | Homepage loads with SafeSignal title, hero H1 heading, and local triage badge. | **PASS** |
| TC-002 | `HomePageTest.verifyEmergencyHelplineBanner()` | Homepage & Navigation | Verify emergency cybercrime helpline 1930 banner and dismiss control | Emergency 1930 24x7 notice and Call 1930 link are visible and dismiss button hides banner. | Emergency 1930 24x7 notice and Call 1930 link are visible and dismiss button hides banner. | **PASS** |
| TC-003 | `HomePageTest.verifyExternalOfficialCybercrimeLink()` | Homepage & Navigation | Verify external official cybercrime portal links | Links point to https://cybercrime.gov.in/ with target=_blank and rel=noopener. | Links point to https://cybercrime.gov.in/ with target=_blank and rel=noopener. | **PASS** |
| TC-004 | `HomePageTest.verifyNavigationLinksAndMenu()` | Homepage & Navigation | Verify primary header navigation and menu drawer links | All expected nav and menu routes exist and Quick Check navigation succeeds. | All expected nav and menu routes exist and Quick Check navigation succeeds. | **PASS** |
| TC-005 | `HomePageTest.verifyHeroCaptureFormBehavior()` | Homepage & Navigation | Verify homepage hero capture form empty redirect and message submission | Empty hero input routes to /submit; non-empty text submits to /quick-check and renders triage result. | Empty hero input routes to /submit; non-empty text submits to /quick-check and renders triage result. | **PASS** |
| TC-006 | `QuickCheckTest.verifyQuickCheckPageLoads()` | Quick Check | Verify Quick Check page loading, sample chips, and category coverage | Quick Check loads with 0/5000 counter, 3 sample chips, and 6 local pattern vector cards. | Quick Check loads with 0/5000 counter, 3 sample chips, and 6 local pattern vector cards. | **PASS** |
| TC-007 | `QuickCheckTest.verifySamplePromptChips()` | Quick Check | Verify sample prompt chips populate textarea and update counter | Clicking each sample chip fills the textarea with data-sample and updates N/5000 counter. | Clicking each sample chip fills the textarea with data-sample and updates N/5000 counter. | **PASS** |
| TC-008 | `QuickCheckTest.verifyEmptyAndWhitespaceInput()` | Quick Check | Verify empty and whitespace-only input validation | Empty field fails HTML5 validation; whitespace submission shows error flash 'Paste a message to check first.'. | Empty field fails HTML5 validation; whitespace submission shows error flash 'Paste a message to check first.'. | **PASS** |
| TC-009a | `QuickCheckTest.verifyKnownScamPatterns()` | Quick Check | Verify scam pattern detection and warning guidance [Bank KYC Phishing] | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | **PASS** |
| TC-009b | `QuickCheckTest.verifyKnownScamPatterns()` | Quick Check | Verify scam pattern detection and warning guidance [Fake Delivery Fee] | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | **PASS** |
| TC-009c | `QuickCheckTest.verifyKnownScamPatterns()` | Quick Check | Verify scam pattern detection and warning guidance [UPI QR & PIN Trap] | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | **PASS** |
| TC-009d | `QuickCheckTest.verifyKnownScamPatterns()` | Quick Check | Verify scam pattern detection and warning guidance [Fake Job Registration] | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | **PASS** |
| TC-009e | `QuickCheckTest.verifyKnownScamPatterns()` | Quick Check | Verify scam pattern detection and warning guidance [Remote Access Refund] | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | Result panel flags risk (non-low), displays warning signs, recommended next steps, and prototype disclaimer. | **PASS** |
| TC-010 | `QuickCheckTest.verifyBenignMessageLowRiskResult()` | Quick Check | Verify benign non-suspicious message returns low-risk guidance | Result panel has class risk-low with 'No strong indicators detected' and safety reminder. | Result panel has class risk-low with 'No strong indicators detected' and safety reminder. | **PASS** |
| TC-011 | `AssistantTest.verifyAssistantPageLoads()` | AI Assistant & RAG | Verify AI Assistant page loading, RAG badge, and quick prompts | Assistant interface loads with initial greeting, 4 sample prompt chips, and active chat controls. | Assistant interface loads with initial greeting, 4 sample prompt chips, and active chat controls. | **PASS** |
| TC-012 | `AssistantTest.verifyOtpFraudScenarioAndSources()` | AI Assistant & RAG | Verify OTP fraud scenario guidance and RAG source grounding | Assistant warns against sharing OTP, advises contacting bank via official channel / 1930, and cites matching OTP/bank guides. | Assistant warns against sharing OTP, advises contacting bank via official channel / 1930, and cites matching OTP/bank guides. | **PASS** |
| TC-013 | `AssistantTest.verifyCourierLinkAndFollowUpConversation()` | AI Assistant & RAG | Verify fake courier fee scenario and multi-turn follow-up guidance | Both initial and follow-up replies advise not paying via unfamiliar link, verifying with courier directly, and cite delivery guide. | Both initial and follow-up replies advise not paying via unfamiliar link, verifying with courier directly, and cite delivery guide. | **PASS** |
| TC-014 | `AssistantTest.verifyEmptyAndInvalidAssistantInput()` | AI Assistant & RAG | Verify empty input guard and out-of-scope gibberish handling | Empty triggers HTML5 required; whitespace is ignored; gibberish receives honest out-of-scope fallback. | Empty triggers HTML5 required; whitespace is ignored; gibberish receives honest out-of-scope fallback. | **PASS** |
| TC-015 | `AssistantTest.verifyNewChatReset()` | AI Assistant & RAG | Verify New chat button clears conversation and restores initial greeting | Chat resets to 1 initial bot greeting bubble and clears user/bot history. | Chat resets to 1 initial bot greeting bubble and clears user/bot history. | **PASS** |
| TC-016 | `QuerySubmissionTest.verifyQueryFormFieldsAndCategories()` | Query Submission | Verify query submission form fields, optional/required markers, and categories | Form displays all expected inputs with required minlength=15 on description and 9 category options. | Form displays all expected inputs with required minlength=15 on description and 9 category options. | **PASS** |
| TC-017 | `QuerySubmissionTest.verifyEmptyAndWhitespaceValidation()` | Query Submission | Verify empty and whitespace-only description validation | Empty field triggers HTML5 validation; 15 spaces triggers server error 'Choose a category and provide at least 15 characters of detail.'. | Empty field triggers HTML5 validation; 15 spaces triggers server error 'Choose a category and provide at least 15 characters of detail.'. | **PASS** |
| TC-018 | `QuerySubmissionTest.verifyInvalidProofFileRejection()` | Query Submission | Verify unsupported proof file type upload is rejected | Server rejects unsupported .txt proof file with flash error listing supported image/audio/video formats. | Server rejects unsupported .txt proof file with flash error listing supported image/audio/video formats. | **PASS** |
| TC-019 | `QuerySubmissionTest.verifyValidAnonymousSubmissionWithPngProof()` | Query Submission | Verify valid anonymous query submission with valid PNG proof file | Displays 'Your query was submitted successfully.' and generates SS-XXXXXXXX Reference ID and 10-char Access Code. | Displays 'Your query was submitted successfully.' and generates SS-XXXXXXXX Reference ID and 10-char Access Code. | **PASS** |
| TC-020 | `QueryTrackingTest.verifyTrackingPageLoads()` | Query Tracking | Verify Check My Query page loading and format instructions | Check My Query page loads with SS-[A-Z0-9]{8} input pattern and privacy recovery guidance. | Check My Query page loads with SS-[A-Z0-9]{8} input pattern and privacy recovery guidance. | **PASS** |
| TC-021 | `QueryTrackingTest.verifyEmptyAndMalformedTrackingFields()` | Query Tracking | Verify empty and malformed reference format validation | HTML5 required and pattern validation block empty and malformed submissions on /check-query. | HTML5 required and pattern validation block empty and malformed submissions on /check-query. | **PASS** |
| TC-022a | `QueryTrackingTest.verifyInvalidTrackingCredentials()` | Query Tracking | Verify invalid reference credentials display error message [SS-TEST0000 + INVALID123] | Stays on /check-query and displays flash error 'We could not verify that reference and access code...'. | Stays on /check-query and displays flash error 'We could not verify that reference and access code...'. | **PASS** |
| TC-022b | `QueryTrackingTest.verifyInvalidTrackingCredentials()` | Query Tracking | Verify invalid reference credentials display error message [SS-99999999 + WRONG00000] | Stays on /check-query and displays flash error 'We could not verify that reference and access code...'. | Stays on /check-query and displays flash error 'We could not verify that reference and access code...'. | **PASS** |
| TC-023 | `QueryTrackingTest.verifyValidTrackingCredentials()` | Query Tracking | Verify valid reference credentials retrieve live query status | Navigates to /query-status/SS-XXXXXXXX showing Open status, category, and exact submitted description. | Navigates to /query-status/SS-XXXXXXXX showing Open status, category, and exact submitted description. | **PASS** |
| TC-024 | `HumanSupportTest.verifyHumanSupportPageAndAvailability()` | Human Support | Verify Human Support page loading, availability status, and support actions | Human Support page displays live availability/queue status, 1930 emergency advice, and Assistant/Quick Check links. | Human Support page displays live availability/queue status, 1930 emergency advice, and Assistant/Quick Check links. | **PASS** |
| TC-025 | `HumanSupportTest.verifyHumanSupportFormAndValidation()` | Human Support | Verify support request form controls and empty/whitespace validation | Form has optional contact/proof fields, 9 topics, required description, and rejects empty/whitespace input. | Form has optional contact/proof fields, 9 topics, required description, and rejects empty/whitespace input. | **PASS** |
| TC-026 | `PublicReportsTest.verifyPublicReportsPageLoadsAndPrivacyStatement()` | Public Reports | Verify Public Reports page loading, search bar, and privacy notice | Public Reports page loads with search form and privacy notice stating only resolved, consented, redacted reports appear. | Public Reports page loads with search form and privacy notice stating only resolved, consented, redacted reports appear. | **PASS** |
| TC-027a | `PublicReportsTest.verifyEmptyAndNonMatchingSearch()` | Public Reports | Verify Public Reports search handles empty and non-matching terms cleanly [Empty Search] | Search URL updates with ?q= parameter and displays 'No matching public reports' without server errors. | Search URL updates with ?q= parameter and displays 'No matching public reports' without server errors. | **PASS** |
| TC-027b | `PublicReportsTest.verifyEmptyAndNonMatchingSearch()` | Public Reports | Verify Public Reports search handles empty and non-matching terms cleanly [Non-Matching Query] | Search URL updates with ?q= parameter and displays 'No matching public reports' without server errors. | Search URL updates with ?q= parameter and displays 'No matching public reports' without server errors. | **PASS** |
| TC-028 | `PublicReportsTest.verifyHomepagePublicReportLinksResolve()` | Public Reports | Verify homepage public scam case detail links resolve without 404 | Clicking a listed public report link opens a valid public report detail page (not HTTP 404 Page not found). | Failed: Broken public report link (https://safesignal-io18.onrender.com/reports/1) returned 404 Page not found. Title: 404 — SafeSignal expected [false] but found [true] | **FAIL** |
| TC-029 | `PublicReportsTest.verifyHomepageReportSummariesPopulated()` | Public Reports | Verify homepage approved report cards render non-empty summaries | Each homepage public report card displays a non-empty case summary description. | Failed: Homepage public report card contains an empty summary paragraph (<p></p>) expected [false] but found [true] | **FAIL** |
| TC-043 | `PublicReportsTest.verifyHomepageReportCountMatchesArchive()` | Public Reports | Verify homepage advertised approved report count matches /reports archive | When homepage advertises > 0 resolved & anonymized public cases, /reports lists matching public report entries. | Failed: Homepage advertises 2 resolved & anonymized public cases, but /reports shows 'No matching public reports' expected [false] but found [true] | **FAIL** |
| TC-030 | `QuizTest.verifyQuizInitialState()` | Cyber-Safety Quiz | Verify Quiz page loading, Scenario 1 display, and initial button state | Quiz displays 'Scenario 1 of 6', 2 answer options, hidden explanation, and disabled Next button. | Quiz displays 'Scenario 1 of 6', 2 answer options, hidden explanation, and disabled Next button. | **PASS** |
| TC-031 | `QuizTest.verifyCorrectAndIncorrectAnswerFeedback()` | Cyber-Safety Quiz | Verify correct and incorrect answer selection feedback and button states | Correct answer adds .correct and shows 'Correct.'; wrong answer adds .incorrect and shows 'Not quite.'. | Correct answer adds .correct and shows 'Correct.'; wrong answer adds .incorrect and shows 'Not quite.'. | **PASS** |
| TC-032 | `QuizTest.verifyQuizCompletionAndRestart()` | Cyber-Safety Quiz | Verify full 6-scenario quiz completion, score display, and Try again restart | Quiz completes with 6 / 6 score and Try again resets quiz back to Scenario 1 of 6. | Quiz completes with 6 / 6 score and Try again resets quiz back to Scenario 1 of 6. | **PASS** |
| TC-033 | `AuthenticationTest.verifyLoginPageAndPasswordToggle()` | Authentication | Verify Login page loading, password visibility toggle, and register link | Login page renders properly and Show/Hide button toggles password input type between password and text. | Login page renders properly and Show/Hide button toggles password input type between password and text. | **PASS** |
| TC-034 | `AuthenticationTest.verifyEmptyLoginAndRegisterPasswordPolicy()` | Authentication | Verify empty login credentials and short registration password validation | Empty login fields fail HTML5 required check; /register rejects password shorter than 8 characters. | Empty login fields fail HTML5 required check; /register rejects password shorter than 8 characters. | **PASS** |
| TC-035a | `AuthenticationTest.verifyInvalidUserLoginRejected()` | Authentication | Verify invalid user login credentials are rejected cleanly [Nonexistent User] | Remains on /login and displays flash error 'Email or password was not recognised.'. | Remains on /login and displays flash error 'Email or password was not recognised.'. | **PASS** |
| TC-035b | `AuthenticationTest.verifyInvalidUserLoginRejected()` | Authentication | Verify invalid user login credentials are rejected cleanly [Invalid Account Creds] | Remains on /login and displays flash error 'Email or password was not recognised.'. | Remains on /login and displays flash error 'Email or password was not recognised.'. | **PASS** |
| TC-036 | `AuthenticationTest.verifyAdminLoginInvalidCredentials()` | Authentication | Verify Admin Login page separation and invalid admin credentials rejection | Admin login displays restricted notice and rejects invalid credentials with 'Admin credentials were not recognised.'. | Admin login displays restricted notice and rejects invalid credentials with 'Admin credentials were not recognised.'. | **PASS** |
| TC-037a | `SecurityTest.verifyProtectedAdminRoutesDenied()` | Security | Verify unauthenticated access to protected admin routes redirects to /admin/login [/admin] | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | **PASS** |
| TC-037b | `SecurityTest.verifyProtectedAdminRoutesDenied()` | Security | Verify unauthenticated access to protected admin routes redirects to /admin/login [/admin/dashboard] | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | **PASS** |
| TC-037c | `SecurityTest.verifyProtectedAdminRoutesDenied()` | Security | Verify unauthenticated access to protected admin routes redirects to /admin/login [/admin/queries] | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | **PASS** |
| TC-037d | `SecurityTest.verifyProtectedAdminRoutesDenied()` | Security | Verify unauthenticated access to protected admin routes redirects to /admin/login [/admin/reports] | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | **PASS** |
| TC-037e | `SecurityTest.verifyProtectedAdminRoutesDenied()` | Security | Verify unauthenticated access to protected admin routes redirects to /admin/login [/admin/support] | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | Unauthenticated requests redirect immediately to /admin/login with 'Admin Login — SafeSignal'. | **PASS** |
| TC-038 | `SecurityTest.verifyPrivateUserRouteAndSessionEndpoints()` | Security | Verify /my-queries access control and unauthenticated session-check endpoints | /my-queries redirects to /login?next=/my-queries and session endpoints confirm authenticated=false. | /my-queries redirects to /login?next=/my-queries and session endpoints confirm authenticated=false. | **PASS** |
| TC-039 | `SecurityTest.verifyCsrfTokensAndExternalLinkSecurity()` | Security | Verify CSRF protection tokens on POST forms and rel=noopener on external links | All POST forms include non-empty csrf_token fields and target=_blank external links include rel=noopener. | All POST forms include non-empty csrf_token fields and target=_blank external links include rel=noopener. | **PASS** |
| TC-040 | `EndToEndTest.e2eQuickCheckToAiAssistantFlow()` | End-to-End Workflows | E2E Journey 1: Homepage Quick Check triage followed by AI Assistant guidance | Quick Check flags High caution, navigates cleanly to AI Assistant, and assistant responds with grounded OTP/phishing guidance and sources. | Quick Check flags High caution, navigates cleanly to AI Assistant, and assistant responds with grounded OTP/phishing guidance and sources. | **PASS** |
| TC-041 | `EndToEndTest.e2eQuerySubmissionToTrackingFlow()` | End-to-End Workflows | E2E Journey 2: Anonymous Query Submission followed by Private Query Tracking | Query submission produces SS-XXXXXXXX & 10-char code, which retrieves Open status and exact details on /query-status/SS-XXXXXXXX. | Query submission produces SS-XXXXXXXX & 10-char code, which retrieves Open status and exact details on /query-status/SS-XXXXXXXX. | **PASS** |
| TC-042 | `EndToEndTest.e2eHomepageMenuToQuizCompletionFlow()` | End-to-End Workflows | E2E Journey 3: Homepage Menu navigation to Cyber-Safety Quiz completion and restart | User navigates from homepage menu, scores 6 / 6 ('Cyber Safe.'), and restarts cleanly at Scenario 1 of 6. | User navigates from homepage menu, scores 6 / 6 ('Cyber Safe.'), and restarts cleanly at Scenario 1 of 6. | **PASS** |

### 15.2 Untested / Blocked Scenarios (Excluded Safely)

| Proposed ID | Module | Scenario | Reason Marked Blocked / Not Run | Status |
| :-: | --- | --- | --- | :-: |
| TC-BLK-01 | Admin Workspace | Admin login, query resolution, and public report approval/redaction | Admin credentials not provided; unauthorized access prohibited | **Blocked** |
| TC-BLK-02 | User Account | Sign in to `/my-queries` and verify personal query history after login | Avoided creating persistent production test accounts in live SQLite DB | **Blocked** |
| TC-BLK-03 | Human Support | Valid POST submission creating a live human-support ticket | Omitted to avoid flooding the live human support queue | **Not Run** |

---

## 16. Types of Testing

- **Functional UI Testing:** Verifies rendered headings, links, forms, quiz interactions, and result cards in Chrome.
- **Client & Server Validation Testing:** Verifies HTML5 constraints (`required`, `minlength`, `pattern`) and Flask server-side error flashes for whitespace, unsupported `.txt` files, invalid tracking codes, and bad login credentials.
- **Data-Driven Testing (`@DataProvider`):** Tests 5 scam categories (`TC-009a`–`e`), 2 invalid tracking pairs (`TC-022a`–`b`), 2 report searches (`TC-027a`–`b`), 2 invalid user logins (`TC-035a`–`b`), and 5 protected admin routes (`TC-037a`–`e`).
- **RAG Grounding & Relevance Testing:** Checks that AI Assistant replies give situation-appropriate guidance (`OTP`, `courier`, `1930`) backed by matching `.chat-sources` guide titles and fall back honestly on gibberish.
- **Access Control & Security Checks:** Verifies unauthenticated redirects on `/admin/*` and `/my-queries`, unauthenticated `/session-check` responses, CSRF tokens across 6 POST forms, and `rel="noopener"` on external links.
- **End-to-End Workflow Testing:** Executes 3 multi-page journeys spanning Homepage → Quick Check → AI Assistant, Submit → Anonymous Tracking, and Homepage Menu → Quiz Completion.

---

## 17. Installation and Execution

### 17.1 Prerequisites
- **Java 17+** (verified on Oracle JDK `21.0.12.1` compiling to Java `17`)
- **Apache Maven 3.8+** or **Eclipse IDE** with built-in `m2e` Maven & **TestNG for Eclipse**
- **Google Chrome** installed (Selenium Manager `0.4.39` fetches matching ChromeDriver automatically)
- Internet access for initial Maven artifacts and reaching `https://safesignal-io18.onrender.com`

### 17.2 Import and Execute in Eclipse IDE
1. Open **Eclipse IDE**.
2. Go to **File → Import...**.
3. Select **Maven → Existing Maven Projects** and click **Next**.
4. Browse to the `SafeSignal-Selenium-Testing` folder containing `pom.xml` and click **Finish**.
5. Right-click the project → **Maven → Update Project...** (`Alt+F5`).
6. Right-click `testng.xml` → **Run As → TestNG Suite** (visible Chrome opens automatically).
7. Watch live `[STARTED]` / `[PASS]` / `[FAIL]` logs and the final summary in the **Eclipse Console** and inspect the **TestNG Results** tab.

### 17.3 Command-Line Execution & Configurable Delays
```bash
mvn clean test
mvn clean test -DDEMO_DELAY_SECONDS=2.0 -DPOST_TEST_DELAY_SECONDS=2.5
mvn clean test -DKEEP_BROWSER_OPEN=true
```

> **Local Environment Note:** In the test environment used for verification, standalone `mvn` was not installed on system `PATH`, so `clean test` was executed using Apache Maven `3.9.16` via the installed Eclipse `m2e` runtime (`org.apache.maven.cli.MavenCli`).

### 17.4 Output Artifact Locations
- **Eclipse / Terminal Console:** Live execution logs and `========== SAFESIGNAL TEST SUMMARY ==========`
- **HTML Execution Report:** `reports/SafeSignal_Execution_Report.html`
- **Test Case Register CSV:** `reports/SafeSignal_Test_Case_Register.csv`
- **Failure Screenshots:** `screenshots/<TC-ID>_<methodName>_<timestamp>.png`
- **Maven Surefire / TestNG Native Reports:** `target/surefire-reports/emailable-report.html` and `target/surefire-reports/index.html`

---

## 18. Sample Console Output

Actual excerpt from the verified visible Chrome suite execution (`clean test`, 2026-12-18 23:39:30–23:51:03 IST):

```text
==========================================================================
 SAFESIGNAL SELENIUM AUTOMATION SUITE STARTED
 Target URL         : https://safesignal-io18.onrender.com
 Demo Delay (sec)   : 1.2
 Post-Test Delay (s): 1.5
 Started At         : 2026-12-18 23:39:30
==========================================================================
[STARTED] TC-001 - Verify homepage loading, title, and hero content
[PASS] TC-001 - Verify homepage loading, title, and hero content (0.12s)
...
[STARTED] TC-028 - Verify homepage public scam case detail links resolve without 404
[FAIL] TC-028 - Verify homepage public scam case detail links resolve without 404 | Reason: Broken public report link (https://safesignal-io18.onrender.com/reports/1) returned 404 Page not found. Title: 404 — SafeSignal expected [false] but found [true] | Screenshot: screenshots/TC-028_verifyHomepagePublicReportLinksResolve_20261218_234642.png
...
========== SAFESIGNAL TEST SUMMARY ==========
Total Tests: 54
Passed: 51
Failed: 3
Skipped: 0
Execution Duration: 11m 32s
==============================================
[ERROR] Tests run: 54, Failures: 3, Errors: 0, Skipped: 0
```

---

## 19. Testing Calculations and Test Distribution

### 19.1 Assertion Comparison
```java
Assert.assertEquals(driver.getTitle(), "Quick Check — SafeSignal");
```
In TestNG, the first argument represents the **actual** runtime value returned by WebDriver, and the second argument represents the **expected** value.

### 19.2 Test Case Distribution

| Test Class | Scope Covered | Executed | Passed | Failed |
| --- | --- | :-: | :-: | :-: |
| `HomePageTest` | Homepage, 1930 Helpline, Nav, Hero Capture | 5 | 5 | 0 |
| `QuickCheckTest` | Quick Check Triage, Samples, Validation, Patterns | 9 | 9 | 0 |
| `AssistantTest` | AI Assistant, RAG Sources, Follow-up, Reset | 5 | 5 | 0 |
| `QuerySubmissionTest` | Query Form, Validation, Invalid/Valid File Upload | 4 | 4 | 0 |
| `QueryTrackingTest` | Anonymous Tracking Format, Invalid & Live Lookup | 5 | 5 | 0 |
| `HumanSupportTest` | Desk Availability, Queue Status, Validation | 2 | 2 | 0 |
| `PublicReportsTest` | Reports Archive, Search, Privacy, Homepage Sync | 6 | 3 | 3 |
| `QuizTest` | 6-Scenario Quiz, Feedback, Score & Restart | 3 | 3 | 0 |
| `AuthenticationTest` | User/Admin Login, Password Toggle, Reg Policy | 5 | 5 | 0 |
| `SecurityTest` | Admin/User Route Redirects, Session, CSRF, Links | 7 | 7 | 0 |
| `EndToEndTest` | Cross-Module User Journeys | 3 | 3 | 0 |
| **Total Suite** | **11 Test Classes (All Modules + E2E)** | **54** | **51** | **3** |

### 19.3 Pass Percentage
$$\text{Pass Percentage} = \left(\frac{\text{Passed Tests}}{\text{Total Executed Tests}}\right) \times 100 = \left(\frac{51}{54}\right) \times 100 = 94.44\%$$

*(All 3 failures occurred in `PublicReportsTest`—`TC-028`, `TC-029`, and `TC-043`—and reflect genuine, reproducible defects on the deployed SafeSignal website rather than test-script errors.)*

---

## 20. Concepts Demonstrated

| Concept | SafeSignal Implementation Example |
| --- | --- |
| **Text Handling** | `getText()` on hero headings, result cards, `.chat-bubble-body`, and `.flash-message`; `sendKeys()` into `#message`, `#chatMessage`, `#description`, and `#reference`. |
| **Button Handling** | Verifying `isDisplayed()` / `isEnabled()` on `#nextQuestion`, `#tryAgain`, `#chatSend`, and `.query-submit`. |
| **Checkbox, Select & File Input** | Verifying opt-in `consent` checkbox (`!isSelected()`), `Select` dropdown (`#category`, `#topic` 9 options), and `#proof_files` upload validation. |
| **Click Actions** | Clicking nav links, `.ss-sample-chip`, `#dismissEmergency`, `#menuToggle`, `.answer-option`, and `Read case →`. |
| **Keyboard & Form Input** | Entering form inputs, triggering HTML5 constraint validation, and clearing fields before typing. |
| **Browser Navigation** | `driver.get(target)` via `BaseTest.navigateTo()` with Render cold-start and `502` recovery. |
| **WebDriver Management** | ChromeDriver `159.0.8154.112` auto-resolved by Selenium Manager (`4.39.0`) with `pageLoadTimeout(120s)`. |
| **Window & External Link Handling** | `--start-maximized` Chrome window setup and verifying `target="_blank"` + `rel="noopener"` on `cybercrime.gov.in` and `cert-in.org.in`. |
| **Explicit Waits** | `WebDriverWait` (`20s` / `30s` / `120s`) with `ExpectedConditions` and custom lambdas (`!typing` bot bubble count). |
| **Assertions** | TestNG `Assert.assertEquals`, `assertTrue`, `assertFalse`, `assertNull`, `assertNotNull` across functional and security tests. |
| **TestNG Annotations** | `@BeforeMethod`, `@AfterMethod(alwaysRun = true)`, `@Test(priority = ...)`, `@Listeners(TestExecutionListener.class)`. |
| **DataProvider** | `@DataProvider` for 5 scam patterns, invalid tracking credentials, report search, invalid logins, and protected admin URLs. |
| **Page Object Model (POM)** | Current direct modular inheritance from `BaseTest`; proposed `BasePage` + per-module POM classes documented as future v2.0 extension. |
| **Screenshot Capture** | `((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE)` triggered automatically in `onTestFailure()` before browser teardown. |
| **TestNG Listeners** | `TestExecutionListener` implementing `ITestListener` + `ISuiteListener` for live console logs, summary, HTML report, and CSV export. |

---

## 21. Current Project Limitations

- **Confirmed Application Defects on Live Site:** Three `PublicReportsTest` cases (`TC-028`, `TC-029`, `TC-043`) fail due to broken `/reports/1` & `/reports/2` links (HTTP 404), empty `<p></p>` card summaries on `/`, and `/reports` showing empty despite `/` advertising 2 cases. Additionally, `/static/js/submit.js` lacks an `AbortController` when clicking `#chatReset` during an active `/api/chat` fetch.
- **Authenticated Admin & User Scope Untested:** Valid admin login and post-login `/my-queries` workflows were not executed because test credentials were unavailable and destructive/persistent writes were restricted.
- **Human Support Ticket Creation Omitted:** Valid submission on `/contact-human` was skipped to avoid polluting the live support queue.
- **Hosting Sensitivity:** Render's free tier introduces 30–60s cold-start interstitials and occasional `502 Bad Gateway` responses (one transient 502 occurred in an earlier test run prior to adding retry handling in `BaseTest`).
- **Single Browser Target & Local Maven PATH:** Currently targets Google Chrome only; standalone `mvn` was not on system `PATH` in the test environment (executed via Eclipse's Maven `3.9.16` `MavenCli`).
- **RAG Response Bounds:** SafeSignal's AI Assistant uses local guide matching and does not guarantee external LLM coverage; gibberish inputs correctly fall back to an out-of-scope notice.

---

## 22. Future Enhancements

- Refactor page locators out of `*Test.java` classes into the proposed **Page Object Model (`BasePage`, `HomePage`, `QuickCheckPage`, `AssistantPage`, etc.)**.
- Add cross-browser execution (`Chrome`, `Edge`, `Firefox`) via TestNG `@Parameters`.
- Add optional `-Dheadless=true` flag in `TestConfig` for automated CI/CD GitHub Actions runs while keeping headed mode default for demonstrations.
- Provision isolated staging admin and user test accounts to automate `/my-queries` and `/admin/dashboard` review workflows.
- Add an automated test for `#chatReset` cancellation once the `submit.js` `AbortController` fix is deployed.

---

## 23. Conclusion

The **SafeSignal Automated Web UI Testing** project delivers a clean, Eclipse-importable **Java 17 + Selenium WebDriver 4.39.0 + TestNG 7.11.0 + Maven** suite structured after `SeleniumMiniProject2025.pdf`. Executed visibly in Chrome against `https://safesignal-io18.onrender.com`, the suite completed **54 test executions** in **11m 32s** with **51 passes (94.44%)**, **0 skipped**, and **3 honest, screenshot-backed failures** exposing real defects in SafeSignal's Public Reports showcase, alongside full HTML, CSV, and Word test/bug documentation.

---

## 24. References

- **SafeSignal Live Application:** https://safesignal-io18.onrender.com
- **Oracle Java 17 Documentation:** https://docs.oracle.com/en/java/javase/17/
- **Selenium WebDriver Documentation:** https://www.selenium.dev/documentation/
- **TestNG 7 Documentation:** https://testng.org/
- **Apache Maven Documentation:** https://maven.apache.org/
- **Maven Surefire Plugin:** https://maven.apache.org/surefire/maven-surefire-plugin/
- **Flask Web Framework Documentation:** https://flask.palletsprojects.com/
- **Methodology Reference:** `SeleniumMiniProject2025.pdf` (Workspace Reference Document)
