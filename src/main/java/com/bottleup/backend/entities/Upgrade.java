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
@Table(name = "upgrades")
public class Upgrade {

    @Id
    @Column("id")
    private Long upgradeId;

    @Column
    private String name;

    @Column()
    private Float price;

    @Column("mining_speed")
    private Float miningSpeed;
}
