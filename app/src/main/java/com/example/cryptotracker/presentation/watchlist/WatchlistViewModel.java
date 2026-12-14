package com.example.cryptotracker.presentation.watchlist;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.usecase.GetWatchlistUseCase;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class WatchlistViewModel extends ViewModel {

    private final LiveData<List<Coin>> watchlist;

    @Inject
    public WatchlistViewModel(GetWatchlistUseCase getWatchlist) {
        watchlist = getWatchlist.execute();
    }

    /** Backed by Room, so it updates on every change and is available offline. */
    @NonNull
    public LiveData<List<Coin>> getWatchlist() {
        return watchlist;
    }
}
