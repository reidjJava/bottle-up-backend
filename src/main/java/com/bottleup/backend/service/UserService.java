package com.bottleup.backend.service;

import com.bottleup.backend.auth.IUserFacade;
import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.Upgrade;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.UserMapper;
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

    public Mono<UserDto> authenticate(SignUpDto signUpDto, String ip, String countryCode) {
        return userRepository.findByTelegramId(signUpDto.telegramId())
                .flatMap(existingUser -> secureLogin(signUpDto)) // secureLogin возвращает Mono<UserDto>
                .switchIfEmpty(
                        register(signUpDto, ip, countryCode)
                                .flatMap(result -> {
                                    if (result instanceof UserDto) {
                                        return Mono.just((UserDto) result);
                                    } else {
                                        return Mono.error(new RuntimeException("Unexpected result type"));
                                    }
                                })
                )
                .map(userDto -> {
                    userDto.setToken(userAuthProvider.createToken(userDto));
                    return userDto;
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserDto> secureLogin(SignUpDto signUpDto) {
        return login(signUpDto)
                .map(userDto -> {
                    userDto.setToken(userAuthProvider.createToken(userDto));
                    return userDto;
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserDto> login(SignUpDto signUpDto) {
        return getUserByLoginOrThrow(signUpDto.telegramId())
                .doOnNext(user -> log.warn("Login user request with ip '{}'", user.getIp()))
                .map(userMapper::toUserDto);
    }

    public Mono<?> register(SignUpDto signUpDto, String ip, String countryCode) {
        return userRepository.findByTelegramId(signUpDto.telegramId())
                .flatMap(existingUser -> Mono.error(new WebAppException("User already exists", HttpStatus.CONFLICT)))
                .switchIfEmpty(createAndSaveUser(signUpDto, ip, countryCode));
    }

    private Mono<UserDto> createAndSaveUser(SignUpDto signUpDto, String ip, String countryCode) {
        User user = userMapper.signUpToUser(signUpDto);
        executeCommonRegistrationLogic(user, ip, countryCode, signUpDto.followingCode());
        return userRepository.save(user)
                .map(savedUser -> {
                    UserDto userDto = userMapper.toUserDto(savedUser);
                    userDto.setToken(userAuthProvider.createToken(userDto));
                    return userDto;
                }).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<UserInfo> getUserInfo() {
        return getCurrentUserOrThrow()
                .flatMap(user -> upgradeRepository.findById(user.getUpgradeId())
                        .flatMap(upgrade -> userRepository.findUsersInLeagueOrderedByTokenBalance(upgrade.getName())
                                .collectList()
                                .map(usersInLeague -> {
                                    int rank = usersInLeague.stream()
                                            .map(User::getTelegramId)
                                            .toList()
                                            .indexOf(user.getTelegramId()) + 1;

                                    return UserInfo.builder()
                                            .name(user.getName())
                                            .login(user.getLogin())
                                            .telegramId(user.getTelegramId())
                                            .invitationCode(user.getInvitationCode())
                                            .tokenBalance(user.getTokenBalance())
                                            .bottles(user.getBottles())
                                            .rank(rank)
                                            .miningSpeed(upgrade.getMiningSpeed())
                                            .lastClaimTime(Date.from(user.getLastClaimTime().atZone(ZoneId.systemDefault()).toInstant()))
                                            .league(upgrade.getName())
                                            .build();
                                })

                        )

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
                })
                .subscribeOn(Schedulers.boundedElastic())
                .collectList();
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
}
