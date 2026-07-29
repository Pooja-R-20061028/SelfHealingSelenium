package com.selfhealing.selenium.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.TestStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_run_id")
    @JsonIgnore
    private TestRun testRun;

    @Column(nullable = false)
    private String testName;

    private String testCategory;

    @Column(length = 1000)
    private String targetUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestStatus status;

    @Enumerated(EnumType.STRING)
    private HealingStatus healingStatus;

    private int healingAttempts;

    @Column(length = 2000)
    private String errorMessage;

    private String screenshotBeforePath;
    private String screenshotAfterPath;

    private LocalDateTime executionTime;
    private Long durationMs;
}
