package com.bottleup.backend.dto.leader_board;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record LeaderBoardDto(
        String name,
        @JsonProperty("token_balance")
        double tokenBalance,
        String league
) {
}
