package com.bottleup.backend.configs.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.Map;

@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsProperties {

    private Map<String, String> allowedHosts;
    private Duration maxAge;
}
