package com.bottleup.backend.configs;

import com.amazonaws.util.Base64;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.bottleup.backend.configs.properties.UserFlowProperties;
import com.bottleup.backend.dto.user.UserDto;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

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
        return JWT.create()
                .withIssuer(dto.getLogin())
                .withIssuedAt(now)
                .withExpiresAt(expirationDate)
                .withClaim(userFlowProperties.getUserClaim(), dto.getTelegramId())
                .sign(signingAlgorithm);
    }

    public Authentication validateToken(String token) {
        JWTVerifier jwtVerifier = JWT.require(signingAlgorithm).build();
        DecodedJWT decodedJWT = jwtVerifier.verify(token);

        UserDto userDto = UserDto.builder()
                .login(decodedJWT.getIssuer())
                .telegramId(decodedJWT.getClaim(userFlowProperties.getUserClaim()).asLong())
                .name(decodedJWT.getClaim(userFlowProperties.getUserClaim()).asString())
                .build();
        online.put(decodedJWT.getIssuer(), 0L);
        return new UsernamePasswordAuthenticationToken(userDto, null, Collections.emptyList());
    }

    public Long getOnline() {
        return online.estimatedSize();
    }
}
