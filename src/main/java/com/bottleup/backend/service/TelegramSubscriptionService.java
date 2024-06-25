package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.TelegramProperties;
import com.bottleup.backend.entities.User;
import com.bottleup.backend.exception.WebAppException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramSubscriptionService {

    private final TelegramProperties telegramProperties;

    private final ObjectMapper objectMapper;

    private HttpClient httpClient;

    public Mono<Boolean> checkSubscription(User user, String channelId) {
        if (httpClient == null) {
            httpClient = HttpClient.newBuilder().build();
        }

        String url = String.format(
                "%s%s/getChatMember?chat_id=%s&user_id=%s",
                telegramProperties.getApiUrl(),
                telegramProperties.getBotToken(),
                channelId,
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
                            return Mono.just(isSubscribed);
                        } catch (Exception e) {
                            log.error(e.getMessage(), e);
                            return Mono.error(new WebAppException("Failed to process subscription check", HttpStatus.INTERNAL_SERVER_ERROR));
                        }
                    } else {
                        return Mono.error(new WebAppException("Failed to check subscription", HttpStatus.BAD_REQUEST));
                    }
                });
    }
}
