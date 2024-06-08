package com.bottleup.backend.service;

import com.bottleup.backend.configs.properties.TelegramProperties;
import com.bottleup.backend.dto.earn.EarnResponseResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class EarnService {

    private HttpClient httpClient;

    private final ObjectMapper objectMapper;

    private final TelegramProperties telegramProperties;

    public EarnResponseResult isSubscribed(Long telegramId, String channelId) {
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
                return new EarnResponseResult("member".equals(status) || "administrator".equals(status) || "creator".equals(status));
            }
        } catch (IOException | InterruptedException e) {
            log.error(e.getMessage());
            Thread.currentThread().interrupt();
        }

        return new EarnResponseResult(false);
    }
}
