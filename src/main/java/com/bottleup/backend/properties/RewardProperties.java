package com.bottleup.backend.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "reward")
public class RewardProperties {
    private float rewardPercentage;
    private float baseMiningReward;
    private long maxHoursForReward;
    private float thirdTierRewardPercentage;
    private float premiumUserTokenRewardBalance;
    private float nonPremiumUserTokenRewardBalance;
    private float tonReward;
}
