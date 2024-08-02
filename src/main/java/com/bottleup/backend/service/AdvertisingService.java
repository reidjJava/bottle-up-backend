package com.bottleup.backend.service;

import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdvertisingService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final EventService eventService;

    public Mono<Boolean> checkAssignReward(TaskDto taskDto) {
        return userService.getCurrentUserOrThrow()
                .flatMap(user -> eventService.isEventCompletedOrDefaultTrue(user.getId(), taskDto.taskId()));
    }

    public Mono<UserInfo> assignReward(TaskDto taskDto) {
        return userService.getCurrentUserOrThrow()
                .flatMap(user -> eventService.createOrUpdateEvent(user.getId(), taskDto.taskId(), Duration.ofMinutes(5))
                        .flatMap(event -> {
                            user.setTokenBalance(user.getTokenBalance() + 1);
                            return userRepository.save(user)
                                    .then(userService.getUserInfo());
                        }));
    }
}
