package com.bottleup.backend.dto;

public record EventRequest(
        String userId, String eventName
) {
}