package com.bottleup.backend.service;

import com.bottleup.backend.auth.IUserFacade;
import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.Upgrade;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.UserMapper;
import com.bottleup.backend.properties.RewardProperties;
import com.bottleup.backend.repositories.UpgradeRepository;
import com.bottleup.backend.repositories.UserRepository;
import com.bottleup.backend.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    private final UpgradeRepository upgradeRepository;

    private final UserMapper userMapper;

    private final UserAuthProvider userAuthProvider;

    private final IUserFacade userFacade;

    private final RewardProperties rewardProperties;

    public Mono<UserDto> authenticate(SignUpDto signUpDto, String ip, String countryCode) {
        return userRepository.findByTelegramId(signUpDto.telegramId())
                .flatMap(this::secureLogin)
                .switchIfEmpty(register(signUpDto, ip, countryCode))
                .map(userDto -> {
                    userDto.setToken(userAuthProvider.createToken(userDto));
                    return userDto;
                });
    }

    private Mono<UserDto> secureLogin(User existingUser) {
        long now = System.currentTimeMillis();
        return Mono.just(existingUser)
                .flatMap(user -> {
                    user.setLastEnter(System.currentTimeMillis());
                    if ((user.getRewardStreak() > 0 && now - user.getLastEnter() > 24 * 60 * 60 * 1000) || user.getRewardStreak() > 7) {
                        user.setRewardStreak(0);
                    }
                    return userRepository.save(user);
                })
                .doOnNext(userDto -> log.warn("User logged in with IP: {}", existingUser.getIp()))
                .map(userMapper::toUserDto);
    }

    private Mono<UserDto> register(SignUpDto signUpDto, String ip, String countryCode) {
        User newUser = userMapper.signUpToUser(signUpDto);
        float tokenBalance = signUpDto.isPremium()
                ? rewardProperties.getPremiumUserTokenRewardBalance()
                : rewardProperties.getNonPremiumUserTokenRewardBalance();

        executeCommonRegistrationLogic(newUser, ip, countryCode, signUpDto.followingCode());

        newUser.setTokenBalance(tokenBalance);

        Mono<Void> updateInvitedUser = userRepository
                .findByInvitationCode(newUser.getFollowingCode())
                .flatMap(user -> {
                    user.setTokenBalance(user.getTokenBalance() + tokenBalance);
                    user.setTon(user.getTon() + rewardProperties.getTonReward());
                    return userRepository.save(user);
                })
                .then();

        Mono<UserDto> saveNewUser = userRepository.save(newUser)
                .map(savedUser -> {
                    UserDto userDto = userMapper.toUserDto(savedUser);
                    userDto.setToken(userAuthProvider.createToken(userDto));
                    return userDto;
                });

        return updateInvitedUser.then(saveNewUser);
    }

    public Mono<UserInfo> getUserInfo() {
        long now = System.currentTimeMillis();
        return getCurrentUserOrThrow()
                .flatMap(user -> upgradeRepository.findById(user.getUpgradeId())
                        .map(upgrade -> UserInfo.builder()
                                .name(user.getName())
                                .login(user.getLogin())
                                .telegramId(user.getTelegramId())
                                .invitationCode(user.getInvitationCode())
                                .tokenBalance(user.getTokenBalance())
                                .bottles(user.getBottles())
                                .miningSpeed(upgrade.getMiningSpeed())
                                .lastClaimTime(Date.from(user.getLastClaimTime().atZone(ZoneId.systemDefault()).toInstant()))
                                .league(upgrade.getName())
                                .ton(user.getTon())
                                .rewardStreak(user.getRewardStreak())
                                .isDailyClaimReward(now - user.getDailyClaimTimestamp() > 22 * 60 * 60 * 1000)
                                .build())
                )
                .subscribeOn(Schedulers.boundedElastic())
                .switchIfEmpty(Mono.error(new WebAppException("User not found or unauthorized", HttpStatus.UNAUTHORIZED)));
    }

    public Mono<List<UserInfo>> findAllUsersByInvitationCode(String invitationCode) {
        return findAllByFollowingCode(invitationCode)
                .flatMap(user -> {
                    Mono<String> upgradeNameMono = upgradeRepository.findById(user.getUpgradeId())
                            .map(Upgrade::getName);

                    return upgradeNameMono.map(upgradeName -> UserInfo.builder()
                            .bottles(user.getBottles())
                            .name(user.getName())
                            .telegramId(user.getTelegramId())
                            .login(user.getLogin())
                            .invitationCode(user.getInvitationCode())
                            .league(upgradeName)
                            .tokenBalance(user.getTokenBalance())
                            .referrerClaimedBottles(user.getReferrerClaimedBottles())
                            .build());
                }).collectList();
    }

    private void executeCommonRegistrationLogic(
            User user,
            String ip,
            String countryCode,
            String followingCode
    ) {
        user.setIp(ip);
        user.setBottles(50F);
        user.setTokenBalance(0F);
        user.setTon(0F);
        user.setRewardStreak(0);
        user.setDailyClaimTimestamp(0L);
        user.setReferrerClaimedBottles(0F);
        user.setUpgradeId(1L);
        user.setInvitationCode(StringUtils.createInvitationCode(user.getLogin() + user.getTelegramId()));
        user.setRegistrationDate(LocalDateTime.now());
        user.setLastClaimTime(LocalDateTime.now());
        user.setCountryCode(countryCode);

        if (followingCode != null && !followingCode.isEmpty() && !followingCode.equalsIgnoreCase(user.getInvitationCode())) {
            user.setFollowingCode(followingCode);
        }
    }

    public Mono<User> getCurrentUserOrThrow() {
        return userFacade.getTelegramIdOrThrow()
                .flatMap(this::getUserByLoginOrThrow);
    }

    public Mono<User> getUserByLoginOrThrow(@NotNull String telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .switchIfEmpty(Mono.error(new WebAppException("Unknown user", HttpStatus.BAD_REQUEST)));
    }

    private Flux<User> findAllByFollowingCode(String invitationCodes) {
        return userRepository.findAllByFollowingCode(invitationCodes);
    }

    public Mono<Integer> countByFollowingCode() {
        return getCurrentUserOrThrow().flatMap(user -> userRepository.countByFollowingCode(user.getInvitationCode()));
    }

    public Flux<UserInfo> getAllUsers() {
        return userRepository.findAll().map(user -> UserInfo.builder().telegramId(user.getTelegramId()).build());
    }

    public Mono<User> saveUser(User user) {
        return userRepository.save(user);
    }
}
