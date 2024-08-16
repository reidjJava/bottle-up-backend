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

    public Mono<UserInfo> claimDailyReward(boolean withAd) {
        long now = System.currentTimeMillis();

        return userService.getCurrentUserOrThrow()
                .flatMap(user -> {
                    if (now - user.getDailyClaimTimestamp() > 22 * 60 * 60 * 1000) {
                        user.setDailyClaimTimestamp(now);
                        user.setRewardStreak(user.getRewardStreak() + 1);
                        user.setLastEnter(now);

                        return dailyRewardRepository.findById(user.getRewardStreak().longValue())
                                .flatMap(dailyReward -> {
                                    int rewardMultiplier = withAd ? 2 : 1;
                                    user.setTokenBalance(user.getTokenBalance() + dailyReward.getReward() * rewardMultiplier);
                                    user.setLastEnter(now);
                                    return userService.saveUser(user)
                                            .then(userService.getUserInfo());
                                });
                    } else {
                        return userService.getUserInfo();
                    }
                });
    }
}
