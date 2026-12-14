package com.example.cryptotracker.di;

import com.example.cryptotracker.data.repository.CoinRepositoryImpl;
import com.example.cryptotracker.domain.repository.CoinRepository;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract CoinRepository bindCoinRepository(CoinRepositoryImpl impl);
}
