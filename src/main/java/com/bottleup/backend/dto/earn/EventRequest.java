package com.bottleup.backend.dto.earn;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EventRequest(
        @JsonProperty("user_id")
        Long userId,
        @JsonProperty("earn_id")
        Long earnId
) {}