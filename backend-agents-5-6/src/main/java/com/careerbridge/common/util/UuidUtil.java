package com.careerbridge.common.util;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class UuidUtil {

    private UuidUtil() {
    }

    public static UUID parseUuid(String str) {
        if (str == null || str.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(str.trim());
        } catch (IllegalArgumentException e) {
            // Converts any non-standard ID string (e.g. "demo-1785316650081") deterministically into a valid UUID
            return UUID.nameUUIDFromBytes(str.trim().getBytes(StandardCharsets.UTF_8));
        }
    }

    public static UUID parseUuidOrDefault(String str) {
        UUID parsed = parseUuid(str);
        return parsed != null ? parsed : UUID.randomUUID();
    }
}
