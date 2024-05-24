package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Builder;

@Builder
public record UserCredentialsDto(@JsonProperty("telegram_id") Long telegramId) { }
