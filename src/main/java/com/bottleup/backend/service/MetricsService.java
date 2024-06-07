package com.bottleup.backend.service;

import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import io.prometheus.client.Supplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsService {

    private final UserRepository userRepository;
    private final UserAuthProvider userAuthProvider;

    public String collectMetrics() {
        StringBuilder builder = new StringBuilder();
        try {
            raw(builder, "online", userAuthProvider::getOnline);
            raw(builder, "registrations", userRepository::count);
            raw(builder, "registrations_referral", userRepository::countUsersByFollowingCodeIsNotNull);
            return builder.toString();
        } catch (Exception e) {
            log.error("Error while scrap metrics", e);
            throw new WebAppException("Failed to write metrics", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void raw(StringBuilder builder, String key, Supplier<Object> value) {
        builder
                .append(key)
                .append(' ')
                .append(value.get().toString())
                .append('\n');
    }

    private void raws(StringBuilder builder, String title, String detail, List<Map<String, Object>> source) {
        String[] metrics = flat(source);

        for (int i = 0; i < metrics.length - 1; i += 2) {
            builder
                    .append(title)
                    .append('{')
                    .append(detail)
                    .append("=\"")
                    .append(metrics[i])
                    .append("\"} ")
                    .append(metrics[i + 1])
                    .append('\n');
        }
    }

    private String[] flat(List<Map<String, Object>> source) {
        return source.stream()
                .map(Map::values)
                .map(ArrayList::new)
                .flatMap(List::stream)
                .map(Object::toString)
                .toArray(String[]::new);
    }
}
