package com.bottleup.backend.configs.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "reward")
public class RewardProperties {
    private double rewardPercentage;
    private double baseMiningReward;
    private long maxHoursForReward;
    private double thirdTierRewardPercentage;
}
