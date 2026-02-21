package com.projectj.projectj_java.shared.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiReturn<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiReturn<T> ok(String message, T data) {
        return ApiReturn.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiReturn<T> error(String message) {
        return ApiReturn.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
