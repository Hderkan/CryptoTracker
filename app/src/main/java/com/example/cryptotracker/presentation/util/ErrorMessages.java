package com.example.cryptotracker.presentation.util;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.cryptotracker.R;
import com.example.cryptotracker.domain.model.ErrorType;

/** Maps domain error categories to user-facing string resources. */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    @StringRes
    public static int messageFor(@Nullable ErrorType errorType) {
        if (errorType == null) {
            return R.string.error_unknown;
        }
        switch (errorType) {
            case NETWORK:
                return R.string.error_network;
            case RATE_LIMIT:
                return R.string.error_rate_limit;
            case SERVER:
                return R.string.error_server;
            case NOT_FOUND:
                return R.string.error_not_found;
            case UNKNOWN:
            default:
                return R.string.error_unknown;
        }
    }
}
