package com.example.cryptotracker.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Wraps a value together with the state of the operation that produces it.
 *
 * <p>{@link Status#LOADING} and {@link Status#ERROR} may still carry data: that is the last
 * cached value, which lets the UI keep showing content while refreshing or when offline.
 */
public final class Resource<T> {

    public enum Status {LOADING, SUCCESS, EMPTY, ERROR}

    @NonNull
    private final Status status;
    @Nullable
    private final T data;
    @Nullable
    private final ErrorType errorType;

    private Resource(@NonNull Status status, @Nullable T data, @Nullable ErrorType errorType) {
        this.status = status;
        this.data = data;
        this.errorType = errorType;
    }

    @NonNull
    public static <T> Resource<T> loading(@Nullable T cachedData) {
        return new Resource<>(Status.LOADING, cachedData, null);
    }

    @NonNull
    public static <T> Resource<T> success(@NonNull T data) {
        return new Resource<>(Status.SUCCESS, data, null);
    }

    @NonNull
    public static <T> Resource<T> empty() {
        return new Resource<>(Status.EMPTY, null, null);
    }

    @NonNull
    public static <T> Resource<T> error(@NonNull ErrorType errorType, @Nullable T cachedData) {
        return new Resource<>(Status.ERROR, cachedData, errorType);
    }

    @NonNull
    public Status getStatus() {
        return status;
    }

    @Nullable
    public T getData() {
        return data;
    }

    /** Non-null only when the status is {@link Status#ERROR}. */
    @Nullable
    public ErrorType getErrorType() {
        return errorType;
    }
}
