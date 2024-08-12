package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import org.springframework.data.relational.core.mapping.Column;

import java.util.Date;

@Builder
public record UserInfo(
        String login,
        String name,
        @JsonProperty("telegram_id")
        String telegramId,
        @JsonProperty("token_balance")
        Float tokenBalance,
        Float bottles,
        @JsonProperty("invitation_code")
        String invitationCode,
        int rank,
        String league,
        @JsonProperty("referrer_claimed_bottles")
        Float referrerClaimedBottles,
        @JsonProperty("last_claim_time")
        Date lastClaimTime,
        @JsonProperty("mining_speed")
        Float miningSpeed,
        Float ton,
        @JsonProperty("reward_streak")
        Integer rewardStreak,
        @JsonProperty("is_daily_claim_reward")
        Boolean isDailyClaimReward
) { }
