package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.TelegramProperties;
import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.EarnRepository;
import com.bottleup.backend.repositories.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class EarnService {

    private HttpClient httpClient;

    private final ObjectMapper objectMapper;

    private final TelegramProperties telegramProperties;

    private final UserService userService;

    private final EarnRepository earnRepository;

    private final UserRepository userRepository;

    public Mono<UserInfo> checkTask(TaskDto taskDto) {
        return userService.getCurrentUserOrThrow()
                .flatMap(user ->
                        // Проверяем, выполнено ли задание пользователем через репозиторий
                        userRepository.isTaskCompletedByUser(user.getId(), taskDto.taskId())
                                .flatMap(isCompleted -> {
                                    if (isCompleted) {
                                        return userService.getUserInfo();
                                    }

                                    // Если задание не выполнено, выполняем соответствующую задачу
                                    return switch (taskDto.taskType()) {
                                        case SUBSCRIBE_CHANNEL -> isSubscribed(user, taskDto);
                                        case INVITE_FRIENDS -> inviteFriends(user, taskDto.taskId());
                                        case FOLLOW_LINK -> followLink(user, taskDto);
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

                    return userRepository.save(user).then(userService.getUserInfo());
                }).subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<UserInfo> isSubscribed(User user, TaskDto taskDto) {
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().build();
        }

        System.out.println("taskdto " + taskDto.taskId());

        return earnRepository.findById(taskDto.taskId())
                .switchIfEmpty(Mono.error(new WebAppException("Task not found", HttpStatus.NOT_FOUND)))
                .flatMap(earn -> {
                    String url = String.format(
                            "%s%s/getChatMember?chat_id=%s&user_id=%s",
                            telegramProperties.getApiUrl(),
                            telegramProperties.getBotToken(),
                            earn.getChannelId(),
                            user.getTelegramId()
                    );
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(url))
                            .GET()
                            .build();

                    return Mono.fromFuture(httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()))
                            .flatMap(response -> {
                                if (response.statusCode() == 200) {
                                    try {
                                        JsonNode jsonNode = objectMapper.readTree(response.body());
                                        String status = jsonNode.path("result").path("status").asText();
                                        boolean isSubscribed = "member".equals(status) || "administrator".equals(status) || "creator".equals(status);

                                        if (isSubscribed) {
                                            System.out.println("earn id2 " + earn.getId());

                                            user.setTokenBalance(user.getTokenBalance() + earn.getReward());
                                            user.getCompleteEarns().add(earn.getId());

                                            return userRepository.save(user)
                                                    .flatMap(savedUser -> {
                                                        // Сохраните связь между пользователем и выполненным заданием в user_complete_earns
                                                        return userRepository.insertUserCompleteEarn(savedUser.getId(), earn.getId())
                                                                .then(userService.getUserInfo());
                                                    });
                                        } else {
                                            return Mono.error(new WebAppException("Subscribe to the channel", HttpStatus.NOT_FOUND));
                                        }
                                    } catch (Exception e) {
                                        log.error(e.getMessage(), e);
                                        return Mono.error(new WebAppException("Failed to process subscription check", HttpStatus.INTERNAL_SERVER_ERROR));
                                    }
                                } else {
                                    return Mono.error(new WebAppException("Failed to check subscription", HttpStatus.BAD_REQUEST));
                                }
                            });
                }).subscribeOn(Schedulers.boundedElastic());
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
                                    .then(userService.getUserInfo());
                        })).subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<List<EarnDto>> earnList() {
        return userService.getCurrentUserOrThrow()
                .flatMapMany(user -> earnRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                        .map(earn -> EarnDto.builder()
                                .id(earn.getId())
                                .title(earn.getTitle())
                                .isCompleted(user.getCompleteEarns() != null && user.getCompleteEarns()
                                        .stream()
                                        .anyMatch(earnCompleted -> earnCompleted.equals(earn.getId())))
                                .reward(earn.getReward())
                                .platform(earn.getPlatform())
                                .followLink(earn.getFollowLink())
                                .taskType(earn.getTaskType())
                                .build()
                        ))
                .collectList()
                .subscribeOn(Schedulers.boundedElastic());
    }
}
