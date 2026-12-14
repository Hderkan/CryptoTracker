package com.example.cryptotracker.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.cryptotracker.data.local.CoinDao;
import com.example.cryptotracker.data.local.FavoriteDao;
import com.example.cryptotracker.data.local.entity.CoinEntity;
import com.example.cryptotracker.data.local.entity.FavoriteCoinEntity;
import com.example.cryptotracker.data.mapper.CoinMapper;
import com.example.cryptotracker.data.remote.CoinGeckoApi;
import com.example.cryptotracker.data.remote.dto.CoinDto;
import com.example.cryptotracker.di.IoExecutor;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.ErrorType;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.repository.CoinRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.HttpException;
import retrofit2.Response;

/**
 * Network-first repository with a Room fallback: every load emits the cached value immediately,
 * then replaces it with fresh data, or reports the failure while keeping the cached value.
 */
@Singleton
public class CoinRepositoryImpl implements CoinRepository {

    static final String VS_CURRENCY = "usd";
    static final String ORDER = "market_cap_desc";
    static final int PAGE_SIZE = 100;
    static final int FIRST_PAGE = 1;

    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private final CoinGeckoApi api;
    private final CoinDao coinDao;
    private final FavoriteDao favoriteDao;
    private final Executor ioExecutor;

    @Inject
    public CoinRepositoryImpl(CoinGeckoApi api,
                              CoinDao coinDao,
                              FavoriteDao favoriteDao,
                              @IoExecutor Executor ioExecutor) {
        this.api = api;
        this.coinDao = coinDao;
        this.favoriteDao = favoriteDao;
        this.ioExecutor = ioExecutor;
    }

    @NonNull
    @Override
    public LiveData<Resource<List<Coin>>> getMarketCoins() {
        MutableLiveData<Resource<List<Coin>>> result = new MutableLiveData<>();
        ioExecutor.execute(() -> {
            List<Coin> cached = null;
            try {
                cached = CoinMapper.entitiesToDomain(coinDao.getAll());
                result.postValue(Resource.loading(cached));

                List<Coin> fresh = fetchMarkets(null);
                coinDao.replaceAll(CoinMapper.toEntities(fresh));
                refreshFavoriteSnapshots(fresh);
                result.postValue(Resource.success(fresh));
            } catch (Exception e) {
                result.postValue(Resource.error(toErrorType(e), cached));
            }
        });
        return result;
    }

    @NonNull
    @Override
    public LiveData<Resource<Coin>> getCoin(@NonNull String coinId) {
        MutableLiveData<Resource<Coin>> result = new MutableLiveData<>();
        ioExecutor.execute(() -> {
            Coin cached = null;
            try {
                cached = findLocal(coinId);
                result.postValue(Resource.loading(cached));

                List<Coin> fresh = fetchMarkets(coinId);
                if (fresh.isEmpty()) {
                    result.postValue(cached != null
                            ? Resource.success(cached)
                            : Resource.error(ErrorType.NOT_FOUND, null));
                    return;
                }
                refreshFavoriteSnapshots(fresh);
                result.postValue(Resource.success(fresh.get(0)));
            } catch (Exception e) {
                result.postValue(Resource.error(toErrorType(e), cached));
            }
        });
        return result;
    }

    @NonNull
    @Override
    public LiveData<List<Coin>> getWatchlist() {
        return Transformations.map(favoriteDao.observeAll(), CoinMapper::favoritesToDomain);
    }

    @NonNull
    @Override
    public LiveData<Boolean> isFavorite(@NonNull String coinId) {
        return favoriteDao.observeIsFavorite(coinId);
    }

    @Override
    public void toggleFavorite(@NonNull Coin coin) {
        ioExecutor.execute(() -> {
            if (favoriteDao.exists(coin.getId())) {
                favoriteDao.deleteById(coin.getId());
            } else {
                favoriteDao.insert(CoinMapper.toFavoriteEntity(coin));
            }
        });
    }

    @WorkerThread
    @NonNull
    private List<Coin> fetchMarkets(@Nullable String ids) throws IOException {
        Response<List<CoinDto>> response = api
                .getMarkets(VS_CURRENCY, ORDER, PAGE_SIZE, FIRST_PAGE, false, ids)
                .execute();
        if (!response.isSuccessful()) {
            throw new HttpException(response);
        }
        return CoinMapper.dtosToDomain(response.body());
    }

    @WorkerThread
    @Nullable
    private Coin findLocal(@NonNull String coinId) {
        CoinEntity cached = coinDao.getById(coinId);
        if (cached != null) {
            return CoinMapper.toDomain(cached);
        }
        FavoriteCoinEntity favorite = favoriteDao.getById(coinId);
        return favorite != null ? CoinMapper.toDomain(favorite) : null;
    }

    /** Keeps watchlist rows in step with the prices that were just downloaded. */
    @WorkerThread
    private void refreshFavoriteSnapshots(@NonNull List<Coin> fresh) {
        Set<String> favoriteIds = new HashSet<>(favoriteDao.getAllIds());
        if (favoriteIds.isEmpty()) {
            return;
        }
        List<FavoriteCoinEntity> updated = new ArrayList<>();
        for (Coin coin : fresh) {
            if (favoriteIds.contains(coin.getId())) {
                updated.add(CoinMapper.toFavoriteEntity(coin));
            }
        }
        if (!updated.isEmpty()) {
            favoriteDao.insertAll(updated);
        }
    }

    @NonNull
    private static ErrorType toErrorType(@NonNull Exception e) {
        if (e instanceof HttpException) {
            return ((HttpException) e).code() == HTTP_TOO_MANY_REQUESTS
                    ? ErrorType.RATE_LIMIT
                    : ErrorType.SERVER;
        }
        if (e instanceof IOException) {
            return ErrorType.NETWORK;
        }
        return ErrorType.UNKNOWN;
    }
}
