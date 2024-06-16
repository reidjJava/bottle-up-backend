package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Event;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface EventRepository extends ReactiveCrudRepository<Event, Long> {

    @Query("SELECT * FROM events WHERE user_id = :userId AND earn_id = :earnId")
    Mono<Event> findByUserIdAndEarnId(Long userId, Long earnId);
}