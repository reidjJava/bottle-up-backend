package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.DailyReward;
import com.bottleup.backend.repositories.DailyRewardRepository;
import com.bottleup.backend.service.DailyRewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "daily-rewards/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class DailyRewardController {

    private final DailyRewardService dailyRewardService;

    private final DailyRewardRepository dailyRewardRepository;

    @PostMapping("/claim_reward")
    public Mono<UserInfo> claimDailyReward() {
        return dailyRewardService.claimDailyReward();
    }

    @GetMapping("/list")
    public Flux<DailyReward> list() {
        return dailyRewardRepository.findAll();
    }
}
