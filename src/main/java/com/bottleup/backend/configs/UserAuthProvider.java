package com.bottleup.backend.configs;

import com.amazonaws.util.Base64;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.bottleup.backend.configs.properties.UserFlowProperties;
import com.bottleup.backend.dto.user.UserDto;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@Component
public class UserAuthProvider {

    private final UserFlowProperties userFlowProperties;

    @Value("${security.jwt.token.secret-key:secret-key}")
    private String secretKey;

    private Algorithm signingAlgorithm;

    private final Cache<String, Long> online = Caffeine.newBuilder()
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .build();

    @PostConstruct
    private void init() {
        secretKey = Base64.encodeAsString(secretKey.getBytes());
        signingAlgorithm = Algorithm.HMAC256(secretKey);
    }

    public String createToken(UserDto dto) {
        Date now = new Date();
        Date expirationDate = new Date(new Date().getTime() + userFlowProperties.getTokenDuration().toMillis());
        JWTCreator.Builder jwtCreator = JWT.create()
                .withIssuedAt(now)
                .withExpiresAt(expirationDate)
                .withClaim(userFlowProperties.getUserClaim(), dto.getTelegramId());

        if (dto.getLogin() != null) {
            jwtCreator.withIssuer(dto.getLogin());
        }

//        return Mono.fromCallable(() -> jwtCreator.sign(signingAlgorithm));

        return jwtCreator.sign(signingAlgorithm);
    }

    public Mono<Authentication> validateToken(String token) {
        try {
            JWTVerifier jwtVerifier = JWT.require(signingAlgorithm).build();
            DecodedJWT decodedJWT = jwtVerifier.verify(token);

            String issuer = decodedJWT.getIssuer();
            String telegramId = decodedJWT.getClaim(userFlowProperties.getUserClaim()).asString();
            String name = decodedJWT.getClaim(userFlowProperties.getUserClaim()).asString();

            UserDto.UserDtoBuilder userDtoBuilder = UserDto.builder()
                    .telegramId(telegramId)
                    .name(name);

            if (issuer != null) {
                userDtoBuilder.login(issuer);
                online.put(issuer, 0L);
            }

            UserDto userDto = userDtoBuilder.build();

            Authentication authentication = new UsernamePasswordAuthenticationToken(userDto, null, Collections.emptyList());
            return Mono.just(authentication);
        } catch (JWTVerificationException e) {
            return Mono.error(new BadCredentialsException("Invalid token", e));
        }
    }

    public Mono<Long> getOnline() {
        return Mono.fromCallable(online::estimatedSize);
    }
}
