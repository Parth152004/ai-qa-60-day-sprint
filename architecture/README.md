# Cucumber + Selenium WebDriver + Java BDD Architecture

A minimal, runnable, interview-ready BDD test automation framework built with **Java 17**, **Cucumber-JVM 8.1.0**, **Selenium WebDriver 4.55.0**, **JUnit Platform Suite (6.1.3)**, **PicoContainer DI**, and **Maven Wrapper** (`mvnw` / `mvnw.cmd`).

> **Why this folder runs offline out of the box:** When `baseUrl=local` (the default), a tiny built-in JDK `HttpServer` (`LocalDemoApp`) serves a self-contained Login + Dashboard web app on `http://127.0.0.1:<random-port>`. You can override `baseUrl` with `-DbaseUrl=...` for another host serving the same `/index.html` and `/dashboard.html` contract (or adapt the Page Objects/features for your own app).

---

## 1. Architecture & Execution Flow

```mermaid
flowchart LR
    CLI["Maven Wrapper (mvnw.cmd test)"] --> Runner["RunCucumberTest (@Suite)"]
    Runner --> Features["Feature Files (.feature)"]
    Features --> Hooks["Hooks (@Before / @After)"]
    Features --> Steps["Step Definitions (LoginSteps / DashboardSteps)"]
    Hooks --> Config["ConfigManager (config.properties + -D overrides)"]
    Hooks --> LocalApp["LocalDemoApp (when baseUrl=local)"]
    Hooks --> Driver["DriverFactory (ThreadLocal<WebDriver>)"]
    Steps --> Context["TestContext (PicoContainer per scenario)"]
    Context --> Pages["Page Objects (LoginPage / DashboardPage extends BasePage)"]
    Pages --> Driver
    Driver --> Browser["Chrome / Edge / Firefox (Selenium Manager)"]
```

### Folder Structure & Single Responsibility

```text
architecture/
├── .mvn/wrapper/maven-wrapper.properties   # Pins Maven 3.9.16 for reproducible builds
├── mvnw / mvnw.cmd                         # Maven Wrapper (no global mvn install required)
├── pom.xml                                 # BOM-managed deps, Surefire, -Psingle & -Pparallel profiles
└── src/
    ├── main/java/com/qa/architecture/
    │   ├── config/ConfigManager.java       # Read-only config loader (-D flag > config.properties > default)
    │   ├── driver/DriverFactory.java       # ThreadLocal<WebDriver>, Selenium Manager, Chrome/Edge/Firefox
    │   └── pages/
    │       ├── BasePage.java               # Reusable WebDriverWait helpers (no Thread.sleep)
    │       ├── LoginPage.java              # By locators + actions (no assertions inside Page Objects)
    │       └── DashboardPage.java          # Search, Select dropdown filter, card list, logout
    └── test/
        ├── java/com/qa/architecture/
        │   ├── context/TestContext.java    # Per-scenario state injected by PicoContainer
        │   ├── hooks/Hooks.java            # @Before setup, @After failure screenshot + quitDriver()
        │   ├── runners/RunCucumberTest.java# JUnit Platform @Suite runner
        │   ├── steps/
        │   │   ├── LoginSteps.java         # Glue code + JUnit assertions for login.feature
        │   │   └── DashboardSteps.java     # Glue code + DataTable assertions for dashboard.feature
        │   └── support/LocalDemoApp.java   # Thread-safe JDK HttpServer for offline deterministic tests
        └── resources/
            ├── config.properties           # Default browser, headless, baseUrl, timeouts
            ├── junit-platform.properties   # Glue, reports, default sequential vs. parallel settings
            ├── demo-app/                   # index.html & dashboard.html (no external CDNs)
            └── features/
                ├── login.feature           # Background, @smoke, @regression, @negative, Scenario Outline
                └── dashboard.feature       # DataTable, dropdown filter, search, empty state, logout
```

**Design rules demonstrated (good interview talking points):**
- **Strict separation of layers:** Feature files describe *what* (business behavior), Step Definitions glue Gherkin and hold assertions, Page Objects describe *how* to interact with the UI using `By` locators.
- **No `PageFactory` / `@FindBy`:** Raw `By` locators are resolved freshly inside explicit waits, reducing `StaleElementReferenceException`.
- **No `Thread.sleep` and no mixed waits:** `implicitWait` is explicitly set to `Duration.ZERO`; all waits use `WebDriverWait`.
- **Zero static mutable scenario state:** `PicoContainer` creates a fresh `TestContext` per scenario, and `DriverFactory` isolates one `WebDriver` per thread via `ThreadLocal`.
- **Clean failure evidence:** `@After` captures a PNG screenshot with `TakesScreenshot` and attaches it to the Cucumber report **before** calling `driver.quit()` in a `finally` block.

