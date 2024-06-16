package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.UpgradeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "upgrade/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UpgradeController {

    private final UpgradeService upgradeService;

    @PostMapping("/upgrade")
    public Mono<UserInfo> activateNextUpgrade() {
        return upgradeService.upgradeToNextLevel();
    }
}
