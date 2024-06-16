package com.bottleup.backend.service;

import com.bottleup.backend.entities.Event;
import com.bottleup.backend.repositories.EventRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    public Mono<Event> createEvent(String userId, String eventName, Duration duration) {
        Event event = new Event();
        event.setUserId(userId);
        event.setEventName(eventName);
        event.setCreatedTime(LocalDateTime.now());
        event.setCompletionTime(LocalDateTime.now().plus(duration));
        return eventRepository.save(event);
    }

    public Mono<Boolean> checkEventDone(String userId, String eventName) {
        return eventRepository.findByUserIdAndEventName(userId, eventName)
                .flatMap(event -> Mono.just(event.getCompletionTime().isBefore(LocalDateTime.now())))
                .switchIfEmpty(Mono.just(false));
    }
}
