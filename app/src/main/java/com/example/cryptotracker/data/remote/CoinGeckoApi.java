package com.example.cryptotracker.data.remote;

import androidx.annotation.Nullable;

import com.example.cryptotracker.data.remote.dto.CoinDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/** CoinGecko public API (v3). No API key required; requests are rate limited per IP. */
public interface CoinGeckoApi {

    /**
     * @param ids optional comma-separated coin ids; {@code null} omits the filter and returns the
     *            top coins according to {@code order}.
     */
    @GET("coins/markets")
    Call<List<CoinDto>> getMarkets(
            @Query("vs_currency") String vsCurrency,
            @Query("order") String order,
            @Query("per_page") int perPage,
            @Query("page") int page,
            @Query("sparkline") boolean sparkline,
            @Nullable @Query("ids") String ids
    );
}
