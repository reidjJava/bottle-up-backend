package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Upgrade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UpgradeRepository extends JpaRepository<Upgrade, Long> {

    Optional<Upgrade> findFirstByOrderByUpgradeIdAsc();

    Optional<Upgrade> findFirstByUpgradeIdGreaterThanOrderByUpgradeId(Long upgradeId);
}
