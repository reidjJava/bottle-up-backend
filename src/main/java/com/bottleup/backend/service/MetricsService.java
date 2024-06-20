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
                        raw("registrations_referral", userRepository.countUsersByFollowingCodeIsNotNull())
//                        raws("countries_list", "country", extractCountryMetrics())
                )
                .doOnError(e -> log.error("Error while scrap metrics", e))
                .map(tuple -> String.join("", tuple.getT1(), tuple.getT2(), tuple.getT3()))
                .onErrorMap(e -> new WebAppException("Failed to write metrics", HttpStatus.INTERNAL_SERVER_ERROR));
    }


    private <T> Mono<String> raw(String key, Mono<T> valueMono) {
        return valueMono.map(value -> key + " " + value.toString() + "\n");
    }

    private Mono<String> raws(String title, String detail, Mono<List<Map<String, Object>>> sourceMono) {
        return sourceMono.flatMap(source -> {
            StringBuilder builder = new StringBuilder();
            for (Map<String, Object> map : source) {
                builder.append(title)
                        .append('{')
                        .append(detail)
                        .append("=\"")
                        .append(map.get("country"))
                        .append("\"} 1\n");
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

    private Mono<String> rawList(String key, Mono<List<String>> valueMono) {
        return valueMono.flatMap(list -> {
            StringBuilder builder = new StringBuilder();
            list.forEach(countryCode -> {
                builder.append(key)
                        .append("{country=\"")
                        .append(countryCode)
                        .append("\"} 1\n");
            });
            return Mono.just(builder.toString());
        });
    }

//    private Mono<List<Map<String, Object>>> extractCountryMetrics() {
//        return userRepository.findAllByCountryCode()
//                .map(countryCode -> {
//                    Map<String, Object> map = new HashMap<>();
//                    map.put("country_code", countryCode);
//                    return map;
//                })
//                .collectList();
//    }
}
