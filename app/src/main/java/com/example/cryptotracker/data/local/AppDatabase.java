package com.example.cryptotracker.data.local;

import androidx.room.Database;
import androidx.room.RoomDatabase;

import com.example.cryptotracker.data.local.entity.CoinEntity;
import com.example.cryptotracker.data.local.entity.FavoriteCoinEntity;

@Database(
        entities = {CoinEntity.class, FavoriteCoinEntity.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public static final String NAME = "crypto_tracker.db";

    public abstract CoinDao coinDao();

    public abstract FavoriteDao favoriteDao();
}
