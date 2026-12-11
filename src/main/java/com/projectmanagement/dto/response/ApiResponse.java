package com.projectmanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        boolean success,
        int status,
        String message,
        T data,
        Object errors,
        LocalDateTime timestamp,
        String traceId) {

    public static <T> ApiResponse<T> of(HttpStatus status, String message, T data) {
        return new ApiResponse<>(true, status.value(), message, data, null,
                LocalDateTime.now(), MDC.get("traceId"));
    }

    public static ApiResponse<Void> error(HttpStatus status, String message, Object errors) {
        return new ApiResponse<>(false, status.value(), message, null, errors,
                LocalDateTime.now(), MDC.get("traceId"));
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(of(HttpStatus.OK, message, data));
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return ResponseEntity.status(HttpStatus.CREATED).body(of(HttpStatus.CREATED, message, data));
    }
}
