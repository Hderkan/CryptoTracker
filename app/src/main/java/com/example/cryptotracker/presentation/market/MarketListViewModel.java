package com.example.cryptotracker.presentation.market;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.ErrorType;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.usecase.GetMarketCoinsUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

/**
 * Exposes the market list filtered by the current search query. The query is applied in memory
 * to the last loaded list, so typing never triggers a network request.
 */
@HiltViewModel
public class MarketListViewModel extends ViewModel {

    private final MutableLiveData<Boolean> refreshTrigger = new MutableLiveData<>();
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final MediatorLiveData<Resource<List<Coin>>> coins = new MediatorLiveData<>();

    @Nullable
    private Resource<List<Coin>> latest;

    @Inject
    public MarketListViewModel(GetMarketCoinsUseCase getMarketCoins) {
        LiveData<Resource<List<Coin>>> source =
                Transformations.switchMap(refreshTrigger, ignored -> getMarketCoins.execute());

        coins.addSource(source, resource -> {
            latest = resource;
            publish();
        });
        coins.addSource(query, ignored -> publish());

        refresh();
    }

    @NonNull
    public LiveData<Resource<List<Coin>>> getCoins() {
        return coins;
    }

    @NonNull
    public String getQuery() {
        String value = query.getValue();
        return value != null ? value : "";
    }

    /** Reloads the list from the network; also used by pull-to-refresh and Retry. */
    public void refresh() {
        refreshTrigger.setValue(true);
    }

    public void setQuery(@Nullable String newQuery) {
        String normalized = newQuery != null ? newQuery.trim() : "";
        if (!Objects.equals(normalized, query.getValue())) {
            query.setValue(normalized);
        }
    }

    private void publish() {
        if (latest != null) {
            coins.setValue(applyQuery(latest, getQuery()));
        }
    }

    @NonNull
    private static Resource<List<Coin>> applyQuery(@NonNull Resource<List<Coin>> resource,
                                                   @NonNull String query) {
        List<Coin> filtered = filter(resource.getData(), query);
        switch (resource.getStatus()) {
            case LOADING:
                return Resource.loading(filtered);
            case ERROR:
                ErrorType errorType = resource.getErrorType();
                return Resource.error(errorType != null ? errorType : ErrorType.UNKNOWN, filtered);
            case SUCCESS:
                return filtered == null || filtered.isEmpty()
                        ? Resource.empty()
                        : Resource.success(filtered);
            case EMPTY:
            default:
                return resource;
        }
    }

    @Nullable
    private static List<Coin> filter(@Nullable List<Coin> coins, @NonNull String query) {
        if (coins == null || query.isEmpty()) {
            return coins;
        }
        String needle = query.toLowerCase(Locale.ROOT);
        List<Coin> matches = new ArrayList<>();
        for (Coin coin : coins) {
            if (coin.getName().toLowerCase(Locale.ROOT).contains(needle)
                    || coin.getSymbol().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(coin);
            }
        }
        return matches;
    }
}
