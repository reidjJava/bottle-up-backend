package com.bottleup.backend.utils;

import com.google.common.hash.Hashing;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;

public class StringUtils {

    @NotNull
    public static String makeValidEmail(@NotNull String email) {
        return email.toLowerCase().replace(" ", "");
    }

    @NotNull
    public static String hash(String text) {
        return Hashing.sha256()
                .hashString(text, StandardCharsets.UTF_8)
                .toString();
    }

    @NotNull
    public static String createInvitationCode(String text) {
        return org.apache.commons.lang3.StringUtils.left(hash(text), 8);
    }

//    @NotNull
//    public static String blake2b256Hash(@NotNull String text) {
//        return Base64.encodeAsString(
//                new Blake2b.Blake2b256()
//                        .digest(text.getBytes(StandardCharsets.UTF_8))
//        );
//    }
}
