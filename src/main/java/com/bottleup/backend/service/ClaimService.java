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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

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
        Date lastClaimDate = user.getLastClaimTime();
        LocalDateTime lastClaimTime = Instant.ofEpochMilli(lastClaimDate.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        // Определение прошедших часов и ограничение до максимума
        long hoursPassed = Math.min(Duration.between(lastClaimTime, now).toHours(), rewardProperties.getMaxHoursForReward());

        if (hoursPassed >= rewardProperties.getMaxHoursForReward()) {
            double bottles = user.getBottles();
            float miningSpeed = user.getUpgrade().getMiningSpeed();

            // Рассчитываем прирост баланса, ограничивая расчет 6 часами
            double balanceIncrease = hoursPassed * (bottles > 0 ? bottles * miningSpeed : rewardProperties.getBaseMiningReward()) * miningSpeed;

            user.setBottles(user.getBottles() + balanceIncrease);
            user.setLastClaimTime(new Date());

            userRepository.save(user);

            Optional<User> optionalUserFollowing = userRepository.findByInvitationCode(user.getFollowingCode());

            if (optionalUserFollowing.isPresent()) {
                User referrer = optionalUserFollowing.get();
                double referrerBottles = referrer.getBottles() + balanceIncrease * rewardProperties.getRewardPercentage();

                referrer.setBottles(referrer.getBottles() + balanceIncrease * rewardProperties.getRewardPercentage());
                user.setReferrerClaimedBottles(user.getReferrerClaimedBottles() + referrerBottles);
                userRepository.save(referrer); // Сохраняем изменения у реферера

                Optional<User> optionalReferrerOfReferrer = userRepository.findByInvitationCode(referrer.getFollowingCode());
                if (optionalReferrerOfReferrer.isPresent()) {
                    User referrerOfReferrer = optionalReferrerOfReferrer.get();
                    double referrerOfReferrerBottles = referrerOfReferrer.getBottles() + balanceIncrease * rewardProperties.getThirdTierRewardPercentage();

                    referrerOfReferrer.setBottles(referrerOfReferrerBottles);
                    referrer.setReferrerClaimedBottles(referrer.getBottles() + referrerOfReferrerBottles);
                    userRepository.save(referrerOfReferrer);
                }
            }

            log.info("claim reward request with ip '{}'", user.getIp());

            return UserInfo.builder()
                    .login(user.getLogin())
                    .name(user.getName())
                    .invitationCode(user.getInvitationCode())
                    .tokenBalance(user.getTokenBalance())
                    .bottles(user.getBottles())
                    .telegramId(user.getTelegramId())
                    .build();
        } else {
            throw new WebAppException("You can only claim once every 6 hours.", HttpStatus.BAD_REQUEST);
        }
    }
}


