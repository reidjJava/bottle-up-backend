package com.bottleup.backend.auth;

import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.exception.WebAppException;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;

public interface IUserFacade {
    @Nullable
    UserDto getUser();
    @Nonnull
    String getTelegramIdOrThrow() throws WebAppException;
}
