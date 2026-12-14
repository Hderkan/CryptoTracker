package com.example.cryptotracker.presentation.market;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.ErrorType;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.domain.usecase.GetMarketCoinsUseCase;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class MarketListViewModelTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Mock
    private GetMarketCoinsUseCase getMarketCoins;

    private final MutableLiveData<Resource<List<Coin>>> source = new MutableLiveData<>();
    private final List<Coin> allCoins = Arrays.asList(
            coin("bitcoin", "Bitcoin", "btc"),
            coin("ethereum", "Ethereum", "eth"),
            coin("bitcoin-cash", "Bitcoin Cash", "bch"));

    private MarketListViewModel viewModel;

    @Before
    public void setUp() {
        when(getMarketCoins.execute()).thenReturn(source);
        viewModel = new MarketListViewModel(getMarketCoins);
        // LiveData transformations only run while observed.
        viewModel.getCoins().observeForever(resource -> {
        });
    }

    @Test
    public void init_loadsCoins_andExposesSuccess() {
        source.setValue(Resource.success(allCoins));

        Resource<List<Coin>> result = viewModel.getCoins().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.SUCCESS, result.getStatus());
        assertEquals(allCoins, result.getData());
        verify(getMarketCoins, times(1)).execute();
    }

    @Test
    public void setQuery_filtersByNameOrSymbol_ignoringCaseAndWhitespace() {
        source.setValue(Resource.success(allCoins));

        viewModel.setQuery("  BITCOIN ");
        List<Coin> byName = requireData();
        assertEquals(2, byName.size());
        assertEquals("bitcoin", byName.get(0).getId());
        assertEquals("bitcoin-cash", byName.get(1).getId());

        viewModel.setQuery("eth");
        List<Coin> bySymbol = requireData();
        assertEquals(1, bySymbol.size());
        assertEquals("ethereum", bySymbol.get(0).getId());

        // Filtering happens in memory: no additional load is triggered.
        verify(getMarketCoins, times(1)).execute();
    }

    @Test
    public void setQuery_withNoMatches_emitsEmpty_andClearingRestoresList() {
        source.setValue(Resource.success(allCoins));

        viewModel.setQuery("dogecoin");
        Resource<List<Coin>> empty = viewModel.getCoins().getValue();
        assertNotNull(empty);
        assertEquals(Resource.Status.EMPTY, empty.getStatus());

        viewModel.setQuery("");
        assertEquals(allCoins, requireData());
    }

    @Test
    public void error_isPassedThroughWithTypeAndCachedData() {
        source.setValue(Resource.error(ErrorType.RATE_LIMIT, allCoins));

        Resource<List<Coin>> result = viewModel.getCoins().getValue();
        assertNotNull(result);
        assertEquals(Resource.Status.ERROR, result.getStatus());
        assertEquals(ErrorType.RATE_LIMIT, result.getErrorType());
        assertEquals(allCoins, result.getData());
    }

    @Test
    public void error_withoutCachedData_hasNoData() {
        source.setValue(Resource.error(ErrorType.NETWORK, null));

        Resource<List<Coin>> result = viewModel.getCoins().getValue();
        assertNotNull(result);
        assertEquals(ErrorType.NETWORK, result.getErrorType());
        assertNull(result.getData());
    }

    @Test
    public void refresh_requestsCoinsAgain() {
        viewModel.refresh();

        verify(getMarketCoins, times(2)).execute();
    }

    private List<Coin> requireData() {
        Resource<List<Coin>> resource = viewModel.getCoins().getValue();
        assertNotNull(resource);
        assertNotNull(resource.getData());
        return resource.getData();
    }

    private static Coin coin(String id, String name, String symbol) {
        return new Coin(id, name, symbol, "", 100.0, 1.0, 110.0, 90.0, 1_000_000.0, 1);
    }
}
