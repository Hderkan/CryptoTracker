package com.example.cryptotracker.domain.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;

import java.util.List;

/** Contract between the domain and data layers; the single source of truth for coin data. */
public interface CoinRepository {

    /**
     * Loads the top coins by market cap. Emits {@code LOADING} with the cached list first, then
     * {@code SUCCESS} with fresh data, or {@code ERROR} carrying the cached list as a fallback.
     */
    @NonNull
    LiveData<Resource<List<Coin>>> getMarketCoins();

    /** Loads a single coin, falling back to the local cache or watchlist when offline. */
    @NonNull
    LiveData<Resource<Coin>> getCoin(@NonNull String coinId);

    /** Observes the locally stored watchlist; works without connectivity. */
    @NonNull
    LiveData<List<Coin>> getWatchlist();

    @NonNull
    LiveData<Boolean> isFavorite(@NonNull String coinId);

    /** Adds the coin to the watchlist, or removes it if it is already there. */
    void toggleFavorite(@NonNull Coin coin);
}
