package edu.lab;

public record Result<T>(int code, String msg, T data) {
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }
}
