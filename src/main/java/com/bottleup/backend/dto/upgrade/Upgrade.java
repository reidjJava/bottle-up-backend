package com.bottleup.backend.dto.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Upgrade {
    HOMELESS(10),
    BEGINNER(20),
    STUDENT(30),
    ;

    private final int price;
}
