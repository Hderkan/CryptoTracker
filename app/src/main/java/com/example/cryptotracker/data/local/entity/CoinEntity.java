package com.example.cryptotracker.data.local.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Cached row of the most recently fetched market list. */
@Entity(tableName = "coins")
public class CoinEntity {

    @PrimaryKey
    @NonNull
    public final String id;

    @NonNull
    public final String name;

    @NonNull
    public final String symbol;

    @NonNull
    @ColumnInfo(name = "image_url")
    public final String imageUrl;

    @ColumnInfo(name = "current_price")
    public final double currentPrice;

    @ColumnInfo(name = "price_change_percentage_24h")
    public final double priceChangePercentage24h;

    @ColumnInfo(name = "high_24h")
    public final double high24h;

    @ColumnInfo(name = "low_24h")
    public final double low24h;

    @ColumnInfo(name = "market_cap")
    public final double marketCap;

    @ColumnInfo(name = "market_cap_rank")
    public final int marketCapRank;

    public CoinEntity(@NonNull String id,
                      @NonNull String name,
                      @NonNull String symbol,
                      @NonNull String imageUrl,
                      double currentPrice,
                      double priceChangePercentage24h,
                      double high24h,
                      double low24h,
                      double marketCap,
                      int marketCapRank) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.imageUrl = imageUrl;
        this.currentPrice = currentPrice;
        this.priceChangePercentage24h = priceChangePercentage24h;
        this.high24h = high24h;
        this.low24h = low24h;
        this.marketCap = marketCap;
        this.marketCapRank = marketCapRank;
    }
}
