package com.selfhealing.selenium.repository;

import com.selfhealing.selenium.model.entity.TestRun;
import com.selfhealing.selenium.model.enums.TestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRunRepository extends JpaRepository<TestRun, Long> {
    List<TestRun> findTop10ByOrderByStartTimeDesc();
    long countByStatus(TestStatus status);
}