---

## 2. Prerequisites

- **Java 17+** installed and `JAVA_HOME` configured (`java -version`). Cucumber-JVM 8 requires Java 17+.
- **Chrome**, **Edge**, or **Firefox** installed locally. **Selenium Manager** (built into Selenium 4) downloads the matching browser driver automatically the first time (network required once to cache the driver) — no manual `chromedriver.exe` setup or third-party `WebDriverManager` needed.
- **No global Maven needed** — run commands from inside `architecture/` using `.\mvnw.cmd` (Windows PowerShell) or `./mvnw` (macOS/Linux). First run downloads Maven 3.9.16 and dependencies into `%USERPROFILE%\.m2\repository`.

---

## 3. Run Commands Cheat Sheet

Run all commands from `c:\app_software\ai-qa-60-day-sprint\architecture`:

### Single (Sequential) vs. Parallel Execution

| Goal | PowerShell Command |
| :--- | :--- |
| **Default (single thread / sequential)** | `.\mvnw.cmd test` |
| **Explicit single-thread profile** | `.\mvnw.cmd test -Psingle` |
| **Parallel run (3 threads via profile)** | `.\mvnw.cmd test -Pparallel` |
| **Parallel run (custom thread count)** | `.\mvnw.cmd test -Pparallel -Dthreads=2` |
| **Parallel run (raw JUnit Platform flags, no profile)** | `.\mvnw.cmd test "-Dcucumber.execution.parallel.enabled=true" "-Dcucumber.execution.parallel.config.strategy=fixed" "-Dcucumber.execution.parallel.config.fixed.parallelism=3" "-Dcucumber.execution.parallel.config.fixed.max-pool-size=3"` |

> **PowerShell tip:** Always quote `-D` arguments that contain dots, spaces, `@`, or `=` when PowerShell might split them (for example `"-Dcucumber.filter.tags=@smoke and @login"`). Note that `config.properties` currently has `headless=false`, so parallel runs open visible windows unless you pass `-Dheadless=true`.

### Filtering (Tags, Single Feature, Single Scenario, Dry Run)

| Goal | PowerShell Command |
| :--- | :--- |
| **Run `@smoke` scenarios only** | `.\mvnw.cmd test "-Dcucumber.filter.tags=@smoke"` |
| **Run `@regression` excluding `@negative`** | `.\mvnw.cmd test "-Dcucumber.filter.tags=@regression and not @negative"` |
| **Run `@smoke` in parallel** | `.\mvnw.cmd test -Pparallel -Dthreads=2 "-Dcucumber.filter.tags=@smoke"` |
| **Run a single feature (via feature tag)** | `.\mvnw.cmd test "-Dcucumber.filter.tags=@login"` |
| **Run a single scenario by exact name** | `.\mvnw.cmd test "-Dcucumber.filter.name=Valid admin login opens the dashboard"` |
| **Dry run (check step mappings without launching browsers)** | `.\mvnw.cmd test "-Dcucumber.execution.dry-run=true"` |

> **Why feature tags instead of `-Dcucumber.features=...`?** With Cucumber-JVM 8 + JUnit Platform `@Suite`, passing `-Dcucumber.features=...` triggers a JUnit discovery warning and runs the matched scenario twice (once via `CucumberTestEngine` directly and once via `RunCucumberTest`). Use feature-level tags (`@login`, `@dashboard`) or `-Dcucumber.filter.name=...` instead.
>
> **Note on skipped counts:** Filtered runs still discover all 11 scenarios and report non-matching ones as `Skipped` (for example `@smoke` prints `Tests run: 11, Failures: 0, Errors: 0, Skipped: 8`); no browser is launched for skipped scenarios.

### Browser, Headless, and Target Environment

