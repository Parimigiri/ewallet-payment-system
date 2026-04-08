package com.ewallet.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Standard API response envelope.
 *
 * Every endpoint returns this wrapper so clients always get a
 * consistent JSON shape:
 * {
 *   "success": true,
 *   "message": "Wallet created successfully",
 *   "data": { ... },
 *   "timestamp": "2025-03-16T10:30:00"
 * }
 *
 * @JsonInclude(NON_NULL) hides "data" when it is null (e.g. error responses).
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private final boolean success;
    private final String message;
    private final T data;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    // ---- Factory helpers so callers don't repeat builder boilerplate ----

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    public static <T> ApiResponse<T> failure(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
