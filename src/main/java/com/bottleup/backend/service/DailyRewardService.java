package com.bottleup.backend.service;

import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.repositories.DailyRewardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class DailyRewardService {

    private final UserService userService;

    private final DailyRewardRepository dailyRewardRepository;

    public Mono<UserInfo> claimDailyReward() {
        long now = System.currentTimeMillis();

        return userService.getCurrentUserOrThrow()
                .flatMap(user -> {
                    if ((user.getRewardStreak() > 0 && now - user.getLastEnter() > 24 * 60 * 60 * 1000) || user.getRewardStreak() > 7) {
                        user.setRewardStreak(0);
                    }

                    if (now - user.getDailyClaimTimestamp() * 10000 > 14 * 60 * 60 * 1000) {
                        user.setDailyClaimTimestamp(now / 10000);
                        user.setRewardStreak(user.getRewardStreak() + 1);

                        return dailyRewardRepository.findById(user.getRewardStreak().longValue())
                                .flatMap(dailyReward -> {
                                    user.setTokenBalance(user.getTokenBalance() + dailyReward.getReward());
                                    user.setLastEnter(now / 10000);
                                    return userService.saveUser(user)
                                            .then(userService.getUserInfo());
                                });
                    } else {
                        return userService.getUserInfo();
                    }
                });
    }
}
