package com.bottleup.backend.dto.earn;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record EventDto(
        @JsonProperty("user_id")
        Long userId,
        @JsonProperty("earn_id")
        Long earnId,
        @JsonProperty("created_time")
        LocalDateTime createdTime,
        @JsonProperty("completion_time")
        LocalDateTime completionTime)
{
}
