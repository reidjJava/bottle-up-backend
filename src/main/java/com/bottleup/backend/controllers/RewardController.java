package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.RewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "reward/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class RewardController {

    private final RewardService rewardService;

    @PostMapping("/collect_reward")
    public Mono<UserInfo> collectReward() {
        System.out.println(123);
        return rewardService.collectReward();
    }
}
