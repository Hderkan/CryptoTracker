package com.example.cryptotracker.data.local;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.example.cryptotracker.data.local.entity.CoinEntity;

import java.util.List;

/** Access to the cached market list. All methods are blocking; call them off the main thread. */
@Dao
public abstract class CoinDao {

    @Query("SELECT * FROM coins ORDER BY market_cap DESC")
    @NonNull
    public abstract List<CoinEntity> getAll();

    @Query("SELECT * FROM coins WHERE id = :id")
    @Nullable
    public abstract CoinEntity getById(@NonNull String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public abstract void insertAll(@NonNull List<CoinEntity> coins);

    @Query("DELETE FROM coins")
    public abstract void clear();

    /** Atomically swaps the cache so readers never observe an empty or half-written table. */
    @Transaction
    public void replaceAll(@NonNull List<CoinEntity> coins) {
        clear();
        insertAll(coins);
    }
}
