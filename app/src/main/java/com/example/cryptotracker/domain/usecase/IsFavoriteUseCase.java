package com.example.cryptotracker.domain.usecase;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.cryptotracker.domain.repository.CoinRepository;

import javax.inject.Inject;

public class IsFavoriteUseCase {

    private final CoinRepository repository;

    @Inject
    public IsFavoriteUseCase(CoinRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public LiveData<Boolean> execute(@NonNull String coinId) {
        return repository.isFavorite(coinId);
    }
}