| Goal | PowerShell Command |
| :--- | :--- |
| **Run in Chrome (headed / visible browser)** | `.\mvnw.cmd test -Dbrowser=chrome -Dheadless=false` |
| **Run in Microsoft Edge (headless)** | `.\mvnw.cmd test -Dbrowser=edge -Dheadless=true` |
| **Run in Firefox (headless)** | `.\mvnw.cmd test -Dbrowser=firefox -Dheadless=true` |
| **Point to an external host (same DOM/routes)** | `.\mvnw.cmd test "-DbaseUrl=https://your-demo-host.example.com" "-Dcucumber.filter.tags=@smoke"` |
| **Clean build & full test run** | `.\mvnw.cmd clean test` |
| **Compile only (skip tests)** | `.\mvnw.cmd test-compile` |

### Generated Reports

After any test run, inspect:
- `target/cucumber-reports/cucumber.html` (human-readable report with embedded failure screenshots)
- `target/cucumber-reports/cucumber.json` (CI/Allure/report-portal ingestion)
- `target/cucumber-reports/cucumber.xml` (JUnit XML format for Jenkins/GitHub Actions)

To verify failure screenshot attachment, temporarily change an expected heading in `login.feature`, run `.\mvnw.cmd test "-Dcucumber.filter.name=Valid admin login opens the dashboard"`, and open `target/cucumber-reports/cucumber.html` — then restore the feature line.

---

## 4. How Parallel Execution Stays Thread-Safe

1. **Thread pool:** `-Pparallel` enables `cucumber.execution.parallel.enabled=true` with a `fixed` pool of `${threads}` workers inside the JUnit Platform engine.
2. **Per-scenario DI:** `cucumber-picocontainer` builds a separate `TestContext` for each scenario execution. No static fields hold page objects or user state.
3. **Isolated browser session:** `DriverFactory` stores `WebDriver` in `ThreadLocal<WebDriver>`. Every thread starts its own browser, uses only its own instance, and calls `DRIVER.remove()` inside `finally` after `driver.quit()` to prevent memory leaks.
4. **Thread-safe demo server:** `LocalDemoApp.getBaseUrl()` is `synchronized`, starts once per JVM on `127.0.0.1:0`, serves immutable classpath bytes via a 4-thread daemon pool, and stops only on JVM shutdown (never inside `@After`).
5. **Thread-safe reporting:** Cucumber-JVM's built-in `html`, `json`, and `junit` plugins consume synchronized events from the Cucumber message bus.

---

## 5. JUnit Platform vs. TestNG vs. JUnit 4 (Common Interview Topic)

In **Cucumber-JVM 8.0.0 (Sep 2026)**, both `cucumber-testng` and `cucumber-junit` (JUnit 4) were **deprecated for removal** in favor of `cucumber-junit-platform-engine` (used in this project). Still, interviewers often ask how TestNG parallel execution works on older suites:

| Runner | Status in Cucumber 8 | Parallel Configuration |
| :--- | :--- | :--- |
| **JUnit Platform Suite** (`cucumber-junit-platform-engine`) | **Recommended / Modern** | `junit-platform.properties`: `cucumber.execution.parallel.enabled=true` + `strategy=fixed/dynamic` |
| **TestNG** (`cucumber-testng`) | Deprecated for removal | Extend `AbstractTestNGCucumberTests`, override `@DataProvider(parallel = true) public Object[][] scenarios()`, set `data-provider-thread-count` in `testng.xml` or `-Ddataproviderthreadcount=3` |
| **JUnit 4** (`cucumber-junit`) | Deprecated for removal | `@RunWith(Cucumber.class)` + `@CucumberOptions(...)` + Surefire `<parallel>methods</parallel>` |

```java
// Classic TestNG parallel runner (for interview comparison — not used in this repo)
public class TestNGRunner extends AbstractTestNGCucumberTests {
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
```

---

## 6. Essential Selenium WebDriver Commands Reference

### Navigation & Window
```java
driver.get("https://example.com");        // Open URL and wait for load
driver.navigate().back();                 // Back, forward(), refresh(), to(url)
driver.getCurrentUrl();                   // Current URL
driver.getTitle();                        // Page <title>
driver.manage().window().maximize();      // Maximize browser window
driver.close();                           // Close current tab/window only
driver.quit();                            // Close ALL windows and end WebDriver session
```

### Locator Priority (Most Reliable -> Least Reliable)
1. `By.id("username")` — fastest and usually unique
2. `By.name("email")` — clean for form inputs
3. `By.cssSelector("button[type='submit']")` — readable and fast
4. `By.xpath("//button[text()='Sign In']")` — use when CSS cannot match text or traverse upward
5. Avoid brittle absolute XPaths like `/html/body/div[2]/div[1]/form/input`.

