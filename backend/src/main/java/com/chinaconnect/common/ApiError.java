package com.chinaconnect.common;

import java.time.Instant;
import java.util.Map;

public record ApiError(Instant time, int status, String code, String message, Map<String, String> fields) {
    public static ApiError of(int status, String code, String message) {
        return new ApiError(Instant.now(), status, code, message, Map.of());
    }
}
