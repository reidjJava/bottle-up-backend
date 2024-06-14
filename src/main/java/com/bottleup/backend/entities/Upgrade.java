package com.bottleup.backend.entities;

import jakarta.persistence.*;
import lombok.*;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "upgrades", indexes = {
        @Index(name = "name_index_upgrades", columnList = "name"),
        @Index(name = "id_index_upgrades", columnList = "id")
})

@Entity
public class Upgrade {

    @Id
    @Column(name = "id")
    private Long upgradeId;

    @Column
    private String name;

    @Column(nullable = false)
    private Float price;

    @Column(name = "mining_speed")
    private Float miningSpeed;
}
