package com.bottleup.backend.configs;

import com.bottleup.backend.repositories.converter.LongListToStringConverter;
import com.bottleup.backend.repositories.converter.StringToLongListConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions;
import org.springframework.data.r2dbc.dialect.PostgresDialect;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class R2dbcConfiguration {

    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new LongListToStringConverter());
        converters.add(new StringToLongListConverter());
        System.out.println(33333);
        return R2dbcCustomConversions.of(PostgresDialect.INSTANCE, converters);
    }
}
