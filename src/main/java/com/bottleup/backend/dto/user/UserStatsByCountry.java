package com.bottleup.backend.dto.user;

public record UserStatsByCountry(
        String countryCode,
        int userCount
) {
}
