package com.example.cryptotracker.data.remote.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

/**
 * Network model for an item of {@code /coins/markets}. Numeric fields are boxed because
 * CoinGecko returns {@code null} for coins with incomplete market data.
 */
public class CoinDto {

    @SerializedName("id")
    @Nullable
    public String id;

    @SerializedName("symbol")
    @Nullable
    public String symbol;

    @SerializedName("name")
    @Nullable
    public String name;

    @SerializedName("image")
    @Nullable
    public String image;

    @SerializedName("current_price")
    @Nullable
    public Double currentPrice;

    @SerializedName("market_cap")
    @Nullable
    public Double marketCap;

    @SerializedName("market_cap_rank")
    @Nullable
    public Integer marketCapRank;

    @SerializedName("high_24h")
    @Nullable
    public Double high24h;

    @SerializedName("low_24h")
    @Nullable
    public Double low24h;

    @SerializedName("price_change_percentage_24h")
    @Nullable
    public Double priceChangePercentage24h;
}
