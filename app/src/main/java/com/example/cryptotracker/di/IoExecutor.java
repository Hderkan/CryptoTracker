package com.example.cryptotracker.di;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import javax.inject.Qualifier;

/** Qualifies the {@link java.util.concurrent.Executor} used for disk and network work. */
@Qualifier
@Retention(RetentionPolicy.RUNTIME)
public @interface IoExecutor {
}
