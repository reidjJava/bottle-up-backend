package com.bottleup.backend.controllers;

import com.bottleup.backend.dto.earn.EventDto;
import com.bottleup.backend.dto.earn.EventRequest;
import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.service.EarnService;
import com.bottleup.backend.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping(path = "earn/v1", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class EarnController {

    private final EarnService earnService;

    private final EventService eventService;

    @PostMapping("/check_task")
    public Mono<UserInfo> checkTask(@RequestBody TaskDto taskDto) {
        return earnService.checkTask(taskDto);
    }

    @GetMapping("/list")
    public Mono<List<EarnDto>> list() {
        return earnService.earnList();
    }

    @PostMapping("/send_event")
    public Mono<EventDto> createEvent(@RequestBody EventRequest eventRequest) {
        return eventService.createEvent(eventRequest.userId(), eventRequest.earnId(), Duration.ofHours(1));
    }

    @GetMapping("/check_event_done")
    public Mono<Boolean> checkEventDone(@RequestParam(name="user_id") Long userId, @RequestParam(name="earn_id") Long earnId) {
        return eventService.isEventCompleted(userId, earnId);
    }
}


