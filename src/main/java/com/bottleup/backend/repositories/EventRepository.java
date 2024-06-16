package com.bottleup.backend.repositories;

import com.bottleup.backend.entities.Event;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface EventRepository extends ReactiveCrudRepository<Event, Long> {

    Mono<Event> findByUserIdAndEventName(String userId, String eventName);

}