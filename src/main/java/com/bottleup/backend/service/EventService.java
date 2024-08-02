package com.bottleup.backend.service;

import com.bottleup.backend.dto.earn.EventDto;
import com.bottleup.backend.entities.Event;
import com.bottleup.backend.mappers.EventMapper;
import com.bottleup.backend.repositories.EventRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;

    private final EventMapper eventMapper;

    public Mono<EventDto> createEvent(Long userId, Long earnId, Duration duration) {
        return eventRepository.findByUserIdAndEarnId(userId, earnId)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(existingEvent -> {
                    EventDto existingEventDto = eventMapper.toEventDto(existingEvent);
                    return Mono.just(existingEventDto);
                })
                .switchIfEmpty(
                        Mono.defer(() -> {
                            EventDto eventDto = EventDto.builder()
                                    .userId(userId)
                                    .earnId(earnId)
                                    .createdTime(LocalDateTime.now())
                                    .completionTime(LocalDateTime.now().plus(duration))
                                    .build();
                            Event event = eventMapper.toEvent(eventDto);
                            return eventRepository.save(event)
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .map(savedEvent -> eventDto);
                        })
                );
    }

    public Mono<EventDto> createOrUpdateEvent(Long userId, Long earnId, Duration duration) {
        return eventRepository.findByUserIdAndEarnId(userId, earnId)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(existingEvent -> {
                    existingEvent.setCreatedTime(LocalDateTime.now());
                    existingEvent.setCompletionTime(LocalDateTime.now().plus(duration));
                    return eventRepository.save(existingEvent)
                            .subscribeOn(Schedulers.boundedElastic())
                            .map(savedEvent -> eventMapper.toEventDto(existingEvent));
                })
                .switchIfEmpty(
                        Mono.defer(() -> {
                            EventDto newEventDto = EventDto.builder()
                                    .userId(userId)
                                    .earnId(earnId)
                                    .createdTime(LocalDateTime.now())
                                    .completionTime(LocalDateTime.now().plus(duration))
                                    .build();
                            Event newEvent = eventMapper.toEvent(newEventDto);
                            return eventRepository.save(newEvent)
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .map(savedEvent -> newEventDto);
                        })
                );
    }

    public Mono<Boolean> isEventCompleted(Long userId, Long earnId) {
        return eventRepository.findByUserIdAndEarnId(userId, earnId)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(event -> Mono.just(event.getCompletionTime().isBefore(LocalDateTime.now())))
                .switchIfEmpty(Mono.just(false));
    }

    public Mono<Boolean> isEventCompletedOrDefaultTrue(Long userId, Long earnId) {
        return eventRepository.findByUserIdAndEarnId(userId, earnId)
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(event -> Mono.just(event.getCompletionTime().isBefore(LocalDateTime.now())))
                .switchIfEmpty(Mono.just(true));
    }
}
