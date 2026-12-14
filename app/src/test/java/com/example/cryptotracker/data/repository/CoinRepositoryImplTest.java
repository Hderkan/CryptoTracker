package com.example.cryptotracker.data.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.cryptotracker.data.local.CoinDao;
import com.example.cryptotracker.data.local.FavoriteDao;
import com.example.cryptotracker.data.local.entity.CoinEntity;
import com.example.cryptotracker.data.local.entity.FavoriteCoinEntity;
import com.example.cryptotracker.data.remote.CoinGeckoApi;
import com.example.cryptotracker.data.remote.dto.CoinDto;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.ErrorType;
import com.example.cryptotracker.domain.model.Resource;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

@RunWith(MockitoJUnitRunner.class)
public class CoinRepositoryImplTest {

    /** Makes LiveData.postValue deliver synchronously on the test thread. */
    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private CoinGeckoApi api;
    @Mock
    private Call<List<CoinDto>> call;
    @Mock
    private CoinDao coinDao;
    @Mock
    private FavoriteDao favoriteDao;
    @Captor
    private ArgumentCaptor<List<CoinEntity>> cacheCaptor;
    @Captor
    private ArgumentCaptor<List<FavoriteCoinEntity>> favoritesCaptor;
    @Captor
    private ArgumentCaptor<FavoriteCoinEntity> favoriteCaptor;

    private final List<Runnable> pendingWork = new ArrayList<>();
    private CoinRepositoryImpl repository;

    @Before
    public void setUp() {
        // Queues background work so a test can attach its observer first and then run the work
        // on the test thread, seeing every emission in order.
        repository = new CoinRepositoryImpl(api, coinDao, favoriteDao, pendingWork::add);
    }

    private void runPendingWork() {
        List<Runnable> work = new ArrayList<>(pendingWork);
        pendingWork.clear();
        for (Runnable runnable : work) {
            runnable.run();
        }
    }

    @Test
    public void getMarketCoins_success_emitsLoadingThenFreshData_andReplacesCache()
            throws IOException {
        stubMarketsCall();
        when(call.execute()).thenReturn(Response.success(
                Collections.singletonList(dto("bitcoin", "Bitcoin", "btc", 67000.0))));

        List<Resource<List<Coin>>> emissions = collectMarketCoins();

        assertEquals(2, emissions.size());
        assertEquals(Resource.Status.LOADING, emissions.get(0).getStatus());
        assertEquals(Resource.Status.SUCCESS, emissions.get(1).getStatus());
        List<Coin> coins = emissions.get(1).getData();
        assertNotNull(coins);
        assertEquals(1, coins.size());
        assertEquals("bitcoin", coins.get(0).getId());
        assertEquals(67000.0, coins.get(0).getCurrentPrice(), 0.0);

        verify(coinDao).replaceAll(cacheCaptor.capture());
        assertEquals(1, cacheCaptor.getValue().size());
        assertEquals("bitcoin", cacheCaptor.getValue().get(0).id);
    }

    @Test
    public void getMarketCoins_networkFailure_emitsNetworkErrorWithCachedData()
            throws IOException {
        when(coinDao.getAll()).thenReturn(Collections.singletonList(
                new CoinEntity("ethereum", "Ethereum", "eth", "", 3500.0, 1.2, 3600.0, 3400.0,
                        4.2e11, 2)));
        stubMarketsCall();
        when(call.execute()).thenThrow(new IOException("offline"));

        List<Resource<List<Coin>>> emissions = collectMarketCoins();

        Resource<List<Coin>> last = emissions.get(emissions.size() - 1);
        assertEquals(Resource.Status.ERROR, last.getStatus());
        assertEquals(ErrorType.NETWORK, last.getErrorType());
        assertNotNull(last.getData());
        assertEquals("ethereum", last.getData().get(0).getId());
        verify(coinDao, never()).replaceAll(any());
    }

