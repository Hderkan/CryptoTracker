package com.example.cryptotracker.domain.usecase;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.repository.CoinRepository;

import java.util.List;

import javax.inject.Inject;

public class GetMarketCoinsUseCase {

    private final CoinRepository repository;

    @Inject
    public GetMarketCoinsUseCase(CoinRepository repository) {
        this.repository = repository;
    }

    @NonNull
    public LiveData<Resource<List<Coin>>> execute() {
        return repository.getMarketCoins();
    }
}
