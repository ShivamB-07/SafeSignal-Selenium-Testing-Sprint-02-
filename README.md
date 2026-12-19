# SafeSignal Automated Testing Suite (Java, Selenium, TestNG & Maven)

Complete QA Automation project for the deployed **SafeSignal — Community Cyber Safety Helpdesk** web application (`https://safesignal-io18.onrender.com/`), structured following the Java + Selenium + TestNG + Maven POM/TestNG suite methodology (`SeleniumMiniProject2025.pdf`).

## Technologies Used

- **Java 17** (`maven.compiler.source` / `target`: `17`)
- **Selenium WebDriver 4.39.0** (with Selenium Manager automatic ChromeDriver management)
- **TestNG 7.11.0** (`@BeforeMethod`, `@AfterMethod`, `@Test`, `@DataProvider`, `@Listeners`)
- **Maven** (`maven-compiler-plugin` 3.15.0, `maven-surefire-plugin` 3.5.4)
- **Google Chrome** (visible / headed execution mode)

## Project Structure

```text
SafeSignal-Selenium-Testing/
├── pom.xml
├── testng.xml
├── README.md
├── SafeSignal_Documentation/                     # Academic project documentation (Markdown + PDF)
│   ├── PROJECT_DOCUMENTATION.md
│   └── SafeSignal_Project_Documentation_Shivam_Bhatt.pdf
├── SafeSignal_Test_Reports/                      # QA deliverables (Test Report, Bug Report, Sprint 2 Excel)
│   ├── SafeSignal-Software-Test-Report.docx
│   ├── SafeSignal-Bug-Report.docx
│   └── Sprint-02.xlsx
├── screenshots/                                  # Automatic PNG screenshots captured on test failures
├── reports/                                      # Generated HTML execution report & CSV test register
└── src/test/
    ├── java/com/safesignal/tests/
    │   ├── BaseTest.java                         # Chrome setup, explicit waits, Render cold-start wait, pauses
    │   ├── TestConfig.java                       # Config loader with system property & env overrides
    │   ├── TestMeta.java                         # Test case metadata annotation (ID, module, steps, expected)
    │   ├── TestExecutionListener.java            # Live console logs, summary, screenshots, HTML/CSV reports
    │   ├── HomePageTest.java                     # Homepage, 1930 helpline, nav links, hero capture (TC-001..TC-005)
    │   ├── QuickCheckTest.java                   # Local scam triage, samples, validation, patterns (TC-006..TC-010)
    │   ├── AssistantTest.java                    # RAG AI Assistant, OTP/courier/follow-up, sources (TC-011..TC-015)
    │   ├── QuerySubmissionTest.java              # Query form, validation, invalid/valid proof upload (TC-016..TC-019)
    │   ├── QueryTrackingTest.java                # Anonymous tracking validation & live retrieval (TC-020..TC-023)
    │   ├── HumanSupportTest.java                 # Desk availability/queue & support form validation (TC-024..TC-025)
    │   ├── PublicReportsTest.java                # Public reports search, privacy & homepage consistency (TC-026..TC-029)
    │   ├── QuizTest.java                         # 6-scenario quiz flow, feedback, score & restart (TC-030..TC-032)
    │   ├── AuthenticationTest.java               # User & admin login UI, password toggle, validation (TC-033..TC-036)
    │   ├── SecurityTest.java                     # Unauth route redirects, session checks, CSRF, rel=noopener (TC-037..TC-039)
    │   └── EndToEndTest.java                     # Multi-module E2E user journeys (TC-040..TC-042)
    └── resources/
        ├── config.properties
        └── testdata/
            ├── sample_proof.png
            └── invalid_proof.txt
```

## Importing into Eclipse

1. Open Eclipse IDE (with **TestNG for Eclipse** plugin and **m2e** Maven support).
2. Click **File → Import → Maven → Existing Maven Projects**.
3. Browse to the `SafeSignal-Selenium-Testing` root directory containing `pom.xml`.
4. Ensure `pom.xml` is checked and click **Finish**.
5. Right-click the imported project → **Maven → Update Project...** (`Alt+F5`).

## Running the Tests (Visible Chrome Execution)

### Option 1: Run from Eclipse via TestNG
1. Right-click `testng.xml` in Project Explorer.
2. Select **Run As → TestNG Suite**.
3. Watch Chrome execute tests live and monitor `[STARTED]`, `[PASS]`, `[FAIL]` output and the final `SAFESIGNAL TEST SUMMARY` in the Eclipse Console.

### Option 2: Run via Maven CLI
```bash
mvn clean test
```

## Configuring Visible Observation Pauses

Chrome always runs in normal visible (headed) mode. To adjust observation pauses without editing Java code, edit `src/test/resources/config.properties` or pass Maven/JVM flags:

- `DEMO_DELAY_SECONDS` (default `1.2`): pause after major actions (navigation, clicks, submissions).
- `POST_TEST_DELAY_SECONDS` (default `1.5`): pause before closing Chrome after each test completes.
- `KEEP_BROWSER_OPEN` (default `false`): when `true`, extends post-test viewing pause to at least `5.0` seconds before teardown.

Example:
```bash
mvn clean test -DDEMO_DELAY_SECONDS=2.0 -DPOST_TEST_DELAY_SECONDS=2.5
```

## Reports and Failure Evidence

- **Console Summary**: Printed automatically at suite completion (`Total Tests`, `Passed`, `Failed`, `Skipped`, duration, and per-case results).
- **HTML Report**: `reports/SafeSignal_Execution_Report.html`
- **Test Case Register CSV**: `reports/SafeSignal_Test_Case_Register.csv`
- **Failure Screenshots**: `screenshots/<TC-ID>_<method>_<timestamp>.png`
- **TestNG Native Reports**: `target/surefire-reports/` (or `test-output/` when launched from Eclipse)
- **Deliverable QA Reports (`SafeSignal_Test_Reports/`)**: `SafeSignal-Software-Test-Report.docx`, `SafeSignal-Bug-Report.docx`, and `Sprint-02.xlsx`
- **Project Documentation (`SafeSignal_Documentation/`)**: `SafeSignal_Project_Documentation_Shivam_Bhatt.pdf` and `PROJECT_DOCUMENTATION.md`
