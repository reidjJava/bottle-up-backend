package com.bottleup.backend.service;

import com.bottleup.backend.configs.UserAuthProvider;
import com.bottleup.backend.dto.user.UserStatsByCountry;
import com.bottleup.backend.exception.WebAppException;
import com.bottleup.backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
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
//                        raws("user_counts", "country_code", userRepository.countUsersByCountry())
                )
                .doOnError(e -> log.error("Error while scrap metrics", e))
                .map(tuple -> String.join(
                        "",
                        tuple.getT1(),
                        tuple.getT2(),
                        tuple.getT3(),
                        tuple.getT4(),
                        tuple.getT5()
//                        tuple.getT6()
                ))
                .onErrorMap(e -> new WebAppException("Failed to write metrics", HttpStatus.INTERNAL_SERVER_ERROR));
    }


    private <T> Mono<String> raw(String key, Mono<T> valueMono) {
        return valueMono.map(value -> key + " " + value.toString() + "\n");
    }

    private Mono<String> raws(String title, String detail, Flux<UserStatsByCountry> sourceFlux) {
        return sourceFlux.map(userStats -> {
            Map<String, Object> map = new HashMap<>();
            map.put("country_code", userStats.countryCode());
            map.put("user_count", userStats.userCount());
            return title + "{" + detail + "=\"" + map.get("country_code") + "\", user_count=" + map.get("user_count") + "}\n";
        }).collectList().map(this::flat).map(strings -> String.join("", strings));
    }

    private String[] flat(List<String> source) {
        return source.toArray(new String[0]);
    }
}
