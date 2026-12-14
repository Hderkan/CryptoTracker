package com.example.cryptotracker.data.local;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.cryptotracker.data.local.entity.FavoriteCoinEntity;

import java.util.List;

/** Access to the watchlist. Non-LiveData methods are blocking; call them off the main thread. */
@Dao
public interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY market_cap DESC")
    @NonNull
    LiveData<List<FavoriteCoinEntity>> observeAll();

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    @NonNull
    LiveData<Boolean> observeIsFavorite(@NonNull String id);

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    boolean exists(@NonNull String id);

    @Query("SELECT id FROM favorites")
    @NonNull
    List<String> getAllIds();

    @Query("SELECT * FROM favorites WHERE id = :id")
    @Nullable
    FavoriteCoinEntity getById(@NonNull String id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(@NonNull FavoriteCoinEntity favorite);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(@NonNull List<FavoriteCoinEntity> favorites);

    @Query("DELETE FROM favorites WHERE id = :id")
    void deleteById(@NonNull String id);
}
