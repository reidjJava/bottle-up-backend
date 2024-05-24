package com.bottleup.backend.dto.user;

import lombok.Builder;

@Builder
public record UserCredentialsDto(
        Long telegramId
) { }
