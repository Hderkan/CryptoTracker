package com.example.cryptotracker.presentation.detail;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.usecase.GetCoinDetailUseCase;
import com.example.cryptotracker.domain.usecase.IsFavoriteUseCase;
import com.example.cryptotracker.domain.usecase.ToggleFavoriteUseCase;

import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class CoinDetailViewModel extends ViewModel {

    /** Must match the argument name declared for the detail destination in nav_graph.xml. */
    static final String ARG_COIN_ID = "coinId";

    private final ToggleFavoriteUseCase toggleFavorite;
    private final MutableLiveData<Boolean> loadTrigger = new MutableLiveData<>();
    private final LiveData<Resource<Coin>> coin;
    private final LiveData<Boolean> isFavorite;

    @Inject
    public CoinDetailViewModel(SavedStateHandle savedStateHandle,
                               GetCoinDetailUseCase getCoinDetail,
                               IsFavoriteUseCase isFavoriteUseCase,
                               ToggleFavoriteUseCase toggleFavorite) {
        this.toggleFavorite = toggleFavorite;
        String coinId = Objects.requireNonNull(savedStateHandle.<String>get(ARG_COIN_ID),
                "CoinDetailFragment requires a coinId argument");

        coin = Transformations.switchMap(loadTrigger, ignored -> getCoinDetail.execute(coinId));
        isFavorite = isFavoriteUseCase.execute(coinId);

        retry();
    }

    @NonNull
    public LiveData<Resource<Coin>> getCoin() {
        return coin;
    }

    @NonNull
    public LiveData<Boolean> isFavorite() {
        return isFavorite;
    }

    public void retry() {
        loadTrigger.setValue(true);
    }

    /**
     * Adds or removes the displayed coin from the watchlist.
     *
     * @return the coin that was toggled, or {@code null} if it has not been loaded yet.
     */
    @Nullable
    public Coin toggleFavorite() {
        Resource<Coin> resource = coin.getValue();
        Coin current = resource != null ? resource.getData() : null;
        if (current != null) {
            toggleFavorite.execute(current);
        }
        return current;
    }
}
