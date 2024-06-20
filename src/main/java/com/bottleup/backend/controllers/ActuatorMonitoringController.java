package com.bottleup.backend.controllers;

import com.bottleup.backend.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/actuator/monitoring", produces = MediaType.TEXT_PLAIN_VALUE)
@RequiredArgsConstructor
public class ActuatorMonitoringController {

    private final MetricsService metricsService;

    @GetMapping("/metrics")
    public Mono<String> metrics() {
        return metricsService.collectMetrics();
    }
}
