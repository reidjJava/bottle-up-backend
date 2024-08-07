package com.bottleup.backend.entities;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "daily_rewards")
public class DailyReward {

    @Id
    private Long id;

    @Column
    private Float reward;

    @Column
    private String icon;
}
