package com.bottleup.backend.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Table(name = "upgrades")
@Entity
public class Upgrade {

    @Id
    @Column(name = "id")
    private String upgradeId;

    @Column(nullable = false)
    private Float price;
}
