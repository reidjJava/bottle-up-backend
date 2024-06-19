package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.RewardProperties;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.Upgrade;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class RewardService {

    private final UserService userService;
    private final UpgradeRepository upgradeRepository;
    private final UserRepository userRepository;
    private final RewardProperties rewardProperties;

    public Mono<UserInfo> collectReward() {
        return userService.getCurrentUserOrThrow()
                .flatMap(user -> {
                    LocalDateTime now = LocalDateTime.now();
                    LocalDateTime lastClaimTime = user.getLastClaimTime();

                    long hoursPassedSinceLastClaim = Duration.between(lastClaimTime, now).toHours();

                    if (hoursPassedSinceLastClaim < rewardProperties.getMaxHoursForReward()) {
                        return Mono.error(new WebAppException("You can only claim once every 6 hours.", HttpStatus.BAD_REQUEST));
                    }

                    return upgradeRepository.findById(user.getUpgradeId())
                            .flatMap(upgrade -> {
                                float balanceIncrease = calculateBalanceIncrease(upgrade);
                                updateReferrerChain(user, balanceIncrease);

                                user.setBottles(user.getBottles() + balanceIncrease);
                                user.setLastClaimTime(now);

                                return userRepository.save(user)
                                        .thenReturn(UserInfo.builder()
                                                .login(user.getLogin())
                                                .name(user.getName())
                                                .invitationCode(user.getInvitationCode())
                                                .tokenBalance(user.getTokenBalance())
                                                .bottles(user.getBottles())
                                                .league(upgrade.getName())
                                                .miningSpeed(upgrade.getMiningSpeed())
                                                .telegramId(user.getTelegramId())
                                                .lastClaimTime(Date.from(now.atZone(ZoneId.systemDefault()).toInstant()))
                                                .build());
                            });
                });
    }

    private float calculateBalanceIncrease(Upgrade upgrade) {
        return upgrade.getMiningSpeed();
    }

    private void updateReferrerChain(User user, float balanceIncrease) {
        userRepository.findByInvitationCode(user.getFollowingCode())
                .flatMap(referrer -> {
                    float referrerBottles = balanceIncrease * rewardProperties.getRewardPercentage();
                    referrer.setBottles(referrer.getBottles() + referrerBottles);
                    user.setReferrerClaimedBottles(user.getReferrerClaimedBottles() + referrerBottles);

                    return userRepository.save(referrer)
                            .then(userRepository.save(user))
                            .then(Mono.just(referrer));
                })
                .flatMap(referrer -> userRepository.findByInvitationCode(referrer.getFollowingCode()))
                .subscribe(referrerOfReferrer -> {
                    float referrerOfReferrerBottles = balanceIncrease * rewardProperties.getThirdTierRewardPercentage();
                    referrerOfReferrer.setBottles(referrerOfReferrer.getBottles() + referrerOfReferrerBottles);
                    referrerOfReferrer.setReferrerClaimedBottles(referrerOfReferrer.getBottles() + referrerOfReferrerBottles);

                    userRepository.save(referrerOfReferrer).subscribe();
                });
    }
}