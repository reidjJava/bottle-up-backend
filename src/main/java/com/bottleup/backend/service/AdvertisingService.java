package com.bottleup.backend.service;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdvertisingService {

    private final UserService userService;
    private final UserRepository userRepository;

    public Mono<UserInfo> assignReward() {
        return userService.getCurrentUserOrThrow().flatMap(user -> {
            user.setTokenBalance(user.getTokenBalance() + 2);
            return userRepository.save(user)
                    .then(userService.getUserInfo());
        });
    }
}
