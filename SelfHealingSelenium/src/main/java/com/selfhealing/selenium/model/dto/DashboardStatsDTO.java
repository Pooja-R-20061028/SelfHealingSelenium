package com.selfhealing.selenium.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDTO {
    private long totalTestRuns;
    private long totalTestsExecuted;
    private long totalPassed;
    private long totalFailed;
    private long totalHealed;
    private double passRatePercentage;
    private double healingSuccessRatePercentage;
    private double avgHealingTimeMs;
    private List<Map<String, Object>> recentRuns;
    private List<Map<String, Object>> healingTrendData;
}
