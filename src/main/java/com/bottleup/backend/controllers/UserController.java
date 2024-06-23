package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.referral.ReferralCodeDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping(path = "users/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public Mono<UserInfo> getUserInfo() {
        return userService.getUserInfo();
    }

    @PostMapping("/referral_code")
    public Mono<List<UserInfo>> referralCode(@RequestBody ReferralCodeDto referralCodeDto) {
        return userService.findAllUsersByInvitationCode(referralCodeDto.referralCode());
    }

    @GetMapping("/list")
    public Flux<UserInfo> getAllUsers() {
        return userService.getAllUsers();
    }
}
