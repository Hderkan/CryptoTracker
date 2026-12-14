package com.example.cryptotracker.domain.usecase;

import androidx.annotation.NonNull;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.repository.CoinRepository;

import javax.inject.Inject;

public class ToggleFavoriteUseCase {

    private final CoinRepository repository;

    @Inject
    public ToggleFavoriteUseCase(CoinRepository repository) {
        this.repository = repository;
    }

    public void execute(@NonNull Coin coin) {
        repository.toggleFavorite(coin);
    }
}
