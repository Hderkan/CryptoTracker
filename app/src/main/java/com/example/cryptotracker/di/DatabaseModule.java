package com.example.cryptotracker.di;

import android.content.Context;

import androidx.room.Room;

import com.example.cryptotracker.data.local.AppDatabase;
import com.example.cryptotracker.data.local.CoinDao;
import com.example.cryptotracker.data.local.FavoriteDao;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public final class DatabaseModule {

    private DatabaseModule() {
    }

    @Provides
    @Singleton
    static AppDatabase provideDatabase(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, AppDatabase.class, AppDatabase.NAME).build();
    }

    @Provides
    static CoinDao provideCoinDao(AppDatabase database) {
        return database.coinDao();
    }

    @Provides
    static FavoriteDao provideFavoriteDao(AppDatabase database) {
        return database.favoriteDao();
    }
}
