package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.TelegramProperties;
import com.bottleup.backend.dto.earn.EarnDto;
import com.bottleup.backend.dto.earn.EarnResponseResult;
import com.bottleup.backend.dto.earn.TaskDto;
import com.bottleup.backend.entities.Earn;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.mappers.EarnMapper;
import com.bottleup.backend.repositories.EarnRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    public EarnResponseResult checkTask(TaskDto taskDto) {
        User user = userService.getCurrentUserOrThrow();

        if (user.getCompleteEarns().stream().anyMatch(earn -> Objects.equals(earn.getId(), taskDto.taskId()))) {
            return new EarnResponseResult(true);
        }

        return switch (taskDto.taskType()) {
            case SUBSCRIBE_CHANNEL -> isSubscribed(taskDto.telegramId(), taskDto.channelId());
            case INVITE_FRIENDS -> inviteFriends(taskDto.taskId());
            default -> new EarnResponseResult(false);
        };
    }

    public List<EarnDto> earnList() {
        return earnRepository.findAll().stream().map(earnMapper::toEarnDto).toList();
    }

    private EarnResponseResult isSubscribed(Long telegramId, String channelId) {
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().build();
        }

        String url = String.format(
                "%s%s/getChatMember?chat_id=%s&user_id=%d",
                telegramProperties.getApiUrl(),
                telegramProperties.getBotToken(),
                channelId,
                telegramId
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
                return new EarnResponseResult(isSubscribed);
            }
        } catch (IOException | InterruptedException e) {
            log.error(e.getMessage());
            Thread.currentThread().interrupt();
        }

        return new EarnResponseResult(false);
    }

    private EarnResponseResult inviteFriends(Long taskId) {
        User user = userService.getCurrentUserOrThrow();
        int invitedFriends = userService.countByFollowingCode();
        Optional<Earn> earnOptional = earnRepository.findById(taskId);
        if (earnOptional.isPresent()) {
            Earn earn = earnOptional.get();
            boolean success = invitedFriends >= earn.getRequiredCount();
            user.setTokenBalance(user.getTokenBalance() + earn.getReward());
            user.getCompleteEarns().add(earn);
            userService.save(user);
            return new EarnResponseResult(success);
        } else {
            throw new WebAppException("Task not found", HttpStatus.NOT_FOUND);
        }
    }
}
