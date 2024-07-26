package com.bottleup.backend.dto.earn;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record EarnDto(
        Long id,
        String title,
        double reward,
        @JsonProperty("task_type")
        TaskType taskType,
        String platform,
        @JsonProperty("follow_link")
        String followLink,
        @JsonProperty("is_completed")
        boolean isCompleted,
        String category,
        String description
) { }
