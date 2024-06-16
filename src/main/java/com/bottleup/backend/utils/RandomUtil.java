package com.bottleup.backend.utils;

import java.util.Random;

public class RandomUtil {
    private static final Random random = new Random();

    public static int deleteLoginId() {
        return random.nextInt(2_000_000);
    }
}
