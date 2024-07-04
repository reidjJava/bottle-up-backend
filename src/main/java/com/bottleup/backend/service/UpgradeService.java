package com.bottleup.backend.service;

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

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpgradeService {

    private final UserRepository userRepository;

    private final UserService userService;

    private final UpgradeRepository upgradeRepository;

    public Mono<UserInfo> upgradeToNextLevel() {
        return userService.getCurrentUserOrThrow()
                .flatMap(user -> {
                    if (user == null) {
                        return Mono.error(new WebAppException("User not found", HttpStatus.UNAUTHORIZED));
                    }
                    return upgradeRepository.findById(user.getUpgradeId())
                            .flatMap(currentUpgrade -> getNextUpgrade(currentUpgrade)
                                    .flatMap(nextUpgrade -> checkReferralsAndProcessUpgrade(user, nextUpgrade)))
                            .subscribeOn(Schedulers.boundedElastic());
                }).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserInfo> checkReferralsAndProcessUpgrade(User user, Upgrade nextUpgrade) {
        int requiredInvites = getRequiredInvitesForUpgrade();

        if (user.getLastUpgradeTime() == null) {
            user.setLastUpgradeTime(LocalDateTime.now());
        }

        Date out = Date.from(user.getLastUpgradeTime().atZone(ZoneId.systemDefault()).toInstant());

        return userRepository.countReferralsRegisteredAfter(
                        user.getInvitationCode(),
                        out)
                .flatMap(referralCount -> {
                    long remainingInvites = requiredInvites - referralCount;
                    if (remainingInvites > 0) {
                        return Mono.error(new WebAppException(
                                String.format("Invite %d new friend(s)", remainingInvites),
                                HttpStatus.FORBIDDEN
                        ));
                    }
                    return processUpgrade(user, nextUpgrade);
                });
    }

    private Mono<UserInfo> processUpgrade(User user, Upgrade nextUpgrade) {
        if (user.getTokenBalance() >= nextUpgrade.getPrice()) {
            user.setTokenBalance(user.getTokenBalance() - nextUpgrade.getPrice());
            user.setUpgradeId(nextUpgrade.getUpgradeId());
            user.setLastUpgradeTime(LocalDateTime.now());
            return userRepository.save(user)
                    .thenReturn(UserInfo.builder()
                            .login(user.getLogin())
                            .name(user.getName())
                            .tokenBalance(user.getTokenBalance())
                            .bottles(user.getBottles())
                            .league(nextUpgrade.getName())
                            .miningSpeed(nextUpgrade.getMiningSpeed())
                            .telegramId(user.getTelegramId())
                            .lastClaimTime(Date.from(user.getLastClaimTime().atZone(ZoneId.systemDefault()).toInstant()))
                            .build());
        } else {
            return Mono.error(new WebAppException("You don't have enough coins", HttpStatus.BAD_REQUEST));
        }
    }

    public Mono<Upgrade> getNextUpgrade(Upgrade currentUpgrade) {
        if (currentUpgrade == null) {
            return upgradeRepository.findFirstByOrderByUpgradeIdAsc()
                    .switchIfEmpty(Mono.error(new WebAppException("No upgrades available", HttpStatus.NOT_FOUND)));
        }
        return upgradeRepository.findFirstByUpgradeIdGreaterThanOrderByUpgradeId(currentUpgrade.getUpgradeId())
                .switchIfEmpty(Mono.error(new WebAppException("No next upgrade found", HttpStatus.NOT_FOUND)));
    }

    private int getRequiredInvitesForUpgrade() {
        return 2;
    }
}
