package com.bottleup.backend.controllers;

import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class AuthController {

    public static final String IP_HEADER = "CF-Connecting-IP";
    private static final String COUNTRY_HEADER = "CF-IPCountry";

    private final UserService userService;
    private final UserAuthProvider userAuthProvider;

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody UserCredentialsDto credentialsDto) {
        return ResponseEntity.ok(userService.secureLogin(credentialsDto));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(
            @RequestBody SignUpDto signUpDto,
            @RequestHeader(value = IP_HEADER, required = false) String ip,
            @RequestHeader(value = COUNTRY_HEADER, required = false) String countyCode,
            HttpServletRequest request
    ) {
        String remoteIp = ip == null ? request.getRemoteAddr() : ip;
        UserDto user = userService.register(signUpDto, remoteIp, countyCode);
        user.setToken(userAuthProvider.createToken(user));
        return ResponseEntity.created(URI.create("/users/" + user.getId())).body(user);
    }
}
