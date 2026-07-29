package com.selfhealing.selenium.repository;

import com.selfhealing.selenium.model.entity.TestResult;
import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.TestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<TestResult, Long> {
    List<TestResult> findByTestRunId(Long testRunId);
    long countByStatus(TestStatus status);
    long countByHealingStatus(HealingStatus status);
}
