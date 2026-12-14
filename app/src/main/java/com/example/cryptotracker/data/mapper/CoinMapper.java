package com.example.cryptotracker.data.mapper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.cryptotracker.data.local.entity.CoinEntity;
import com.example.cryptotracker.data.local.entity.FavoriteCoinEntity;
import com.example.cryptotracker.data.remote.dto.CoinDto;
import com.example.cryptotracker.domain.model.Coin;

import java.util.ArrayList;
import java.util.List;

/** Converts between network, database and domain representations of a coin. */
public final class CoinMapper {

    private CoinMapper() {
    }

    /** Maps DTOs to domain models, dropping entries that lack the fields needed to show them. */
    @NonNull
    public static List<Coin> dtosToDomain(@Nullable List<CoinDto> dtos) {
        List<Coin> coins = new ArrayList<>();
        if (dtos == null) {
            return coins;
        }
        for (CoinDto dto : dtos) {
            if (dto == null || dto.id == null || dto.name == null || dto.symbol == null) {
                continue;
            }
            coins.add(new Coin(
                    dto.id,
                    dto.name,
                    dto.symbol,
                    dto.image != null ? dto.image : "",
                    orZero(dto.currentPrice),
                    orZero(dto.priceChangePercentage24h),
                    orZero(dto.high24h),
                    orZero(dto.low24h),
                    orZero(dto.marketCap),
                    dto.marketCapRank != null ? dto.marketCapRank : 0));
        }
        return coins;
    }

    @NonNull
    public static Coin toDomain(@NonNull CoinEntity entity) {
        return new Coin(entity.id, entity.name, entity.symbol, entity.imageUrl,
                entity.currentPrice, entity.priceChangePercentage24h, entity.high24h,
                entity.low24h, entity.marketCap, entity.marketCapRank);
    }

    @NonNull
    public static Coin toDomain(@NonNull FavoriteCoinEntity entity) {
        return new Coin(entity.id, entity.name, entity.symbol, entity.imageUrl,
                entity.currentPrice, entity.priceChangePercentage24h, entity.high24h,
                entity.low24h, entity.marketCap, entity.marketCapRank);
    }

    @NonNull
    public static List<Coin> entitiesToDomain(@Nullable List<CoinEntity> entities) {
        List<Coin> coins = new ArrayList<>();
        if (entities != null) {
            for (CoinEntity entity : entities) {
                coins.add(toDomain(entity));
            }
        }
        return coins;
    }

    @NonNull
    public static List<Coin> favoritesToDomain(@Nullable List<FavoriteCoinEntity> entities) {
        List<Coin> coins = new ArrayList<>();
        if (entities != null) {
            for (FavoriteCoinEntity entity : entities) {
                coins.add(toDomain(entity));
            }
        }
        return coins;
    }

    @NonNull
    public static CoinEntity toEntity(@NonNull Coin coin) {
        return new CoinEntity(coin.getId(), coin.getName(), coin.getSymbol(), coin.getImageUrl(),
                coin.getCurrentPrice(), coin.getPriceChangePercentage24h(), coin.getHigh24h(),
                coin.getLow24h(), coin.getMarketCap(), coin.getMarketCapRank());
    }

    @NonNull
    public static List<CoinEntity> toEntities(@NonNull List<Coin> coins) {
        List<CoinEntity> entities = new ArrayList<>(coins.size());
        for (Coin coin : coins) {
            entities.add(toEntity(coin));
        }
        return entities;
    }

    @NonNull
    public static FavoriteCoinEntity toFavoriteEntity(@NonNull Coin coin) {
        return new FavoriteCoinEntity(coin.getId(), coin.getName(), coin.getSymbol(),
                coin.getImageUrl(), coin.getCurrentPrice(), coin.getPriceChangePercentage24h(),
                coin.getHigh24h(), coin.getLow24h(), coin.getMarketCap(), coin.getMarketCapRank());
    }

    private static double orZero(@Nullable Double value) {
        return value != null ? value : 0d;
    }
}
