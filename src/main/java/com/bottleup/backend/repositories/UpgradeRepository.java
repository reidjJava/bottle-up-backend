package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Upgrade;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UpgradeRepository extends ReactiveCrudRepository<Upgrade, Long> {

    Mono<Upgrade> findFirstByOrderByUpgradeIdAsc();

    Mono<Upgrade> findFirstByUpgradeIdGreaterThanOrderByUpgradeId(Long upgradeId);
}