### Waits
```java
// Recommended: Explicit Wait (targeted condition per element/state)
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
wait.until(ExpectedConditions.elementToBeClickable(By.id("login-btn"))).click();
wait.until(ExpectedConditions.urlContains("dashboard.html"));

// FluentWait (custom polling interval + ignored exceptions)
Wait<WebDriver> fluent = new FluentWait<>(driver)
        .withTimeout(Duration.ofSeconds(15))
        .pollingEvery(Duration.ofMillis(500))
        .ignoring(NoSuchElementException.class);

// Avoid mixing implicitWait (> 0) with explicit WebDriverWait!
driver.manage().timeouts().implicitlyWait(Duration.ZERO);
```

### Common Element & Browser Interactions
```java
// Input & reading
element.clear();
element.sendKeys("admin");
String text = element.getText();
String value = element.getAttribute("value");
boolean shown = element.isDisplayed(); // isEnabled(), isSelected()

// Dropdown (<select>)
Select select = new Select(driver.findElement(By.id("category-select")));
select.selectByVisibleText("Browser"); // selectByValue(), selectByIndex(), getOptions()

// Alerts, Frames, and Windows/Tabs
Alert alert = driver.switchTo().alert();   // accept(), dismiss(), getText(), sendKeys()
driver.switchTo().frame("frameId");        // switchTo().defaultContent()
String mainTab = driver.getWindowHandle();
for (String handle : driver.getWindowHandles()) {
    if (!handle.equals(mainTab)) driver.switchTo().window(handle);
}

// Mouse/Keyboard Actions & JavaScript fallback
new Actions(driver).moveToElement(el).doubleClick().perform();
((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);

// Screenshot bytes (attach directly to Cucumber report)
byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
```

---

## 7. Quick Interview Q&A

1. **Difference between `driver.close()` and `driver.quit()`?**
   `close()` closes only the active tab/window; `quit()` closes all browser windows and terminates the WebDriver process/session. Always call `quit()` in `@After`.
2. **Why `ThreadLocal<WebDriver>`?**
   It binds one independent `WebDriver` instance per thread so parallel scenarios never interfere. Always call `ThreadLocal.remove()` in `finally` to prevent memory leaks.
3. **Why avoid mixing implicit and explicit waits?**
   Selenium polls with both, causing unpredictable combined timeouts (especially on negative checks like waiting for invisibility). Keep implicit wait at `Duration.ZERO` and use `WebDriverWait`.
4. **Why use PicoContainer (`TestContext`)?**
   Cucumber creates a new step class instance per scenario. PicoContainer injects the same per-scenario `TestContext` into `Hooks`, `LoginSteps`, and `DashboardSteps` so they share state without static variables.
5. **Difference between `Scenario` and `Scenario Outline`?**
   `Scenario` runs once with fixed inputs; `Scenario Outline` acts as a template executed once per row in `Examples:`.
6. **Difference between `Background` and `@Before` hook?**
   `Background` is Gherkin (business-visible preconditions repeated before every scenario in that feature). `@Before` is Java glue code (technical setup such as launching the browser).
7. **Hook execution order?**
   `@Before` runs lowest `order` first (`0 -> 1 -> 2`). `@After` runs highest `order` first (`2 -> 1 -> 0`) — LIFO teardown.
8. **How do you handle `StaleElementReferenceException`?**
   Store `By` locators (not cached `WebElement` references) and re-locate inside explicit waits after DOM re-renders.
9. **How do you pass runtime settings (browser, environment, headless) in CI/CD?**
   Read system properties (`-Dbrowser=edge -DbaseUrl=...`) with higher precedence than `config.properties`, as implemented in `ConfigManager`.
10. **What happens if a scenario fails mid-way?**
    Cucumber marks the scenario failed, skips remaining steps in that scenario, still runs `@After`, captures a PNG screenshot before `quit()`, attaches it to `cucumber.html`, and removes the `ThreadLocal` entry.

---

## 8. Demo App Credentials (for `baseUrl=local`)

- `admin` / `Admin@123` -> Welcome heading: `Welcome, Admin User`
- `tester` / `Qa@12345` -> Welcome heading: `Welcome, QA Engineer`
