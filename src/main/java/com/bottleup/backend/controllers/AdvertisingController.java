package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.AdvertisingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(path = "/advertising/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class AdvertisingController {

    private final AdvertisingService advertisingService;

    @PostMapping("/reward")
    public Mono<UserInfo> assignReward(@RequestBody TaskDto taskDto) {
        return advertisingService.assignReward(taskDto);
    }

    @PostMapping("/check")
    public Mono<Boolean> checkAssignReward(@RequestBody TaskDto taskDto) {
        return advertisingService.checkAssignReward(taskDto);
    }
}
