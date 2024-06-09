package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

@Builder
public record UserInfo(
        String login,
        String name,
        @JsonProperty("telegram_id")
        String telegramId,
        @JsonProperty("token_balance")
        double tokenBalance,
        double bottles,
        @JsonProperty("invitation_code")
        String invitationCode,
        int rank,
        String league,
        @JsonProperty("referrer_claimed_bottles")
        double referrerClaimedBottles
) { }
