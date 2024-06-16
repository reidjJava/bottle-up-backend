package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class AuthController {

    public static final String IP_HEADER = "CF-Connecting-IP";
    private static final String COUNTRY_HEADER = "CF-IPCountry";

    private final UserService userService;

    @PostMapping("/login")
    public Mono<UserDto> login(@RequestBody UserCredentialsDto credentialsDto) {
        return userService.secureLogin(credentialsDto);
    }

    @PostMapping("/register")
    public Mono<?> register(
            @RequestBody SignUpDto signUpDto,
            @RequestHeader(value = IP_HEADER, required = false) String ip,
            @RequestHeader(value = COUNTRY_HEADER, required = false) String countyCode,
            ServerHttpRequest request
    ) {
        String remoteIp = ip == null ? request.getRemoteAddress().getHostString() : ip;
        return userService.register(signUpDto, remoteIp, countyCode);
    }
}
