package com.example.cryptotracker.domain.usecase;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.repository.CoinRepository;

import java.util.List;

import javax.inject.Inject;

public class GetWatchlistUseCase {

    private final CoinRepository repository;

    @Inject
    public GetWatchlistUseCase(CoinRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public LiveData<List<Coin>> execute() {
        return repository.getWatchlist();
    }
}
