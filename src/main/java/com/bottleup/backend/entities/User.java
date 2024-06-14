package com.bottleup.backend.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users", indexes = {
        @Index(name = "following_code_index", columnList = "following_code"),
        @Index(name = "token_balance_index", columnList = "token_balance"),
})
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @Column(name = "telegram_id")
    private String telegramId;

    @Column
    private String login;

    @Column
    private String ip;

    @Column(name = "country_code")
    private String countryCode;

    @Column(name = "following_code", length = 8)
    private String followingCode;

    @Column(name = "invitation_code", length = 8, nullable = false)
    private String invitationCode;

    @Column(name = "registration_date", nullable = false)
    private Date registrationDate;

    @Column(name = "token_balance")
    private double tokenBalance;

    @Column
    private double bottles;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "upgrade_id")
    private Upgrade upgrade;

    @Column(name = "last_claim_time")
    private Date lastClaimTime;

    @Column(name = "referrer_claimed_bottles")
    private double referrerClaimedBottles;

    @Column(name = "complete_earns")
    @ManyToMany(
            cascade = CascadeType.ALL,
            fetch = FetchType.EAGER
    )
    private List<Earn> completeEarns;
}
