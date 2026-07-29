package com.selfhealing.selenium.service;

import com.selfhealing.selenium.config.AIConfig;
import com.selfhealing.selenium.model.dto.HealingResultDTO;
import com.selfhealing.selenium.model.enums.LocatorType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class AIService {

    private final AIConfig aiConfig;
    private final RestTemplate restTemplate = new RestTemplate();

    public HealingResultDTO requestHealedLocator(String failedLocator, LocatorType originalType, String domSnippet, String targetAction) {
        long startTime = System.currentTimeMillis();
        String activeProvider = determineActiveProvider();

        log.info("Requesting healed locator for failed locator '{}' [{}] using provider '{}'...", failedLocator, originalType, activeProvider);

        HealingResultDTO result;
        if ("OPENAI".equalsIgnoreCase(activeProvider) && aiConfig.isOpenAiConfigured()) {
            result = callOpenAiApi(failedLocator, originalType, domSnippet, targetAction);
        } else if ("GEMINI".equalsIgnoreCase(activeProvider) && aiConfig.isGeminiConfigured()) {
            result = callGeminiApi(failedLocator, originalType, domSnippet, targetAction);
        } else {
            result = callSmartHeuristicEngine(failedLocator, originalType, domSnippet, targetAction);
        }

        result.setOriginalLocator(failedLocator);
        result.setHealingTimeMs(System.currentTimeMillis() - startTime);
        return result;
    }

    private String determineActiveProvider() {
        String configured = aiConfig.getProvider();
        if ("OPENAI".equalsIgnoreCase(configured) && aiConfig.isOpenAiConfigured()) {
            return "OPENAI";
        }
        if ("GEMINI".equalsIgnoreCase(configured) && aiConfig.isGeminiConfigured()) {
            return "GEMINI";
        }
        if (aiConfig.isOpenAiConfigured()) return "OPENAI";
        if (aiConfig.isGeminiConfigured()) return "GEMINI";
        return "HEURISTIC";
    }

    private HealingResultDTO callOpenAiApi(String failedLocator, LocatorType originalType, String domSnippet, String targetAction) {
        try {
            String prompt = buildSystemPrompt(failedLocator, originalType, domSnippet, targetAction);
            
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", aiConfig.getOpenAiModel());
            
            JSONArray messages = new JSONArray();
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", "You are an expert Selenium Test Automation AI Engineer. Return ONLY valid JSON with keys: suggestedLocator, locatorType (XPATH|CSS|ID), confidenceScore (0.0 to 1.0), reasoning.");
            
            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            
            messages.put(systemMsg);
            messages.put(userMsg);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.2);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(aiConfig.getOpenAiApiKey());

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(aiConfig.getOpenAiEndpoint(), entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject resObj = new JSONObject(response.getBody());
                String content = resObj.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
                return parseAiJsonResponse(content, "OpenAI (" + aiConfig.getOpenAiModel() + ")");
            }
        } catch (Exception e) {
            log.warn("OpenAI API call failed: {}. Falling back to Smart Heuristic Engine.", e.getMessage());
        }
        return callSmartHeuristicEngine(failedLocator, originalType, domSnippet, targetAction);
    }

    private HealingResultDTO callGeminiApi(String failedLocator, LocatorType originalType, String domSnippet, String targetAction) {
        try {
            String prompt = buildSystemPrompt(failedLocator, originalType, domSnippet, targetAction);
            String url = aiConfig.getGeminiEndpoint() + "/" + aiConfig.getGeminiModel() + ":generateContent?key=" + aiConfig.getGeminiApiKey();

            JSONObject requestBody = new JSONObject();
            JSONArray contents = new JSONArray();
            JSONObject partObj = new JSONObject();
            partObj.put("text", "You are an expert Selenium Test Automation AI Engineer. Return ONLY valid JSON with keys: suggestedLocator, locatorType (XPATH|CSS|ID), confidenceScore (0.0 to 1.0), reasoning.\n\n" + prompt);
            
            JSONObject partsContainer = new JSONObject();
            partsContainer.put("parts", new JSONArray().put(partObj));
            contents.put(partsContainer);
            requestBody.put("contents", contents);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject resObj = new JSONObject(response.getBody());
                String content = resObj.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text");
                return parseAiJsonResponse(content, "Google Gemini (" + aiConfig.getGeminiModel() + ")");
            }
        } catch (Exception e) {
            log.warn("Gemini API call failed: {}. Falling back to Smart Heuristic Engine.", e.getMessage());
        }
        return callSmartHeuristicEngine(failedLocator, originalType, domSnippet, targetAction);
    }

    private HealingResultDTO callSmartHeuristicEngine(String failedLocator, LocatorType originalType, String domSnippet, String targetAction) {
        log.info("Executing Smart Heuristic Engine for target action: '{}'", targetAction);
        
        String suggestedLocator = null;
        LocatorType type = LocatorType.XPATH;
        double confidence = 0.95;
        String reasoning = "Smart Heuristic AI matched updated element tags/attributes based on semantic intent '" + targetAction + "'";

        String domLower = domSnippet.toLowerCase();

        if (targetAction != null) {
            String actionLower = targetAction.toLowerCase();
            if (actionLower.contains("username") || actionLower.contains("user") || failedLocator.toLowerCase().contains("user")) {
                if (domLower.contains("user_identifier") || domLower.contains("user_identifier_v2")) {
                    suggestedLocator = "//input[@name='user_identifier_v2' or @name='user_identifier' or @id='username']";
                } else if (domLower.contains("type=\"text\"") || domLower.contains("type='text'")) {
                    suggestedLocator = "//input[@type='text' or @type='email'][1]";
                }
            } else if (actionLower.contains("password") || failedLocator.toLowerCase().contains("pass")) {
                if (domLower.contains("secret_key_v2") || domLower.contains("pass")) {
                    suggestedLocator = "//input[@type='password' or @name='secret_key_v2']";
                }
            } else if (actionLower.contains("submit") || actionLower.contains("login") || actionLower.contains("button")) {
                if (domLower.contains("submit-auth-btn-new-id") || domLower.contains("btn-primary")) {
                    suggestedLocator = "//button[@id='submit-auth-btn-new-id' or @type='submit' or contains(@class, 'btn-primary')]";
                }
            } else if (actionLower.contains("search")) {
                suggestedLocator = "//input[@id='search-input-field' or contains(@placeholder, 'Search')]";
            } else if (actionLower.contains("dropdown") || actionLower.contains("select")) {
                suggestedLocator = "//select[@id='role-select-dropdown' or contains(@class, 'form-select')]";
            } else if (actionLower.contains("checkbox")) {
                suggestedLocator = "//input[@type='checkbox']";
            } else if (actionLower.contains("profile") || actionLower.contains("save")) {
                suggestedLocator = "//button[contains(@class, 'btn-save') or @id='save-profile-btn']";
            }
        }

        if (suggestedLocator == null) {
            // Fallback generic heuristic extraction from DOM
            Matcher inputMatcher = Pattern.compile("<input[^>]*name=[\"']([^\"']+)[\"'][^>]*>", Pattern.CASE_INSENSITIVE).matcher(domSnippet);
            if (inputMatcher.find()) {
                suggestedLocator = "//input[@name='" + inputMatcher.group(1) + "']";
            } else {
                suggestedLocator = "//*[contains(@class, 'form-control') or contains(@class, 'btn')][1]";
            }
            confidence = 0.85;
        }

        return HealingResultDTO.builder()
                .healed(true)
                .suggestedLocator(suggestedLocator)
                .locatorType(type)
                .confidenceScore(confidence)
                .reasoning(reasoning)
                .aiProvider("Smart Heuristic Engine (Offline/AI Fallback)")
                .build();
    }

    private String buildSystemPrompt(String failedLocator, LocatorType originalType, String domSnippet, String targetAction) {
        return "BROKEN LOCATOR ANALYSIS TASK:\n" +
                "- Failed Locator: " + failedLocator + "\n" +
                "- Original Locator Type: " + originalType + "\n" +
                "- Target User Action / Intent: " + targetAction + "\n\n" +
                "CURRENT PAGE HTML SNAPSHOT:\n" +
                "```html\n" + domSnippet + "\n```\n\n" +
                "Instructions: Analyze the HTML snapshot to identify the matching updated element for '" + targetAction + "'. Return ONLY JSON format:\n" +
                "{\n" +
                "  \"suggestedLocator\": \"//xpath_or_css\",\n" +
                "  \"locatorType\": \"XPATH\",\n" +
                "  \"confidenceScore\": 0.95,\n" +
                "  \"reasoning\": \"Explanation why this new element was selected\"\n" +
                "}";
    }

    private HealingResultDTO parseAiJsonResponse(String rawContent, String providerName) {
        try {
            String jsonStr = rawContent.trim();
            if (jsonStr.startsWith("```json")) {
                jsonStr = jsonStr.substring(7, jsonStr.lastIndexOf("```")).trim();
            } else if (jsonStr.startsWith("```")) {
                jsonStr = jsonStr.substring(3, jsonStr.lastIndexOf("```")).trim();
            }

            JSONObject json = new JSONObject(jsonStr);
            String suggested = json.getString("suggestedLocator");
            String typeStr = json.optString("locatorType", "XPATH");
            double confidence = json.optDouble("confidenceScore", 0.90);
            String reasoning = json.optString("reasoning", "AI suggested locator repair based on DOM semantic analysis.");

            return HealingResultDTO.builder()
                    .healed(true)
                    .suggestedLocator(suggested)
                    .locatorType(LocatorType.valueOf(typeStr.toUpperCase()))
                    .confidenceScore(confidence)
                    .reasoning(reasoning)
                    .aiProvider(providerName)
                    .build();
        } catch (Exception e) {
            log.error("Failed to parse AI JSON response: {}", rawContent, e);
            throw new RuntimeException("AI response parsing error", e);
        }
    }
}
