package com.selfhealing.selenium.controller;

import com.selfhealing.selenium.model.dto.TestRunRequestDTO;
import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.repository.TestRunRepository;
import com.selfhealing.selenium.service.SeleniumTestExecutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tests")
@RequiredArgsConstructor
public class TestExecutionApiController {

    private final SeleniumTestExecutorService testExecutorService;
    private final TestRunRepository testRunRepository;

    @PostMapping("/run")
    public ResponseEntity<TestRun> runSingleSuite(@RequestBody(required = false) TestRunRequestDTO request) {
        if (request == null) {
            request = TestRunRequestDTO.builder()
                    .suiteName("Standard API Triggered Suite")
                    .simulateBrokenLocator(true)
                    .build();
        }
        TestRun run = testExecutorService.executeTestSuite(request);
        return ResponseEntity.ok(run);
    }

    @PostMapping("/run-broken-locator-demo")
    public ResponseEntity<TestRun> runBrokenLocatorDemo() {
        TestRunRequestDTO request = TestRunRequestDTO.builder()
                .suiteName("AI Self-Healing Demo Suite")
                .testNames(Collections.singletonList("BrokenLocatorHealTest"))
                .simulateBrokenLocator(true)
                .build();
        TestRun run = testExecutorService.executeTestSuite(request);
        return ResponseEntity.ok(run);
    }

    @GetMapping("/runs")
    public ResponseEntity<List<TestRun>> getAllRuns() {
        return ResponseEntity.ok(testRunRepository.findAll());
    }

    @GetMapping("/status/{runId}")
    public ResponseEntity<TestRun> getRunStatus(@PathVariable Long runId) {
        return testRunRepository.findById(runId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
