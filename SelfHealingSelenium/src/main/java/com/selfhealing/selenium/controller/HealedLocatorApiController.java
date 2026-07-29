package com.selfhealing.selenium.controller;

import com.selfhealing.selenium.model.entity.HealedLocator;
import com.selfhealing.selenium.repository.HealedLocatorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/healed-locators")
@RequiredArgsConstructor
public class HealedLocatorApiController {

    private final HealedLocatorRepository healedLocatorRepository;

    @GetMapping
    public ResponseEntity<List<HealedLocator>> getAllHealedLocators() {
        return ResponseEntity.ok(healedLocatorRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HealedLocator> getHealedLocatorById(@PathVariable Long id) {
        return healedLocatorRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
