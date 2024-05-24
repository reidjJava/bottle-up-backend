package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<UserDto> login(@RequestBody UserCredentialsDto credentialsDto) {
        return ResponseEntity.ok(userService.secureLogin(credentialsDto));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> register(@RequestBody SignUpDto signUpDto) {
        UserDto user = userService.register(signUpDto);
        return ResponseEntity.created(URI.create("/users/" + user.getId())).body(user);
    }
}
