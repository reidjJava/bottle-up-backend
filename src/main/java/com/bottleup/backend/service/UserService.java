package com.bottleup.backend.service;

import com.bottleup.backend.configuration.UserAuthProvider;
import com.bottleup.backend.dto.user.SignUpDto;
import com.bottleup.backend.dto.user.UserCredentialsDto;
import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.UserMapper;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserAuthProvider userAuthProvider;

    public UserDto secureLogin(UserCredentialsDto credentialsDto) {
        UserDto userDto = login(credentialsDto);

        userDto.setToken(userAuthProvider.createToken(userDto));

        return userDto;
    }

    public UserDto register(SignUpDto signUpDto) {
        Optional<User> dbUser = userRepository.findByTelegramId(signUpDto.telegramId());
        if (dbUser.isPresent()) {
            throw new WebAppException("User already exists", HttpStatus.BAD_REQUEST);
        }

        User user = userMapper.signUpToUser(signUpDto);
//        executeCommonRegistrationLogic(user, signUpDto.captchaToken(), ip, countryCode,
//                signUpDto.followingCode(), signUpDto.keitaroCode());

        User savedUser = userRepository.save(user);

        return userMapper.toUserDto(savedUser);
    }

    public UserDto login(UserCredentialsDto credentials) {
        User user = getUserByLoginOrThrow(credentials.telegramId());
        return userMapper.toUserDto(user);
    }

    public User getUserByLoginOrThrow(@NotNull Long telegramId) {
        return userRepository.findByTelegramId(telegramId)
                .orElseThrow(() -> new WebAppException("Unknown user", HttpStatus.BAD_REQUEST));
    }

//    private void executeCommonRegistrationLogic(
//            User user,
//            @Nullable String captchaToken,
//            String ip,
//            String countryCode,
//            String followingCode,
//            String keitaroCode
//    ) {
//        if (!reCaptchaValidator.check(captchaToken, ip)) {
//            throw new WebAppException("Invalid captcha token", HttpStatus.BAD_REQUEST);
//        }
//
//        var hash = StringUtils.hash(user.getLogin());
//        if (userRepository.findByLogin(hash).isPresent()) {
//            throw new WebAppException("Use another email to register, hash check failed", HttpStatus.CONFLICT);
//        }
//
//        int twinkCount = userRepository.countByIpAndIpNotLike(ip, LOCAL_IP_LIKE);
//        if (twinkCount >= userFlowProperties.getMaxTwinksCount()) {
//            throw new WebAppException("Too much accounts amount for ip", HttpStatus.FORBIDDEN);
//        }
//
//        if (followingCode != null && !followingCode.isEmpty()) {
//            user.setFollowingCode(followingCode);
//        }
//
//        if (keitaroCode != null && !keitaroCode.isEmpty()) {
//            user.setKeitaroCode(keitaroCode);
//            keitaroGateway.send(keitaroCode, KeitaroGateway.Tid.REGISTRATION, null);
//        }
//
//        user.setIp(ip);
//        user.setTokenBalance(0f);
//        user.setCountryCode(countryCode);
//        user.setRegistrationDate(new Date(System.currentTimeMillis()));
//        user.setInvitationCode(StringUtils.createInvitationCode(user.getLogin()));
//    }
}
