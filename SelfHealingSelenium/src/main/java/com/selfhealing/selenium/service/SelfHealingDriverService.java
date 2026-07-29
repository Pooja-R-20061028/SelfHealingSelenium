package com.selfhealing.selenium.service;

import com.selfhealing.selenium.config.SeleniumConfig;
import com.selfhealing.selenium.exception.HealingFailedException;
import com.selfhealing.selenium.model.dto.HealingResultDTO;
import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.LocatorType;
import com.selfhealing.selenium.repository.HealedLocatorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
@RequiredArgsConstructor
public class SelfHealingDriverService {

    private final SeleniumConfig seleniumConfig;
    private final AIService aiService;
    private final ScreenshotService screenshotService;
    private final HealedLocatorRepository healedLocatorRepository;

    public WebElement findElementWithSelfHealing(WebDriver driver, By primaryBy, String targetAction, String pageName) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            return shortWait.until(ExpectedConditions.presenceOfElementLocated(primaryBy));
        } catch (Exception primaryEx) {
            log.warn("Primary locator search failed for [{}] on page '{}'. Initiating AI Self-Healing Workflow...", primaryBy, pageName);
            return executeSelfHealingLoop(driver, primaryBy, targetAction, pageName, primaryEx);
        }
    }

    private WebElement executeSelfHealingLoop(WebDriver driver, By primaryBy, String targetAction, String pageName, Exception primaryEx) {
        String beforeScreenshot = screenshotService.captureScreenshot(driver, "before_heal_" + sanitizeName(pageName));
        String pageDom = captureDomContext(driver);
        
        String failedLocatorStr = primaryBy.toString();
        LocatorType originalType = extractLocatorType(primaryBy);

        int maxAttempts = seleniumConfig.getMaxHealingAttempts();
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            log.info("Attempt {}/{} to heal locator [{}] for action '{}'", attempt, maxAttempts, failedLocatorStr, targetAction);

            try {
                HealingResultDTO healingResult = aiService.requestHealedLocator(failedLocatorStr, originalType, pageDom, targetAction);
                
                if (healingResult != null && healingResult.isHealed() && healingResult.getSuggestedLocator() != null) {
                    By healedBy = buildByFromType(healingResult.getSuggestedLocator(), healingResult.getLocatorType());
                    
                    WebDriverWait healWait = new WebDriverWait(driver, Duration.ofSeconds(3));
                    WebElement healedElement = healWait.until(ExpectedConditions.presenceOfElementLocated(healedBy));
                    
                    String afterScreenshot = screenshotService.captureScreenshot(driver, "after_heal_" + sanitizeName(pageName));
                    
                    // Persist Healed Locator Record to Database
                    HealedLocator healedEntity = HealedLocator.builder()
                            .pageName(pageName)
                            .elementName(targetAction)
                            .originalLocator(failedLocatorStr)
                            .originalLocatorType(originalType)
                            .healedLocator(healingResult.getSuggestedLocator())
                            .healedLocatorType(healingResult.getLocatorType())
                            .confidenceScore(healingResult.getConfidenceScore())
                            .aiReasoning(healingResult.getReasoning())
                            .aiProvider(healingResult.getAiProvider())
                            .attemptCount(attempt)
                            .healingDurationMs(healingResult.getHealingTimeMs())
                            .status(HealingStatus.SUCCESS)
                            .screenshotBeforePath(beforeScreenshot)
                            .screenshotAfterPath(afterScreenshot)
                            .build();

                    healedLocatorRepository.save(healedEntity);
                    log.info("SUCCESS: Healed locator saved to DB! Original: [{}] -> Healed: [{}] (Confidence: {})",
                            failedLocatorStr, healingResult.getSuggestedLocator(), healingResult.getConfidenceScore());

                    return healedElement;
                }
            } catch (Exception healEx) {
                log.warn("Healing attempt {} failed: {}", attempt, healEx.getMessage());
            }
        }

        // Save failed healing record if max attempts exhausted
        HealedLocator failedEntity = HealedLocator.builder()
                .pageName(pageName)
                .elementName(targetAction)
                .originalLocator(failedLocatorStr)
                .originalLocatorType(originalType)
                .healedLocator("FAILED_TO_HEAL")
                .healedLocatorType(originalType)
                .confidenceScore(0.0)
                .aiReasoning("Exhausted all " + maxAttempts + " AI self-healing attempts.")
                .aiProvider("AI Engine")
                .attemptCount(maxAttempts)
                .status(HealingStatus.FAILED)
                .screenshotBeforePath(beforeScreenshot)
                .build();
        healedLocatorRepository.save(failedEntity);

        throw new HealingFailedException("Self-Healing failed to find element for '" + targetAction + "' after " + maxAttempts + " attempts. Root error: " + primaryEx.getMessage(), primaryEx);
    }

    public void safeClick(WebDriver driver, By by, String targetAction, String pageName) {
        WebElement element = findElementWithSelfHealing(driver, by, targetAction, pageName);
        element.click();
    }

    public void safeSendKeys(WebDriver driver, By by, String text, String targetAction, String pageName) {
        WebElement element = findElementWithSelfHealing(driver, by, targetAction, pageName);
        element.clear();
        element.sendKeys(text);
    }

    public void safeSelectDropdown(WebDriver driver, By by, String visibleText, String targetAction, String pageName) {
        WebElement element = findElementWithSelfHealing(driver, by, targetAction, pageName);
        Select select = new Select(element);
        select.selectByVisibleText(visibleText);
    }

    private String captureDomContext(WebDriver driver) {
        try {
            String pageSource = driver.getPageSource();
            if (pageSource != null && pageSource.length() > 6000) {
                return pageSource.substring(0, 6000) + "\n<!-- [DOM Truncated for AI efficiency] -->";
            }
            return pageSource;
        } catch (Exception e) {
            return "<html><body><p>DOM unavailable</p></body></html>";
        }
    }

    private LocatorType extractLocatorType(By by) {
        String str = by.toString();
        if (str.startsWith("By.xpath:")) return LocatorType.XPATH;
        if (str.startsWith("By.cssSelector:")) return LocatorType.CSS;
        if (str.startsWith("By.id:")) return LocatorType.ID;
        if (str.startsWith("By.name:")) return LocatorType.NAME;
        return LocatorType.XPATH;
    }

    private By buildByFromType(String locator, LocatorType type) {
        if (type == LocatorType.CSS || (!locator.startsWith("/") && !locator.startsWith("("))) {
            if (locator.startsWith("//") || locator.startsWith("xpath=")) {
                return By.xpath(locator.replace("xpath=", ""));
            }
            return By.xpath(locator);
        }
        return By.xpath(locator);
    }

    private String sanitizeName(String input) {
        return input == null ? "unknown" : input.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
}
