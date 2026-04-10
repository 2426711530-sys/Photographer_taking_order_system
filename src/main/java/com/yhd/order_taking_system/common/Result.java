package com.yhd.order_taking_system.common;
import lombok.Data;

/**
 * 统一返回结果类
 */
@Data
public class Result<T> {
    private int code; // 状态码，200 表示成功
    private String message; // 返回信息
    private T data; // 返回的数据

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功时返回数据
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /**
     * 成功但无数据
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /**
     * 失败时返回错误信息
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 失败时返回错误信息 (默认 500)
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }
}

