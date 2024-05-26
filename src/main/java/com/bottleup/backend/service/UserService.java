package com.bottleup.backend.service;

import com.bottleup.backend.auth.IUserFacade;
import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.UserMapper;
import com.bottleup.backend.repositories.UserRepository;
import com.bottleup.backend.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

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
        if (dbUser.isPresent()) {
            throw new WebAppException("User already exists", HttpStatus.BAD_REQUEST);
        }

        User user = userMapper.signUpToUser(signUpDto);
        executeCommonRegistrationLogic(user, ip, countryCode, signUpDto.followingCode());

        if (signUpDto.followingCode() != null) {
            User userInviting = findByInvitationCode(signUpDto.followingCode())
                    .orElseThrow(() -> new WebAppException("User with the following code was not found", HttpStatus.NOT_FOUND));
            userInviting.setBottles(userInviting.getBottles() + 2500);
            userRepository.save(userInviting);
        }

        log.info("create user request with ip '{}'", user.getIp());

        User savedUser = userRepository.save(user);

        return userMapper.toUserDto(savedUser);
    }

    public UserDto login(UserCredentialsDto credentials) {
        User user = getUserByLoginOrThrow(credentials.telegramId());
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
                        .tokenBalance(user.getTokenBalance())
                        .build()
                ).toList();
    }

    public User getCurrentUserOrThrow() {
        Long telegramId = userFacade.getTelegramIdOrThrow();
        return getUserByLoginOrThrow(telegramId);
    }

    public User getUserByLoginOrThrow(@NotNull Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new WebAppException("Unknown user", HttpStatus.BAD_REQUEST));
    }

    private void executeCommonRegistrationLogic(
            User user,
            String ip,
            String countryCode,
            String followingCode
    ) {
        if (followingCode != null && !followingCode.isEmpty()) {
            user.setFollowingCode(followingCode);
        }
        user.setIp(ip);
        user.setInvitationCode(StringUtils.createInvitationCode(user.getLogin()));
        user.setRegistrationDate(new Date(System.currentTimeMillis()));
        user.setCountryCode(countryCode);
    }

    @Transactional
    public UserInfo getUserInfo() {
        User user = getCurrentUserOrThrow();
        return UserInfo.builder()
                .name(user.getName())
                .login(user.getLogin())
                .telegramId(user.getTelegramId())
                .tokenBalance(user.getTokenBalance())
                .bottles(user.getBottles())
                .build();
    }

    private Optional<User> findByInvitationCode(String invitationCode) {
        return userRepository.findByInvitationCode(invitationCode);
    }

    private List<User> findAllByFollowingCode(String invitationCodes) {
        return userRepository.findAllByFollowingCode(invitationCodes);
    }
}
