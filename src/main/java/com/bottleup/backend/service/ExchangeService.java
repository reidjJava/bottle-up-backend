package com.bottleup.backend.service;

import com.bottleup.backend.dto.exchange.ExchangeRequest;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeService {

    private static final int BOTTLES_PER_TOKEN = 50;

    private final UserRepository userRepository;

    private final UpgradeRepository upgradeRepository;

    private final UserService userService;

    private final TelegramSubscriptionService telegramSubscriptionService;

    public Mono<UserInfo> exchangeBottlesForTokens(ExchangeRequest exchangeRequest) {
        return userService.getCurrentUserOrThrow()
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(user -> {
                    float bottles = exchangeRequest.bottles();

                    if (bottles < 0) {
                        return Mono.error(new WebAppException("Bottles cannot be less than 0", HttpStatus.BAD_REQUEST));
                    }

                    if (user.getBottles() < bottles) {
                        return Mono.error(new WebAppException("Not enough bottles", HttpStatus.BAD_REQUEST));
                    }

                    return telegramSubscriptionService.checkSubscription(user, "-1002078082946")
                            .flatMap(isSubscribed -> {
                                if (isSubscribed) {
                                    return upgradeRepository.findById(user.getUpgradeId())
                                            .subscribeOn(Schedulers.boundedElastic())
                                            .flatMap(upgrade -> {
                                                float tokenBalance = bottles / BOTTLES_PER_TOKEN;

                                                user.setBottles(user.getBottles() - bottles);
                                                user.setTokenBalance(user.getTokenBalance() + tokenBalance);

                                                return userRepository.save(user)
                                                        .subscribeOn(Schedulers.boundedElastic())
                                                        .map(savedUser -> UserInfo.builder()
                                                                .login(savedUser.getLogin())
                                                                .name(savedUser.getName())
                                                                .bottles(savedUser.getBottles())
                                                                .telegramId(savedUser.getTelegramId())
                                                                .lastClaimTime(Date.from(user.getLastClaimTime().atZone(ZoneId.systemDefault()).toInstant()))
                                                                .miningSpeed(upgrade.getMiningSpeed())
                                                                .tokenBalance(savedUser.getTokenBalance())
                                                                .league(upgrade.getName())
                                                                .invitationCode(savedUser.getInvitationCode())
                                                                .build()
                                                        );
                                            });
                                } else {
                                    return Mono.error(new WebAppException("Subscribe Channel to swap", HttpStatus.NOT_FOUND));
                                }
                            });
                });
    }
}