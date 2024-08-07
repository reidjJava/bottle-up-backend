package com.bottleup.backend.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @Column("id")
    private Long id;

    @Column("name")
    private String name;

    @Column("telegram_id")
    private String telegramId;

    @Column("login")
    private String login;

    @Column("ip")
    private String ip;

    @Column("country_code")
    private String countryCode;

    @Column("following_code")
    private String followingCode;

    @Column("invitation_code")
    private String invitationCode;

    @Column("registration_date")
    private LocalDateTime registrationDate;

    @Column("token_balance")
    private Float tokenBalance;

    @Column("bottles")
    private Float bottles;

    @Column("upgrade_id")
    private Long upgradeId;

    @Column
    private Float ton;

    @Column("last_claim_time")
    private LocalDateTime lastClaimTime;

    @Column("last_upgrade_time")
    private LocalDateTime lastUpgradeTime;

    @Column("referrer_claimed_bottles")
    private Float referrerClaimedBottles;

    @Column("complete_earns")
    @Transient
    private List<Long> completeEarns = new ArrayList<>();

    @Column("last_enter")
    private Long lastEnter;

    @Column("reward_streak")
    private Integer rewardStreak;

    @Column("daily_claim_timestamp")
    private Long dailyClaimTimestamp;
}
