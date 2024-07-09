package com.bottleup.backend.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Date;

@RestController
@RequestMapping(path = "time/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class TimeController {

    @GetMapping("/current")
    public ResponseEntity<Date> collectReward() {
        return ResponseEntity.ok(Date.from(Instant.now()));
    }
}