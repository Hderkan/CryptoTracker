package com.example.cryptotracker.presentation.common;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cryptotracker.R;
import com.example.cryptotracker.databinding.ItemCoinBinding;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.presentation.util.Formatters;

import java.util.Locale;

/** Shared list adapter for the Markets and Watchlist screens. */
public class CoinAdapter extends ListAdapter<Coin, CoinAdapter.CoinViewHolder> {

    public interface OnCoinClickListener {
        void onCoinClick(@NonNull Coin coin);
    }

    private static final DiffUtil.ItemCallback<Coin> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Coin>() {
                @Override
                public boolean areItemsTheSame(@NonNull Coin oldItem, @NonNull Coin newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull Coin oldItem, @NonNull Coin newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final OnCoinClickListener clickListener;

    public CoinAdapter(@NonNull OnCoinClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public CoinViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCoinBinding binding = ItemCoinBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CoinViewHolder(binding, clickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull CoinViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class CoinViewHolder extends RecyclerView.ViewHolder {

        private final ItemCoinBinding binding;
        private final OnCoinClickListener clickListener;

        CoinViewHolder(@NonNull ItemCoinBinding binding,
                       @NonNull OnCoinClickListener clickListener) {
            super(binding.getRoot());
            this.binding = binding;
            this.clickListener = clickListener;
        }

        void bind(@NonNull Coin coin) {
            binding.coinName.setText(coin.getName());
            binding.coinSymbol.setText(coin.getSymbol().toUpperCase(Locale.ROOT));
            binding.coinPrice.setText(Formatters.formatPrice(coin.getCurrentPrice()));

            double change = coin.getPriceChangePercentage24h();
            binding.coinChange.setText(Formatters.formatPercent(change));
            binding.coinChange.setTextColor(ContextCompat.getColor(itemView.getContext(),
                    change >= 0 ? R.color.price_up : R.color.price_down));

            Glide.with(binding.coinIcon)
                    .load(coin.getImageUrl())
                    .placeholder(R.drawable.ic_coin_placeholder)
                    .error(R.drawable.ic_coin_placeholder)
                    .into(binding.coinIcon);

            binding.getRoot().setOnClickListener(v -> clickListener.onCoinClick(coin));
        }
    }
}
