package com.selfhealing.selenium.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRunRequestDTO {
    private String suiteName;
    private List<String> testNames;
    private boolean simulateBrokenLocator;
    private String customAiProvider; // OPENAI, GEMINI, HEURISTIC
}
