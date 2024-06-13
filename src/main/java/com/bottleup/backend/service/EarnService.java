package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.TelegramProperties;
import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.dto.user.UserInfo;
import com.bottleup.backend.entities.Earn;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.EarnMapper;
import com.bottleup.backend.repositories.EarnRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EarnService {

    private HttpClient httpClient;

    private final ObjectMapper objectMapper;

    private final TelegramProperties telegramProperties;

    private final UserService userService;

    private final EarnRepository earnRepository;

    private final EarnMapper earnMapper;

    public UserInfo checkTask(TaskDto taskDto) {
        User user = userService.getCurrentUserOrThrow();
        if (user.getCompleteEarns().stream().anyMatch(earn -> Objects.equals(earn.getId(), taskDto.taskId()))) {
            return userService.getUserInfo();
        }

        return switch (taskDto.taskType()) {
            case SUBSCRIBE_CHANNEL -> isSubscribed(taskDto);
            case INVITE_FRIENDS -> inviteFriends(taskDto.taskId());
            case FOLLOW_LINK -> followLink(taskDto);
        };
    }

    public List<EarnDto> earnList() {
        User user = userService.getCurrentUserOrThrow();
        return earnRepository.findAll().stream()
                .map(earn -> EarnDto.builder()
                        .id(earn.getId())
                        .title(earn.getTitle())
                        .isCompleted(user.getCompleteEarns()
                                .stream()
                                .anyMatch(earnCompleted -> earnCompleted.getId().equals(earn.getId())))
                        .reward(earn.getReward())
                        .platform(earn.getPlatform())
                        .followLink(earn.getFollowLink())
                        .taskType(earn.getTaskType())
                        .build()
                ).toList();
    }

    private UserInfo followLink(TaskDto taskDto) {
        User user = userService.getCurrentUserOrThrow();
        Optional<Earn> earnOptional = earnRepository.findById(taskDto.taskId());

        if (earnOptional.isPresent()) {
            Earn earn = earnOptional.get();

            user.setTokenBalance(user.getTokenBalance() + earn.getReward());
            user.getCompleteEarns().add(earn);

            userService.save(user);

            return userService.getUserInfo();
        } else {
            throw new WebAppException("Task not found", HttpStatus.NOT_FOUND);
        }
    }

    private UserInfo isSubscribed(TaskDto taskDto) {
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().build();
        }

        User user = userService.getCurrentUserOrThrow();
        Optional<Earn> earnOptional = earnRepository.findById(taskDto.taskId());

        if (earnOptional.isEmpty()) {
            throw new WebAppException("Task not found", HttpStatus.NOT_FOUND);
        }

        Earn earn = earnOptional.get();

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

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                String responseBody = response.body();
                JsonNode jsonNode = objectMapper.readTree(responseBody);
                String status = jsonNode.path("result").path("status").asText();
                boolean isSubscribed = "member".equals(status) || "administrator".equals(status) || "creator".equals(status);
                if (isSubscribed) {
                    user.setTokenBalance(user.getTokenBalance() + earn.getReward());
                    user.getCompleteEarns().add(earn);

                    userService.save(user);

                    return userService.getUserInfo();
                }
            } else {
                throw new WebAppException("Subscribe to the channel", HttpStatus.NOT_FOUND);
            }
        } catch (IOException | InterruptedException e) {
            log.error(e.getMessage());
            Thread.currentThread().interrupt();
        }

        return userService.getUserInfo();
    }

    private UserInfo inviteFriends(Long taskId) {
        User user = userService.getCurrentUserOrThrow();
        int invitedFriends = userService.countByFollowingCode();
        Optional<Earn> earnOptional = earnRepository.findById(taskId);
        if (earnOptional.isPresent()) {
            Earn earn = earnOptional.get();
            boolean success = invitedFriends >= earn.getRequiredCount();

            if (!success) {
                return userService.getUserInfo();
            }

            user.setTokenBalance(user.getTokenBalance() + earn.getReward());
            user.getCompleteEarns().add(earn);

            userService.save(user);

            return userService.getUserInfo();
        } else {
            throw new WebAppException("Task not found", HttpStatus.NOT_FOUND);
        }
    }
}
