package com.selfhealing.selenium.controller;

import com.selfhealing.selenium.model.entity.ExecutionLog;
import com.selfhealing.selenium.repository.ExecutionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
public class LiveLogStreamController {

    private final ExecutionLogRepository executionLogRepository;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLiveLogs() {
        SseEmitter emitter = new SseEmitter(180_000L); // 3 minutes timeout

        Thread thread = new Thread(() -> {
            try {
                List<ExecutionLog> logs = executionLogRepository.findTop50ByOrderByTimestampDesc();
                emitter.send(logs);
                emitter.complete();
            } catch (IOException e) {
                emitter.completeWithError(e);
            }
        });
        thread.start();

        return emitter;
    }

    @GetMapping("/recent")
    public List<ExecutionLog> getRecentLogs() {
        return executionLogRepository.findTop50ByOrderByTimestampDesc();
    }
}
