package com.bottleup.backend.service;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeService {

    private static final int BOTTLES_PER_TOKEN = 50;

    private final UserRepository userRepository;
    private final UserService userService;

    @Transactional
    public UserInfo exchangeBottlesForTokens(double bottles) {
        User user = userService.getCurrentUserOrThrow();

        if (user.getBottles() < bottles) {
            throw new WebAppException("Not enough bottles", HttpStatus.BAD_REQUEST);
        }

        double tokenBalance = bottles / BOTTLES_PER_TOKEN;

        user.setBottles(user.getBottles() - bottles);
        user.setTokenBalance(user.getTokenBalance() + tokenBalance);

        userRepository.save(user);

        return UserInfo.builder()
                .login(user.getLogin())
                .name(user.getName())
                .bottles(user.getBottles())
                .telegramId(user.getTelegramId())
                .lastClaimTime(user.getLastClaimTime())
                .miningSpeed(user.getUpgrade().getMiningSpeed())
                .tokenBalance(user.getTokenBalance())
                .league(user.getUpgrade().getName())
                .invitationCode(user.getInvitationCode())
                .build();
    }
}
