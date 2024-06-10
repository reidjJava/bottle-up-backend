package com.bottleup.backend.dto.earn;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.annotation.Nullable;

public record TaskDto(
        @JsonProperty("task_id") Long taskId,
        @JsonProperty("channel_id") @Nullable String channelId,
        @JsonProperty("task_type") TaskType taskType,
        @JsonProperty("required_count") @Nullable Integer requiredCount,
        @JsonProperty("telegram_id") @Nullable Long telegramId
) { }
