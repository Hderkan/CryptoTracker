package com.example.cryptotracker.presentation.detail;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.cryptotracker.R;
import com.example.cryptotracker.databinding.FragmentCoinDetailBinding;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.presentation.util.ErrorMessages;
import com.example.cryptotracker.presentation.util.Formatters;
import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

import dagger.hilt.android.AndroidEntryPoint;

/** Shows the market data of a single coin and lets the user add it to the watchlist. */
@AndroidEntryPoint
public class CoinDetailFragment extends Fragment {

    @Nullable
    private FragmentCoinDetailBinding binding;
    private CoinDetailViewModel viewModel;
    private boolean isFavorite;

    private final MenuProvider menuProvider = new MenuProvider() {
        @Override
        public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
            menuInflater.inflate(R.menu.menu_coin_detail, menu);
        }

        @Override
        public void onPrepareMenu(@NonNull Menu menu) {
            MenuItem item = menu.findItem(R.id.action_favorite);
            if (item != null) {
                item.setIcon(isFavorite ? R.drawable.ic_star_24 : R.drawable.ic_star_border_24);
                item.setTitle(isFavorite
                        ? R.string.action_remove_favorite
                        : R.string.action_add_favorite);
            }
        }

        @Override
        public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
            if (menuItem.getItemId() == R.id.action_favorite) {
                onFavoriteClicked();
                return true;
            }
            return false;
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCoinDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentCoinDetailBinding binding = requireBinding();
        viewModel = new ViewModelProvider(this).get(CoinDetailViewModel.class);

        binding.statHigh.statLabel.setText(R.string.label_high_24h);
        binding.statLow.statLabel.setText(R.string.label_low_24h);
        binding.statMarketCap.statLabel.setText(R.string.label_market_cap);
        binding.statRank.statLabel.setText(R.string.label_rank);
        binding.state.retryButton.setOnClickListener(v -> viewModel.retry());

        requireActivity().addMenuProvider(
                menuProvider, getViewLifecycleOwner(), Lifecycle.State.RESUMED);

        viewModel.getCoin().observe(getViewLifecycleOwner(), this::render);
        viewModel.isFavorite().observe(getViewLifecycleOwner(), favorite -> {
            isFavorite = Boolean.TRUE.equals(favorite);
            requireActivity().invalidateMenu();
        });
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }

    private void onFavoriteClicked() {
        boolean wasFavorite = isFavorite;
        Coin coin = viewModel.toggleFavorite();
        if (coin != null && binding != null) {
            int message = wasFavorite
                    ? R.string.message_favorite_removed
                    : R.string.message_favorite_added;
            Snackbar.make(binding.getRoot(), getString(message, coin.getName()),
                    Snackbar.LENGTH_SHORT).show();
        }
    }

    private void render(@NonNull Resource<Coin> resource) {
        FragmentCoinDetailBinding binding = requireBinding();
        Coin coin = resource.getData();
        boolean hasData = coin != null;
        Resource.Status status = resource.getStatus();

        binding.content.setVisibility(hasData ? View.VISIBLE : View.GONE);
        binding.progress.setVisibility(
                status == Resource.Status.LOADING && !hasData ? View.VISIBLE : View.GONE);
        if (hasData) {
            bindCoin(binding, coin);
        }

        if (status == Resource.Status.ERROR) {
            String message = getString(ErrorMessages.messageFor(resource.getErrorType()));
            if (hasData) {
                binding.state.getRoot().setVisibility(View.GONE);
                Snackbar.make(binding.getRoot(),
                                getString(R.string.message_showing_cached, message),
                                Snackbar.LENGTH_LONG)
                        .setAction(R.string.action_retry, v -> viewModel.retry())
                        .show();
            } else {
                binding.state.stateMessage.setText(message);
                binding.state.getRoot().setVisibility(View.VISIBLE);
            }
        } else {
            binding.state.getRoot().setVisibility(View.GONE);
        }
    }

    private void bindCoin(@NonNull FragmentCoinDetailBinding binding, @NonNull Coin coin) {
        binding.coinSymbol.setText(coin.getSymbol().toUpperCase(Locale.ROOT));
        binding.coinPrice.setText(Formatters.formatPrice(coin.getCurrentPrice()));

        double change = coin.getPriceChangePercentage24h();
        binding.coinChange.setText(Formatters.formatPercent(change));
        binding.coinChange.setTextColor(ContextCompat.getColor(requireContext(),
                change >= 0 ? R.color.price_up : R.color.price_down));

        binding.statHigh.statValue.setText(Formatters.formatPrice(coin.getHigh24h()));
        binding.statLow.statValue.setText(Formatters.formatPrice(coin.getLow24h()));
        binding.statMarketCap.statValue.setText(
                Formatters.formatCompactCurrency(coin.getMarketCap()));
        binding.statRank.statValue.setText(coin.getMarketCapRank() > 0
                ? getString(R.string.rank_format, coin.getMarketCapRank())
                : getString(R.string.value_not_available));

        binding.coinIcon.setContentDescription(getString(R.string.cd_coin_icon, coin.getName()));
        Glide.with(this)
                .load(coin.getImageUrl())
                .placeholder(R.drawable.ic_coin_placeholder)
                .error(R.drawable.ic_coin_placeholder)
                .into(binding.coinIcon);
    }

    @NonNull
    private FragmentCoinDetailBinding requireBinding() {
        if (binding == null) {
            throw new IllegalStateException("Binding is only valid between onCreateView and onDestroyView");
        }
        return binding;
    }
}
