package com.example.cryptotracker.domain.model;

/**
 * Failure categories the domain can report. The presentation layer maps each one to a
 * localized, user-facing message, keeping string resources out of the data layer.
 */
public enum ErrorType {
    /** No connectivity or the request timed out. */
    NETWORK,
    /** The API rejected the request with HTTP 429 (too many requests). */
    RATE_LIMIT,
    /** The API answered with another non-successful HTTP status. */
    SERVER,
    /** The requested item does not exist remotely or in the local cache. */
    NOT_FOUND,
    UNKNOWN
}
