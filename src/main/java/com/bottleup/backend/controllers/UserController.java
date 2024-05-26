package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.referal.ReferralCodeDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "users/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/info")
    public ResponseEntity<UserInfo> getUserInfo() {
        return ResponseEntity.ok(userService.getUserInfo());
    }

    @PostMapping("/referral_code")
    public ResponseEntity<List<UserInfo>> referralCode(@RequestBody ReferralCodeDto referralCodeDto) {
        return ResponseEntity.ok(userService.findAllUsersByInvitationCode(referralCodeDto.referralCode()));
    }
}
