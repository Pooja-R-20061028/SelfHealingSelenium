package com.selfhealing.selenium.service;

import com.selfhealing.selenium.model.dto.DashboardStatsDTO;
import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.TestStatus;
import com.selfhealing.selenium.repository.HealedLocatorRepository;
import com.selfhealing.selenium.repository.TestResultRepository;
import com.selfhealing.selenium.repository.TestRunRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardService {

    private final TestRunRepository testRunRepository;
    private final TestResultRepository testResultRepository;
    private final HealedLocatorRepository healedLocatorRepository;

    public DashboardStatsDTO getDashboardStats() {
        long totalRuns = testRunRepository.count();
        long totalTests = testResultRepository.count();
        long totalPassed = testResultRepository.countByStatus(TestStatus.PASSED);
        long totalFailed = testResultRepository.countByStatus(TestStatus.FAILED);
        long totalHealed = testResultRepository.countByStatus(TestStatus.HEALED) + testResultRepository.countByHealingStatus(HealingStatus.SUCCESS);
        long successfulHeals = healedLocatorRepository.countByStatus(HealingStatus.SUCCESS);
        long totalHealAttempts = healedLocatorRepository.count();

        double passRate = (totalTests > 0) ? ((double) (totalPassed + totalHealed) / totalTests) * 100.0 : 100.0;
        double healSuccessRate = (totalHealAttempts > 0) ? ((double) successfulHeals / totalHealAttempts) * 100.0 : 100.0;

        Double avgHealTime = healedLocatorRepository.getAverageHealingDurationMs();
        double avgHealingTimeMs = (avgHealTime != null) ? avgHealTime : 0.0;

        List<TestRun> recentTestRuns = testRunRepository.findTop10ByOrderByStartTimeDesc();
        List<Map<String, Object>> recentRunsMap = new ArrayList<>();
        for (TestRun r : recentTestRuns) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", r.getId());
            map.put("runName", r.getRunName());
            map.put("suiteName", r.getSuiteName());
            map.put("status", r.getStatus().name());
            map.put("totalTests", r.getTotalTests());
            map.put("passedTests", r.getPassedTests());
            map.put("healedTests", r.getHealedTests());
            map.put("failedTests", r.getFailedTests());
            map.put("durationMs", r.getDurationMs());
            map.put("startTime", r.getStartTime() != null ? r.getStartTime().toString() : "");
            recentRunsMap.add(map);
        }

        List<HealedLocator> recentHeals = healedLocatorRepository.findTop20ByOrderByCreatedAtDesc();
        List<Map<String, Object>> trendData = new ArrayList<>();
        for (HealedLocator h : recentHeals) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", h.getId());
            map.put("page", h.getPageName());
            map.put("element", h.getElementName());
            map.put("confidence", h.getConfidenceScore());
            map.put("duration", h.getHealingDurationMs());
            map.put("provider", h.getAiProvider());
            trendData.add(map);
        }

        return DashboardStatsDTO.builder()
                .totalTestRuns(totalRuns)
                .totalTestsExecuted(totalTests)
                .totalPassed(totalPassed)
                .totalFailed(totalFailed)
                .totalHealed(totalHealed)
                .passRatePercentage(Math.round(passRate * 10.0) / 10.0)
                .healingSuccessRatePercentage(Math.round(healSuccessRate * 10.0) / 10.0)
                .avgHealingTimeMs(Math.round(avgHealingTimeMs * 10.0) / 10.0)
                .recentRuns(recentRunsMap)
                .healingTrendData(trendData)
                .build();
    }
}