    @Test
    public void getMarketCoins_http429_emitsRateLimitError() throws IOException {
        stubMarketsCall();
        when(call.execute()).thenReturn(Response.error(429,
                ResponseBody.create("", MediaType.get("application/json"))));

        List<Resource<List<Coin>>> emissions = collectMarketCoins();

        Resource<List<Coin>> last = emissions.get(emissions.size() - 1);
        assertEquals(Resource.Status.ERROR, last.getStatus());
        assertEquals(ErrorType.RATE_LIMIT, last.getErrorType());
        verify(coinDao, never()).replaceAll(any());
    }

    @Test
    public void getMarketCoins_success_refreshesSnapshotsOfFavoritedCoinsOnly()
            throws IOException {
        List<CoinDto> dtos = new ArrayList<>();
        dtos.add(dto("bitcoin", "Bitcoin", "btc", 67000.0));
        dtos.add(dto("ethereum", "Ethereum", "eth", 3500.0));
        stubMarketsCall();
        when(call.execute()).thenReturn(Response.success(dtos));
        when(favoriteDao.getAllIds()).thenReturn(Collections.singletonList("ethereum"));

        collectMarketCoins();

        verify(favoriteDao).insertAll(favoritesCaptor.capture());
        assertEquals(1, favoritesCaptor.getValue().size());
        assertEquals("ethereum", favoritesCaptor.getValue().get(0).id);
        assertEquals(3500.0, favoritesCaptor.getValue().get(0).currentPrice, 0.0);
    }

    @Test
    public void toggleFavorite_whenNotFavorite_insertsCoin() {
        Coin coin = new Coin("bitcoin", "Bitcoin", "btc", "", 67000.0, 2.5, 68000.0, 66000.0,
                1.3e12, 1);
        when(favoriteDao.exists("bitcoin")).thenReturn(false);

        repository.toggleFavorite(coin);
        runPendingWork();

        verify(favoriteDao).insert(favoriteCaptor.capture());
        assertEquals("bitcoin", favoriteCaptor.getValue().id);
        verify(favoriteDao, never()).deleteById(anyString());
    }

    @Test
    public void toggleFavorite_whenAlreadyFavorite_removesCoin() {
        Coin coin = new Coin("bitcoin", "Bitcoin", "btc", "", 67000.0, 2.5, 68000.0, 66000.0,
                1.3e12, 1);
        when(favoriteDao.exists("bitcoin")).thenReturn(true);

        repository.toggleFavorite(coin);
        runPendingWork();

        verify(favoriteDao).deleteById("bitcoin");
        verify(favoriteDao, never()).insert(any());
    }

    @Test
    public void dtoWithoutId_isSkipped_andNullNumbersDefaultToZero() throws IOException {
        List<CoinDto> dtos = new ArrayList<>();
        dtos.add(dto(null, "Broken", "brk", 1.0));
        dtos.add(dto("newcoin", "New Coin", "new", null));
        stubMarketsCall();
        when(call.execute()).thenReturn(Response.success(dtos));

        List<Resource<List<Coin>>> emissions = collectMarketCoins();

        List<Coin> coins = emissions.get(emissions.size() - 1).getData();
        assertNotNull(coins);
        assertEquals(1, coins.size());
        assertEquals("newcoin", coins.get(0).getId());
        assertEquals(0.0, coins.get(0).getCurrentPrice(), 0.0);
        assertEquals(0, coins.get(0).getMarketCapRank());
        assertNull(emissions.get(emissions.size() - 1).getErrorType());
    }

    private void stubMarketsCall() {
        when(api.getMarkets(anyString(), anyString(), anyInt(), anyInt(), anyBoolean(), isNull()))
                .thenReturn(call);
    }

    private List<Resource<List<Coin>>> collectMarketCoins() {
        List<Resource<List<Coin>>> emissions = new ArrayList<>();
        repository.getMarketCoins().observeForever(emissions::add);
        runPendingWork();
        return emissions;
    }

    private static CoinDto dto(String id, String name, String symbol, Double price) {
        CoinDto dto = new CoinDto();
        dto.id = id;
        dto.name = name;
        dto.symbol = symbol;
        dto.currentPrice = price;
        return dto;
    }
}
