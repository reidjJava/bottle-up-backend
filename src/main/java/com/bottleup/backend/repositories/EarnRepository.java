package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Earn;
import org.springframework.data.domain.Sort;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface EarnRepository extends ReactiveCrudRepository<Earn, Long> {

    @Query("SELECT * FROM earns ORDER BY priority ASC")
    Flux<Earn> findAllOrderByPriorityDesc();
}
