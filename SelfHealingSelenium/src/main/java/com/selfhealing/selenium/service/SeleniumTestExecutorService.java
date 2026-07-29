package com.selfhealing.selenium.service;

import com.selfhealing.selenium.config.SeleniumConfig;
import com.selfhealing.selenium.model.dto.TestRunRequestDTO;
import com.selfhealing.selenium.model.entity.ExecutionLog;
import com.selfhealing.selenium.model.entity.TestResult;
import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.TestStatus;
import com.selfhealing.selenium.repository.ExecutionLogRepository;
import com.selfhealing.selenium.repository.TestResultRepository;
import com.selfhealing.selenium.repository.TestRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SeleniumTestExecutorService {

    private final SeleniumConfig seleniumConfig;
    private final SelfHealingDriverService selfHealingDriverService;
    private final ScreenshotService screenshotService;
    private final TestRunRepository testRunRepository;
    private final TestResultRepository testResultRepository;
    private final ExecutionLogRepository executionLogRepository;

    @Value("${server.port:8080}")
    private int serverPort;

    public TestRun executeTestSuite(TestRunRequestDTO request) {
        String baseUrl = "http://localhost:" + serverPort;
        long startTime = System.currentTimeMillis();

        TestRun testRun = TestRun.builder()
                .runName("Automated Test Execution " + System.currentTimeMillis())
                .suiteName(request.getSuiteName() != null ? request.getSuiteName() : "Self-Healing Core Suite")
                .status(TestStatus.RUNNING)
                .startTime(LocalDateTime.now())
                .build();

        testRun = testRunRepository.save(testRun);
        logExecution(testRun.getId(), "INFO", "Started Test Suite Run #" + testRun.getId() + " - " + testRun.getSuiteName());

        WebDriver driver = null;
        int passed = 0;
        int failed = 0;
        int healed = 0;

        try {
            driver = seleniumConfig.createWebDriver();

            boolean simulateBroken = request.isSimulateBrokenLocator();

            // Scenario 1: Standard Login Test
            TestResult r1 = runLoginScenario(driver, baseUrl, testRun, false);
            updateCounters(r1, passed, failed, healed);
            if (r1.getStatus() == TestStatus.PASSED) passed++;
            else if (r1.getStatus() == TestStatus.HEALED) healed++;
            else failed++;

            // Scenario 2: AI Self-Healing Broken Locator Test (Intentionally altered locator)
            if (simulateBroken || request.getTestNames() == null || request.getTestNames().contains("BrokenLocatorHealTest")) {
                TestResult r2 = runBrokenLocatorHealScenario(driver, baseUrl, testRun);
                if (r2.getStatus() == TestStatus.PASSED) passed++;
                else if (r2.getStatus() == TestStatus.HEALED) healed++;
                else failed++;
            }

            // Scenario 3: Target Dashboard Navigation & Search
            TestResult r3 = runDashboardNavigationScenario(driver, baseUrl, testRun);
            if (r3.getStatus() == TestStatus.PASSED) passed++;
            else if (r3.getStatus() == TestStatus.HEALED) healed++;
            else failed++;

            // Scenario 4: Profile & Form Controls Test
            TestResult r4 = runFormControlsScenario(driver, baseUrl, testRun);
            if (r4.getStatus() == TestStatus.PASSED) passed++;
            else if (r4.getStatus() == TestStatus.HEALED) healed++;
            else failed++;

            // Scenario 5: Logout Test
            TestResult r5 = runLogoutScenario(driver, baseUrl, testRun);
            if (r5.getStatus() == TestStatus.PASSED) passed++;
            else if (r5.getStatus() == TestStatus.HEALED) healed++;
            else failed++;

        } catch (Exception e) {
            log.error("Fatal exception during test suite execution: ", e);
            logExecution(testRun.getId(), "ERROR", "Fatal suite execution failure: " + e.getMessage());
        } finally {
            if (driver != null) {
                try {
                    driver.quit();
                } catch (Exception ignored) {}
            }
        }

        long endTime = System.currentTimeMillis();
        testRun.setEndTime(LocalDateTime.now());
        testRun.setDurationMs(endTime - startTime);
        testRun.setTotalTests(passed + failed + healed);
        testRun.setPassedTests(passed);
        testRun.setFailedTests(failed);
        testRun.setHealedTests(healed);
        testRun.setStatus((failed == 0) ? TestStatus.PASSED : TestStatus.FAILED);

        testRunRepository.save(testRun);
        logExecution(testRun.getId(), "INFO", "Completed Test Suite Run #" + testRun.getId() + ". Total: " + testRun.getTotalTests() + ", Passed: " + passed + ", Healed: " + healed + ", Failed: " + failed);

        return testRun;
    }

    private TestResult runLoginScenario(WebDriver driver, String baseUrl, TestRun testRun, boolean simulateBroken) {
        long start = System.currentTimeMillis();
        String targetUrl = baseUrl + "/demo/login";
        logExecution(testRun.getId(), "INFO", "Executing Standard Login Scenario -> " + targetUrl);

        try {
            driver.get(targetUrl);

            By userBy = simulateBroken ? By.id("invalid_username_field_v1") : By.id("username");
            By passBy = By.id("password");
            By submitBy = By.id("login-btn");

            selfHealingDriverService.safeSendKeys(driver, userBy, "admin@example.com", "Enter Username", "Login Page");
            selfHealingDriverService.safeSendKeys(driver, passBy, "Password123", "Enter Password", "Login Page");
            selfHealingDriverService.safeClick(driver, submitBy, "Click Login Button", "Login Page");

            String afterPic = screenshotService.captureScreenshot(driver, "login_pass");

            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Standard Login Flow")
                    .testCategory("Authentication")
                    .targetUrl(targetUrl)
                    .status(TestStatus.PASSED)
                    .healingStatus(HealingStatus.NOT_REQUIRED)
                    .healingAttempts(0)
                    .screenshotAfterPath(afterPic)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();

            return testResultRepository.save(result);
        } catch (Exception e) {
            String errPic = screenshotService.captureScreenshot(driver, "login_fail");
            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Standard Login Flow")
                    .testCategory("Authentication")
                    .targetUrl(targetUrl)
                    .status(TestStatus.FAILED)
                    .healingStatus(HealingStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .screenshotBeforePath(errPic)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        }
    }

    private TestResult runBrokenLocatorHealScenario(WebDriver driver, String baseUrl, TestRun testRun) {
        long start = System.currentTimeMillis();
        String targetUrl = baseUrl + "/demo/broken-login";
        logExecution(testRun.getId(), "WARN", "Executing Broken Locator AI Self-Healing Scenario -> " + targetUrl);

        try {
            driver.get(targetUrl);

            // Intentionally broken primary locators that do NOT exist on broken-login.html
            By brokenUserBy = By.id("username-old-id-2023");
            By brokenSubmitBy = By.xpath("//button[@id='old-submit-btn-legacy']");

            logExecution(testRun.getId(), "INFO", "Triggering element search with broken locator: " + brokenUserBy);
            selfHealingDriverService.safeSendKeys(driver, brokenUserBy, "admin@hackathon.ai", "Enter Username", "Broken Login Page");

            logExecution(testRun.getId(), "INFO", "Triggering button click with broken locator: " + brokenSubmitBy);
            selfHealingDriverService.safeClick(driver, brokenSubmitBy, "Click Submit Button", "Broken Login Page");

            String screenshotAfter = screenshotService.captureScreenshot(driver, "healed_login_success");
            logExecution(testRun.getId(), "INFO", "AI Self-Healing automatically repaired broken locators and completed login!");

            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("AI Self-Healing Broken Locator Test")
                    .testCategory("Self-Healing")
                    .targetUrl(targetUrl)
                    .status(TestStatus.HEALED)
                    .healingStatus(HealingStatus.SUCCESS)
                    .healingAttempts(1)
                    .screenshotAfterPath(screenshotAfter)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();

            return testResultRepository.save(result);
        } catch (Exception e) {
            logExecution(testRun.getId(), "ERROR", "Broken Locator Healing Scenario Failed: " + e.getMessage());
            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("AI Self-Healing Broken Locator Test")
                    .testCategory("Self-Healing")
                    .targetUrl(targetUrl)
                    .status(TestStatus.FAILED)
                    .healingStatus(HealingStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        }
    }

    private TestResult runDashboardNavigationScenario(WebDriver driver, String baseUrl, TestRun testRun) {
        long start = System.currentTimeMillis();
        String targetUrl = baseUrl + "/demo/dashboard";
        logExecution(testRun.getId(), "INFO", "Executing Dashboard Navigation & Search Test -> " + targetUrl);

        try {
            driver.get(targetUrl);
            selfHealingDriverService.safeSendKeys(driver, By.id("search-input-field"), "Production Metrics", "Search Table Filter", "Target Dashboard");
            selfHealingDriverService.safeClick(driver, By.id("search-btn"), "Click Search Button", "Target Dashboard");

            String screenshot = screenshotService.captureScreenshot(driver, "dashboard_nav");

            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Dashboard Search & Navigation Test")
                    .testCategory("Navigation")
                    .targetUrl(targetUrl)
                    .status(TestStatus.PASSED)
                    .healingStatus(HealingStatus.NOT_REQUIRED)
                    .screenshotAfterPath(screenshot)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        } catch (Exception e) {
            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Dashboard Search & Navigation Test")
                    .testCategory("Navigation")
                    .targetUrl(targetUrl)
                    .status(TestStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        }
    }

    private TestResult runFormControlsScenario(WebDriver driver, String baseUrl, TestRun testRun) {
        long start = System.currentTimeMillis();
        String targetUrl = baseUrl + "/demo/profile";
        logExecution(testRun.getId(), "INFO", "Executing Form Controls & Dropdown Selection Test -> " + targetUrl);

        try {
            driver.get(targetUrl);
            selfHealingDriverService.safeSendKeys(driver, By.id("full-name-input"), "Dr. Alex Vance", "Update Full Name", "Profile Page");
            selfHealingDriverService.safeSelectDropdown(driver, By.id("role-select-dropdown"), "Lead QA Automation Engineer", "Select Role", "Profile Page");
            selfHealingDriverService.safeClick(driver, By.id("save-profile-btn"), "Click Save Profile", "Profile Page");

            String screenshot = screenshotService.captureScreenshot(driver, "profile_form");

            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Profile Form & Dropdown Test")
                    .testCategory("Forms & Controls")
                    .targetUrl(targetUrl)
                    .status(TestStatus.PASSED)
                    .healingStatus(HealingStatus.NOT_REQUIRED)
                    .screenshotAfterPath(screenshot)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        } catch (Exception e) {
            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Profile Form & Dropdown Test")
                    .testCategory("Forms & Controls")
                    .targetUrl(targetUrl)
                    .status(TestStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        }
    }

    private TestResult runLogoutScenario(WebDriver driver, String baseUrl, TestRun testRun) {
        long start = System.currentTimeMillis();
        String targetUrl = baseUrl + "/demo/settings";
        logExecution(testRun.getId(), "INFO", "Executing Settings & Logout Verification Test -> " + targetUrl);

        try {
            driver.get(targetUrl);
            selfHealingDriverService.safeClick(driver, By.id("logout-btn"), "Click Logout Button", "Settings Page");

            String screenshot = screenshotService.captureScreenshot(driver, "logout_complete");

            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Logout Flow Verification")
                    .testCategory("Authentication")
                    .targetUrl(targetUrl)
                    .status(TestStatus.PASSED)
                    .healingStatus(HealingStatus.NOT_REQUIRED)
                    .screenshotAfterPath(screenshot)
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        } catch (Exception e) {
            TestResult result = TestResult.builder()
                    .testRun(testRun)
                    .testName("Logout Flow Verification")
                    .testCategory("Authentication")
                    .targetUrl(targetUrl)
                    .status(TestStatus.FAILED)
                    .errorMessage(e.getMessage())
                    .executionTime(LocalDateTime.now())
                    .durationMs(System.currentTimeMillis() - start)
                    .build();
            return testResultRepository.save(result);
        }
    }

    private void updateCounters(TestResult r, int passed, int failed, int healed) {
        if (r.getStatus() == TestStatus.PASSED) passed++;
        else if (r.getStatus() == TestStatus.HEALED) healed++;
        else failed++;
    }

    private void logExecution(Long runId, String level, String message) {
        log.info("[Run #{}] [{}] {}", runId, level, message);
        ExecutionLog execLog = ExecutionLog.builder()
                .testRunId(runId)
                .logLevel(level)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        executionLogRepository.save(execLog);
    }
}
