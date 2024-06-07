package com.bottleup.backend.controllers;

import com.bottleup.backend.service.MetricsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/actuator/monitoring", produces = MediaType.TEXT_PLAIN_VALUE)
@RequiredArgsConstructor
public class ActuatorMonitoringController {

    private final MetricsService metricsService;

    @GetMapping("/metrics")
    public ResponseEntity<String> metrics() {
        return ResponseEntity.ok(metricsService.collectMetrics());
    }

}
