package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record UserCredentialsDto(
        String name,
        String login,
        @JsonProperty("telegram_id") String telegramId
) { }
