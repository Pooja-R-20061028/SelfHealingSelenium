package com.selfhealing.selenium;

import com.selfhealing.selenium.config.AIConfig;
import com.selfhealing.selenium.model.dto.HealingResultDTO;
import com.selfhealing.selenium.model.enums.LocatorType;
import com.selfhealing.selenium.service.AIService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AIServiceTest {

    @Autowired
    private AIService aiService;

    @Test
    void testSmartHeuristicEngineHealing() {
        String failedLocator = "//input[@id='username-old-id']";
        String domSnippet = "<form><input type='text' name='user_identifier_v2' placeholder='Enter username'></form>";
        String targetAction = "Enter Username";

        HealingResultDTO result = aiService.requestHealedLocator(failedLocator, LocatorType.XPATH, domSnippet, targetAction);

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isHealed());
        Assertions.assertNotNull(result.getSuggestedLocator());
        Assertions.assertTrue(result.getConfidenceScore() > 0.5);
    }
}
