package com.bottleup.backend;

import com.bottleup.backend.repositories.converter.LongListToStringConverter;
import com.bottleup.backend.repositories.converter.StringToLongListConverter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class ApplicationTests {

    @Test
    public void testLongListToStringConverter() {
        LongListToStringConverter longListToStringConverter = new LongListToStringConverter();
        StringToLongListConverter stringToLongListConverter = new StringToLongListConverter();

        List<Long> longList = List.of(1L, 2L, 3L);

        // Convert List<Long> to String
        String convertedString = longListToStringConverter.convert(longList);
        System.out.println("Converted string: " + convertedString);

        // Convert String back to List<Long>
        List<Long> convertedList = stringToLongListConverter.convert(convertedString);
        System.out.println("Converted list: " + convertedList);
    }
}
