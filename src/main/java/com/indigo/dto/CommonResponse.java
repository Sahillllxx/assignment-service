package com.indigo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommonResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> CommonResponse<T> success(T data, String message) {
        return CommonResponse.<T>builder().success(true).message(message).data(data).build();
    }

    public static <T> CommonResponse<T> success(String message) {
        return CommonResponse.<T>builder().success(true).message(message).build();
    }

    public static <T> CommonResponse<T> error(String message) {
        return CommonResponse.<T>builder().success(false).message(message).data(null).build();
    }
}
