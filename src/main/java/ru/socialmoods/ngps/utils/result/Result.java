package ru.socialmoods.ngps.utils.result;

import java.util.Objects;

public class Result<T> {

    private final boolean success;
    private final T reason;

    private Result(boolean success, T reason) {
        this.success = success;
        this.reason = Objects.requireNonNull(reason);
    }

    public boolean success() {
        return this.success;
    }

    public T reason() {
        return this.reason;
    }

    public static <T> Result<T> success(T reason) {
        return new Result<>(true, reason);
    }

    public static <T> Result<T> failure(T reason) {
        return new Result<>(false, reason);
    }
}
