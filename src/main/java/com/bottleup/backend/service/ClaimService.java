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

    private static final double REWARD_PERCENTAGE = 0.12;

    private final UserService userService;

    private final UserRepository userRepository;

    @Transactional
    public UserInfo collectReward() {
        User user = userService.getCurrentUserOrThrow();
        LocalDateTime now = LocalDateTime.now();
        Date lastClaimDate = user.getLastClaimTime();
        LocalDateTime lastClaimTime = Instant.ofEpochMilli(lastClaimDate.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        if (Duration.between(lastClaimTime, now).toHours() >= 6) {
            // Рассчитываем количество часов, прошедших с момента последнего получения награды
            long hoursPassed = Duration.between(lastClaimTime, now).toHours();

            // Получаем количество бутылок и скорость майнинга
            double bottles = user.getBottles();
            float miningSpeed = user.getUpgrade().getMiningSpeed();

            // Рассчитываем прирост баланса
            double balanceIncrease = hoursPassed * bottles * miningSpeed;

            user.setBottles(user.getBottles() + balanceIncrease);
            user.setLastClaimTime(new Date());

            userRepository.save(user);

            Optional<User> optionalUserFollowing = userRepository.findByInvitationCode(user.getFollowingCode());

            if (optionalUserFollowing.isPresent()) {
                User userFollowing = optionalUserFollowing.get();
                userFollowing.setBottles(balanceIncrease * REWARD_PERCENTAGE);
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
            throw new WebAppException("You can only claim once every 24 hours.", HttpStatus.BAD_REQUEST);
        }
    }
}
