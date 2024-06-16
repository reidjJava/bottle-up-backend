package com.bottleup.backend.repositories.converter;

import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ReadingConverter
public class StringToLongListConverter implements Converter<String, List<Long>> {

    private static final String DELIMITER = ",";

    @Override
    public List<Long> convert(@NotNull String source) {
        if (source.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(source.split(DELIMITER))
                .map(Long::valueOf)
                .collect(Collectors.toList());
    }
}
