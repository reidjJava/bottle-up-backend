package com.bottleup.backend.repositories.converter;

import org.jetbrains.annotations.NotNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

import java.util.List;
import java.util.stream.Collectors;

@WritingConverter
public class LongListToStringConverter implements Converter<List<Long>, String> {

    private static final String DELIMITER = ",";

    @Override
    public String convert(@NotNull List<Long> source) {
        if (source.isEmpty()) {
            return "";
        }
        return source.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(DELIMITER));
    }
}

