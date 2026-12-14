package com.example.cryptotracker.di;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public final class AppModule {

    private static final int IO_THREAD_COUNT = 4;

    private AppModule() {
    }

    @Provides
    @Singleton
    @IoExecutor
    static Executor provideIoExecutor() {
        return Executors.newFixedThreadPool(IO_THREAD_COUNT);
    }
}
