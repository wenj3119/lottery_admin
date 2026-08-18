package com.lottery.admin.common.api;

import java.time.Instant;
import java.util.UUID;

public record ApiResponse<T>(String code, String message, T data, String requestId, Instant timestamp) {
    public static <T> ApiResponse<T> success(T data, String requestId) {
        return new ApiResponse<>("SUCCESS", "success", data, requestId, Instant.now());
    }
    public static ApiResponse<Void> success(String requestId) { return success(null, requestId); }
    public static <T> ApiResponse<T> error(String code, String message, String requestId) {
        return new ApiResponse<>(code, message, null, requestId, Instant.now());
    }
    public static <T> ApiResponse<T> error(String code, String message, T data, String requestId) {
        return new ApiResponse<>(code, message, data, requestId, Instant.now());
    }
    public static String fallbackRequestId() { return UUID.randomUUID().toString(); }
}
