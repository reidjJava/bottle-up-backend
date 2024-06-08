package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.earn.EarnResponseResult;
import com.bottleup.backend.service.EarnService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "earn/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class EarnController {

    private final EarnService earnService;

    @GetMapping("/is_subscribed")
    public ResponseEntity<EarnResponseResult> isUserSubscribed(@RequestParam Long telegramId, @RequestParam String channelId) {
        return ResponseEntity.ok(earnService.isSubscribed(telegramId, channelId));
    }
}
