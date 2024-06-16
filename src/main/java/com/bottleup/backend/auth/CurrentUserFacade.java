package com.bottleup.backend.auth;

import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.exception.WebAppException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Component
public class CurrentUserFacade implements IUserFacade {

    @Nullable
    @Override
    public Mono<UserDto> getUser() {
        return ReactiveSecurityContextHolder.getContext()
                .mapNotNull(securityContext -> {
                    Authentication authentication = securityContext.getAuthentication();
                    Object principal = authentication.getPrincipal();
                    if (principal instanceof UserDto userDto) {
                        return userDto;
                    }
                    return null;
                });
    }

    @NotNull
    @Override
    public Mono<String> getTelegramIdOrThrow() throws WebAppException {
        return Objects.requireNonNull(getUser())
                .flatMap(userDto -> {
                    if (userDto == null || userDto.getTelegramId() == null) {
                        return Mono.error(new WebAppException("User not authorized", HttpStatus.UNAUTHORIZED));
                    }
                    return Mono.just(userDto.getTelegramId());
                });
    }
}
