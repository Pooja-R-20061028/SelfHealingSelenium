package com.selfhealing.selenium.controller;

import com.selfhealing.selenium.model.dto.DashboardStatsDTO;
import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.repository.HealedLocatorRepository;
import com.selfhealing.selenium.repository.TestResultRepository;
import com.selfhealing.selenium.repository.TestRunRepository;
import com.selfhealing.selenium.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class WebDashboardController {

    private final DashboardService dashboardService;
    private final TestRunRepository testRunRepository;
    private final TestResultRepository testResultRepository;
    private final HealedLocatorRepository healedLocatorRepository;

    @GetMapping({"/", "/dashboard"})
    public String viewDashboard(Model model) {
        DashboardStatsDTO stats = dashboardService.getDashboardStats();
        List<HealedLocator> recentHeals = healedLocatorRepository.findTop20ByOrderByCreatedAtDesc();
        List<TestRun> recentRuns = testRunRepository.findTop10ByOrderByStartTimeDesc();

        model.addAttribute("stats", stats);
        model.addAttribute("recentHeals", recentHeals);
        model.addAttribute("recentRuns", recentRuns);
        return "dashboard";
    }

    @GetMapping("/tests")
    public String viewTests(Model model) {
        List<TestRun> runs = testRunRepository.findAll();
        model.addAttribute("testRuns", runs);
        return "tests";
    }

    @GetMapping("/healed-locators")
    public String viewHealedLocators(Model model) {
        List<HealedLocator> healedList = healedLocatorRepository.findAll();
        model.addAttribute("healedLocators", healedList);
        return "healed-locators";
    }

    @GetMapping("/reports")
    public String viewReports(Model model) {
        List<TestRun> runs = testRunRepository.findAll();
        model.addAttribute("testRuns", runs);
        return "reports";
    }
}
