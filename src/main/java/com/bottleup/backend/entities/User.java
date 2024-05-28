package com.bottleup.backend.entities;

import com.bottleup.backend.dto.upgrade.Upgrade;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")

@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @Column(name = "telegram_id")
    private Long telegramId;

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
    private double tokenBalance = 0;

    @Column
    private double bottles = 0;

    @Enumerated(value = EnumType.STRING)
    @Column(length = 16, columnDefinition = "VARCHAR(16)")
    private Upgrade upgrade = Upgrade.HOMELESS;
}
