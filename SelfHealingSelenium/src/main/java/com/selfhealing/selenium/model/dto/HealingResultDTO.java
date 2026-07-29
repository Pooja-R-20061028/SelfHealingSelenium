package com.selfhealing.selenium.model.dto;

import com.selfhealing.selenium.model.enums.LocatorType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealingResultDTO {
    private boolean healed;
    private String originalLocator;
    private String suggestedLocator;
    private LocatorType locatorType;
    private Double confidenceScore;
    private String reasoning;
    private String aiProvider;
    private String screenshotBefore;
    private String screenshotAfter;
    private long healingTimeMs;
}
