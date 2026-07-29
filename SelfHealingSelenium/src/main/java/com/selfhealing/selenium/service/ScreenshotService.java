package com.selfhealing.selenium.service;

import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@Slf4j
public class ScreenshotService {

    @Value("${app.screenshot.dir:uploads/screenshots}")
    private String screenshotDir;

    public String captureScreenshot(WebDriver driver, String prefix) {
        if (driver == null) {
            log.warn("Cannot capture screenshot: WebDriver instance is null");
            return null;
        }

        try {
            Path targetDir = Paths.get(screenshotDir).toAbsolutePath();
            if (!Files.exists(targetDir)) {
                Files.createDirectories(targetDir);
            }

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String filename = prefix + "_" + UUID.randomUUID().toString().substring(0, 8) + ".png";
            Path targetPath = targetDir.resolve(filename);

            Files.copy(srcFile.toPath(), targetPath);
            log.info("Screenshot saved successfully to {}", targetPath);

            return "/screenshots/" + filename;
        } catch (Exception e) {
            log.error("Failed to capture screenshot: {}", e.getMessage(), e);
            return null;
        }
    }
}
