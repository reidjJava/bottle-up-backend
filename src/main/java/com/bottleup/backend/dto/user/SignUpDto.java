package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import lombok.Builder;

@Builder
public record SignUpDto(
        String name,
        String login,
        @JsonProperty("telegram_id")
        String telegramId,
        @Nullable
        @JsonProperty("following_code")
        String followingCode,
        @JsonProperty("is_premium")
        boolean isPremium
) { }
