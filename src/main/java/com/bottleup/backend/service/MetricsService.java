package com.bottleup.backend.service;

import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsService {

    private final UserRepository userRepository;
    private final UserAuthProvider userAuthProvider;

    public Mono<String> collectMetrics() {
        return Mono.zip(
                        raw("online", userAuthProvider.getOnline()),
                        raw("registrations", userRepository.count()),
                        raw("registrations_referral", userRepository.countUsersByFollowingCodeIsNotNull()),
                        raw("total_bottles", userRepository.getTotalBottles()),
                        raw("total_token_balance", userRepository.getTotalTokenBalance())
                )
                .doOnError(e -> log.error("Error while scrap metrics", e))
                .map(tuple -> String.join(
                        "",
                        tuple.getT1(),
                        tuple.getT2(),
                        tuple.getT3(),
                        tuple.getT4(),
                        tuple.getT5()
                ))
                .onErrorMap(e -> new WebAppException("Failed to write metrics", HttpStatus.INTERNAL_SERVER_ERROR));
    }


    private <T> Mono<String> raw(String key, Mono<T> valueMono) {
        return valueMono.map(value -> key + " " + value.toString() + "\n");
    }

    private Mono<String> raws(String title, String detail, Mono<List<Map<String, Object>>> sourceMono) {
        return sourceMono.flatMap(source -> {
            String[] metrics = flat(source);
            StringBuilder builder = new StringBuilder();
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
            return Mono.just(builder.toString());
        });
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
