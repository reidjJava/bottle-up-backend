package com.bottleup.backend.service;

import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.EarnRepository;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EarnService {

    private final UserService userService;

    private final EarnRepository earnRepository;

    private final UserRepository userRepository;

    private final TelegramSubscriptionService telegramSubscriptionService;

    public Mono<UserInfo> checkTask(TaskDto taskDto) {
        return userService.getCurrentUserOrThrow()
                .flatMap(user ->
                        userRepository.isTaskCompletedByUser(user.getId(), taskDto.taskId())
                                .flatMap(isCompleted -> {
                                    if (isCompleted) {
                                        return userService.getUserInfo();
                                    }

                                    return switch (taskDto.taskType()) {
                                        case SUBSCRIBE_CHANNEL -> isSubscribed(user, taskDto);
                                        case INVITE_FRIENDS -> inviteFriends(user, taskDto.taskId());
                                        case FOLLOW_LINK, OPEN_TELEGRAM_BOT, OPEN_TELEGRAM_CHANNEL -> followLink(user, taskDto);
                                        case WATCH_ADS -> null;
                                    };
                                })
                )
                .subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserInfo> followLink(User user, TaskDto taskDto) {
        return earnRepository.findById(taskDto.taskId())
                .switchIfEmpty(Mono.error(new WebAppException("Task not found", HttpStatus.NOT_FOUND)))
                .flatMap(earn -> {
                    user.setTokenBalance(user.getTokenBalance() + earn.getReward());
                    user.getCompleteEarns().add(earn.getId());

                    return userRepository.save(user)
                            .flatMap(savedUser -> userRepository
                                    .insertUserCompleteEarn(savedUser.getId(), earn.getId())
                                    .then(userService.getUserInfo()));
                }).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserInfo> isSubscribed(User user, TaskDto taskDto) {
        return earnRepository.findById(taskDto.taskId())
                .switchIfEmpty(Mono.error(new WebAppException("Task not found", HttpStatus.NOT_FOUND)))
                .flatMap(earn -> telegramSubscriptionService.checkSubscription(user, earn.getChannelId())
                        .flatMap(isSubscribed -> {
                            if (isSubscribed) {
                                user.setTokenBalance(user.getTokenBalance() + earn.getReward());
                                user.getCompleteEarns().add(earn.getId());

                                return userRepository.save(user)
                                        .flatMap(savedUser -> userRepository
                                                .insertUserCompleteEarn(savedUser.getId(), earn.getId())
                                                .then(userService.getUserInfo()));
                            } else {
                                return Mono.error(new WebAppException("Subscribe to the channel", HttpStatus.NOT_FOUND));
                            }
                        })
                ).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserInfo> inviteFriends(User user, Long taskId) {
        return userService.countByFollowingCode()
                .flatMap(invitedFriends -> earnRepository.findById(taskId)
                        .switchIfEmpty(Mono.error(new WebAppException("Task not found", HttpStatus.NOT_FOUND)))
                        .flatMap(earn -> {
                            boolean success = invitedFriends >= earn.getRequiredCount();

                            if (!success) {
                                return userService.getUserInfo();
                            }

                            user.setTokenBalance(user.getTokenBalance() + earn.getReward());
                            user.getCompleteEarns().add(earn.getId());

                            return userRepository.save(user)
                                    .flatMap(savedUser -> userRepository
                                            .insertUserCompleteEarn(savedUser.getId(), earn.getId())
                                            .then(userService.getUserInfo()));
                        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<List<EarnDto>> earnList() {
        return userService.getCurrentUserOrThrow()
                .flatMapMany(user -> earnRepository.findAllOrderByPriorityDesc()
                        .flatMap(earn -> {
                            Mono<Boolean> isCompletedMono = userRepository.isTaskCompletedByUser(user.getId(), earn.getId());
                            return isCompletedMono.map(isCompleted -> EarnDto.builder()
                                    .id(earn.getId())
                                    .title(earn.getTitle())
                                    .isCompleted(isCompleted)
                                    .reward(earn.getReward())
                                    .platform(earn.getPlatform())
                                    .followLink(earn.getFollowLink())
                                    .taskType(earn.getTaskType())
                                    .category(earn.getCategory())
                                    .description(earn.getDescription())
                                    .build());
                        }))
                .collectList()
                .subscribeOn(Schedulers.boundedElastic());
    }
}