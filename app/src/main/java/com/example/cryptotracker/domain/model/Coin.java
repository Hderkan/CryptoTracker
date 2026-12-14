package com.example.cryptotracker.domain.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** Immutable domain model of a cryptocurrency and its current market data (USD). */
public final class Coin {

    @NonNull
    private final String id;
    @NonNull
    private final String name;
    @NonNull
    private final String symbol;
    @NonNull
    private final String imageUrl;
    private final double currentPrice;
    private final double priceChangePercentage24h;
    private final double high24h;
    private final double low24h;
    private final double marketCap;
    private final int marketCapRank;

    public Coin(@NonNull String id,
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

    @NonNull
    public String getId() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    @NonNull
    public String getSymbol() {
        return symbol;
    }

    @NonNull
    public String getImageUrl() {
        return imageUrl;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getPriceChangePercentage24h() {
        return priceChangePercentage24h;
    }

    public double getHigh24h() {
        return high24h;
    }

    public double getLow24h() {
        return low24h;
    }

    public double getMarketCap() {
        return marketCap;
    }

    /** Market cap rank, or {@code 0} when the API does not rank the coin. */
    public int getMarketCapRank() {
        return marketCapRank;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coin)) return false;
        Coin coin = (Coin) o;
        return Double.compare(coin.currentPrice, currentPrice) == 0
                && Double.compare(coin.priceChangePercentage24h, priceChangePercentage24h) == 0
                && Double.compare(coin.high24h, high24h) == 0
                && Double.compare(coin.low24h, low24h) == 0
                && Double.compare(coin.marketCap, marketCap) == 0
                && marketCapRank == coin.marketCapRank
                && id.equals(coin.id)
                && name.equals(coin.name)
                && symbol.equals(coin.symbol)
                && imageUrl.equals(coin.imageUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, symbol, imageUrl, currentPrice, priceChangePercentage24h,
                high24h, low24h, marketCap, marketCapRank);
    }

    @NonNull
    @Override
    public String toString() {
        return "Coin{id='" + id + "', symbol='" + symbol + "', price=" + currentPrice + '}';
    }
}
