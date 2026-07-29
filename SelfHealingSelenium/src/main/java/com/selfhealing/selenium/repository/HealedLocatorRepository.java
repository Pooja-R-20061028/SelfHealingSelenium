package com.selfhealing.selenium.repository;

import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.model.enums.HealingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HealedLocatorRepository extends JpaRepository<HealedLocator, Long> {
    List<HealedLocator> findTop20ByOrderByCreatedAtDesc();
    long countByStatus(HealingStatus status);

    @Query("SELECT AVG(h.healingDurationMs) FROM HealedLocator h WHERE h.status = 'SUCCESS'")
    Double getAverageHealingDurationMs();

    List<HealedLocator> findByPageNameAndOriginalLocator(String pageName, String originalLocator);
}
