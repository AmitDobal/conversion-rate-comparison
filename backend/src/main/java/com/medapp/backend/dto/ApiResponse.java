package com.medapp.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Generic API Response wrapper")
public class ApiResponse<T> {

    @Schema(description = "Response status", example = "SUCCESS")
    private String status;

    @Schema(description = "Response message", example = "Data retrieved successfully")
    private String message;

    @Schema(description = "Response data")
    private T data;

    @Schema(description = "Timestamp of response")
    private LocalDateTime timestamp;

    @Schema(description = "Error details if any")
    private String error;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .status("SUCCESS")
                .message("Data retrieved successfully")
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .status("SUCCESS")
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .status("ERROR")
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static <T> ApiResponse<T> error(String message, String error) {
        return ApiResponse.<T>builder()
                .status("ERROR")
                .message(message)
                .error(error)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
