package com.bottleup.backend.utils;

import com.google.common.hash.Hashing;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;

public class StringUtils {

    @NotNull
    public static String createInvitationCode(String text) {
        return org.apache.commons.lang3.StringUtils.left(hash(text), 8);
    }

    @NotNull
    public static String hash(String text) {
        return Hashing.sha256()
                .hashString(text, StandardCharsets.UTF_8)
                .toString();
    }
}
