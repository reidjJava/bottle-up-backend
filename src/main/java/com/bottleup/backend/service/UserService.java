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
import com.bottleup.backend.repositories.UserRepository;
import com.bottleup.backend.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserAuthProvider userAuthProvider;
    private final IUserFacade userFacade;

    public UserDto secureLogin(UserCredentialsDto credentialsDto) {
        UserDto userDto = login(credentialsDto);

        userDto.setToken(userAuthProvider.createToken(userDto));

        return userDto;
    }

    public UserDto register(SignUpDto signUpDto, String ip, String countryCode) {
        Optional<User> dbUser = userRepository.findByTelegramId(signUpDto.telegramId());
        User user = userMapper.signUpToUser(signUpDto);
        UserDto userDto;

        if (dbUser.isPresent()) {
            throw new WebAppException("User already exists", HttpStatus.CONFLICT);
        } else {
            executeCommonRegistrationLogic(user, ip, countryCode, signUpDto.followingCode());
            log.info("create user request with ip '{}'", user.getIp());
            User savedUser = userRepository.save(user);
            userDto = userMapper.toUserDto(savedUser);
        }

        userDto.setToken(userAuthProvider.createToken(userDto));

        return userDto;
    }

    public UserDto login(UserCredentialsDto credentials) {
        User user = getUserByLoginOrThrow(credentials.telegramId());
        log.info("login user request with ip '{}'", user.getIp());
        return userMapper.toUserDto(user);
    }

    public List<UserInfo> findAllUsersByInvitationCode(String invitationCode) {
        return findAllByFollowingCode(invitationCode)
                .stream()
                .map(user -> UserInfo.builder()
                        .bottles(user.getBottles())
                        .name(user.getName())
                        .telegramId(user.getTelegramId())
                        .login(user.getLogin())
                        .invitationCode(user.getInvitationCode())
                        .league(user.getUpgrade().getName())
                        .tokenBalance(user.getTokenBalance())
                        .referrerClaimedBottles(user.getReferrerClaimedBottles())
                        .build()
                ).toList();
    }

    public User getCurrentUserOrThrow() {
        String telegramId = userFacade.getTelegramIdOrThrow();
        return getUserByLoginOrThrow(telegramId);
    }

    public User getUserByLoginOrThrow(@NotNull String telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new WebAppException("Unknown user", HttpStatus.BAD_REQUEST));
    }

    private void executeCommonRegistrationLogic(
            User user,
            String ip,
            String countryCode,
            String followingCode
    ) {
        user.setIp(ip);
        user.setBottles(50);
        user.setReferrerClaimedBottles(0);
        user.setUpgrade(Upgrade.builder().upgradeId(1L).build());
        user.setInvitationCode(StringUtils.createInvitationCode(user.getLogin() + user.getTelegramId()));
        user.setRegistrationDate(new Date(System.currentTimeMillis()));
        user.setLastClaimTime(new Date(System.currentTimeMillis()));
        user.setCountryCode(countryCode);
        user.setCompleteEarns(new ArrayList<>());

        if (followingCode != null && !followingCode.isEmpty() && !followingCode.equalsIgnoreCase(user.getInvitationCode())) {
            user.setFollowingCode(followingCode);
        }
    }

    @Transactional
    public UserInfo getUserInfo() {
        User user = getCurrentUserOrThrow();
        List<User> usersInLeague = userRepository.findUsersInLeagueOrderedByTokenBalance(user.getUpgrade().getName());

        int rank = IntStream.range(0, usersInLeague.size())
                .filter(i -> usersInLeague.get(i).getTelegramId().equals(user.getTelegramId()))
                .findFirst()
                .orElse(-1) + 1;

        return UserInfo.builder()
                .name(user.getName())
                .login(user.getLogin())
                .telegramId(user.getTelegramId())
                .invitationCode(user.getInvitationCode())
                .tokenBalance(user.getTokenBalance())
                .bottles(user.getBottles())
                .rank(rank)
                .miningSpeed(user.getUpgrade().getMiningSpeed())
                .lastClaimTime(user.getLastClaimTime())
                .league(user.getUpgrade().getName())
                .build();
    }

    @Transactional
    public List<UserInfo> getLeaderboard(String league) {
        List<User> users = userRepository.findTop100ByTokenBalanceAndLeague(league, PageRequest.of(0, 100));
        return users.stream()
                .map(user -> UserInfo.builder()
                        .name(user.getName())
                        .bottles(user.getBottles())
                        .login(user.getLogin())
                        .telegramId(user.getTelegramId())
                        .tokenBalance(user.getTokenBalance())
                        .invitationCode(user.getInvitationCode())
                        .league(user.getUpgrade().getName())
                        .build())
                .toList();
    }

    public int countByFollowingCode() {
        User user = getCurrentUserOrThrow();
        return userRepository.countByFollowingCode(user.getInvitationCode());
    }

    @Transactional
    public void save(User user) {
        userRepository.save(user);
    }

    private Optional<User> findByInvitationCode(String invitationCode) {
        return userRepository.findByInvitationCode(invitationCode);
    }

    private List<User> findAllByFollowingCode(String invitationCodes) {
        return userRepository.findAllByFollowingCode(invitationCodes);
    }
}
