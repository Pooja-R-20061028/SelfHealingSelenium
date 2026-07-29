package com.selfhealing.selenium.model.entity;

import com.selfhealing.selenium.model.enums.HealingStatus;
import com.selfhealing.selenium.model.enums.LocatorType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "healed_locators")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HealedLocator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String pageName;

    @Column(nullable = false)
    private String elementName;

    @Column(nullable = false, length = 1000)
    private String originalLocator;

    @Enumerated(EnumType.STRING)
    private LocatorType originalLocatorType;

    @Column(nullable = false, length = 1000)
    private String healedLocator;

    @Enumerated(EnumType.STRING)
    private LocatorType healedLocatorType;

    private Double confidenceScore;

    @Column(length = 2000)
    private String aiReasoning;

    private String aiProvider;

    private int attemptCount;

    private Long healingDurationMs;

    @Enumerated(EnumType.STRING)
    private HealingStatus status;

    private String screenshotBeforePath;
    private String screenshotAfterPath;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
