package com.bottleup.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String login;
    private String name;
    @JsonProperty("telegram_id")
    private Long telegramId;
    private String token;
    @Column(name = "last_claim_time")
    private Date lastClaimTime;
}
