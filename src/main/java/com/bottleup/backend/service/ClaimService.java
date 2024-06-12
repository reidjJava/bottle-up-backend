package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.RewardProperties;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClaimService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RewardProperties rewardProperties;

    @Transactional
    public UserInfo collectReward() {
        User user = userService.getCurrentUserOrThrow();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastClaimTime = user.getLastClaimTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        long hoursPassedSinceLastClaim = Duration.between(lastClaimTime, now).toHours();
        Date test = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

        if (hoursPassedSinceLastClaim < rewardProperties.getMaxHoursForReward()) {
            throw new WebAppException("You can only claim once every 6 hours.", HttpStatus.BAD_REQUEST);
        }

        double balanceIncrease = calculateBalanceIncrease(user);
        updateReferrerChain(user, balanceIncrease);

        user.setBottles(balanceIncrease);
        user.setLastClaimTime(Date.from(now.atZone(ZoneId.systemDefault()).toInstant()));
        userRepository.save(user);

        log.info("claim reward request with ip '{}'", user.getIp());

        return UserInfo.builder()
                .login(user.getLogin())
                .name(user.getName())
                .invitationCode(user.getInvitationCode())
                .tokenBalance(user.getTokenBalance())
                .bottles(user.getBottles())
                .league(user.getUpgrade().getName())
                .miningSpeed(user.getUpgrade().getMiningSpeed())
                .telegramId(user.getTelegramId())
                .lastClaimTime(test)
                .build();
    }

    private double calculateBalanceIncrease(User user) {
        double bottles = user.getBottles();
        float miningSpeed = user.getUpgrade().getMiningSpeed();
        return bottles > 0 ? bottles + miningSpeed : miningSpeed;
    }

    private void updateReferrerChain(User user, double balanceIncrease) {
        userRepository.findByInvitationCode(user.getFollowingCode())
                .map(referrer -> {
                    double referrerBottles = balanceIncrease * rewardProperties.getRewardPercentage();
                    referrer.setBottles(referrerBottles);
                    user.setReferrerClaimedBottles(user.getReferrerClaimedBottles() + referrerBottles);
                    userRepository.save(referrer);

                    return referrer;
                })
                .flatMap(referrer -> userRepository.findByInvitationCode(referrer.getFollowingCode()))
                .ifPresent(referrerOfReferrer -> {
                    double referrerOfReferrerBottles = balanceIncrease * rewardProperties.getThirdTierRewardPercentage();
                    referrerOfReferrer.setBottles(referrerOfReferrerBottles);
                    referrerOfReferrer.setReferrerClaimedBottles(referrerOfReferrer.getBottles() + referrerOfReferrerBottles);
                    userRepository.save(referrerOfReferrer);
                });
    }
}


