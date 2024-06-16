package com.bottleup.backend.auth;

import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.exception.WebAppException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import reactor.core.publisher.Mono;

public interface IUserFacade {
    @Nullable
    Mono<UserDto> getUser();
    @Nonnull
    Mono<String> getTelegramIdOrThrow() throws WebAppException;
}
