package com.selfhealing.selenium.model.dto;

import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.TestStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResultDTO {
    private Long id;
    private Long testRunId;
    private String testName;
    private String testCategory;
    private String targetUrl;
    private TestStatus status;
    private HealingStatus healingStatus;
    private int healingAttempts;
    private String errorMessage;
    private String screenshotBeforePath;
    private String screenshotAfterPath;
    private LocalDateTime executionTime;
    private Long durationMs;
}
