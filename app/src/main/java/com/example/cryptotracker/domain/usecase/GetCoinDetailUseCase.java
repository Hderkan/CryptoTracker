package com.example.cryptotracker.domain.usecase;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.repository.CoinRepository;

import javax.inject.Inject;

public class GetCoinDetailUseCase {

    private final CoinRepository repository;

    @Inject
    public GetCoinDetailUseCase(CoinRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public LiveData<Resource<Coin>> execute(@NonNull String coinId) {
        return repository.getCoin(coinId);
    }
}
