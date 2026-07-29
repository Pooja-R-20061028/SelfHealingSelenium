package com.selfhealing.selenium.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Getter
@Slf4j
public class SeleniumConfig {

    @Value("${selenium.headless:true}")
    private boolean headless;

    @Value("${selenium.max-healing-attempts:3}")
    private int maxHealingAttempts;

    @Value("${selenium.implicit-wait-seconds:5}")
    private int implicitWaitSeconds;

    @Value("${selenium.page-load-timeout-seconds:15}")
    private int pageLoadTimeoutSeconds;

    public WebDriver createWebDriver() {
        log.info("Initializing ChromeDriver (Headless: {})...", headless);
        
        try {
            WebDriverManager.chromedriver().setup();
        } catch (Exception e) {
            log.warn("WebDriverManager setup encountered issue, falling back to system binaries: {}", e.getMessage());
        }

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSeconds));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));
        driver.manage().window().maximize();
        
        return driver;
    }
}
