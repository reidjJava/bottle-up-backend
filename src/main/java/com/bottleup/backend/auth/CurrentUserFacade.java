package com.bottleup.backend.auth;

import com.bottleup.backend.dto.user.UserDto;
import com.bottleup.backend.exception.WebAppException;
import com.google.common.base.Strings;
import jakarta.annotation.Nullable;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserFacade implements IUserFacade {

    @Override
    public @Nullable UserDto getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDto userDto) {
            return userDto;
        }
        return null;
    }

    @Override
    public @NotNull Long getTelegramIdOrThrow() throws WebAppException {
        UserDto userDto = getUser();
        if (userDto == null || Strings.isNullOrEmpty(userDto.getLogin())) {
            throw new WebAppException("User not authorized", HttpStatus.UNAUTHORIZED);
        }
        return userDto.getTelegramId();
    }
}
