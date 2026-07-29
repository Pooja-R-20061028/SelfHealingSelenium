package com.selfhealing.selenium.repository;

import com.selfhealing.selenium.model.entity.ExecutionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExecutionLogRepository extends JpaRepository<ExecutionLog, Long> {
    List<ExecutionLog> findTop50ByOrderByTimestampDesc();
    List<ExecutionLog> findByTestRunIdOrderByTimestampAsc(Long testRunId);
}
