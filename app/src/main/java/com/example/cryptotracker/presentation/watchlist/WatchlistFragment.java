package com.example.cryptotracker.presentation.watchlist;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;

import com.example.cryptotracker.R;
import com.example.cryptotracker.databinding.FragmentWatchlistBinding;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.presentation.common.CoinAdapter;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/** Lists the coins the user has starred. Reads only from Room, so it works offline. */
@AndroidEntryPoint
public class WatchlistFragment extends Fragment {

    @Nullable
    private FragmentWatchlistBinding binding;
    private CoinAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentWatchlistBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        WatchlistViewModel viewModel = new ViewModelProvider(this).get(WatchlistViewModel.class);

        adapter = new CoinAdapter(this::openDetail);
        if (binding != null) {
            binding.coinList.setAdapter(adapter);
        }

        viewModel.getWatchlist().observe(getViewLifecycleOwner(), this::render);
    }

    @Override
    public void onDestroyView() {
        if (binding != null) {
            binding.coinList.setAdapter(null);
        }
        adapter = null;
        binding = null;
        super.onDestroyView();
    }

    private void render(@Nullable List<Coin> coins) {
        if (binding == null) {
            return;
        }
        boolean isEmpty = coins == null || coins.isEmpty();
        adapter.submitList(coins);
        binding.coinList.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        binding.emptyMessage.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    private void openDetail(@NonNull Coin coin) {
        NavController navController = NavHostFragment.findNavController(this);
        NavDestination current = navController.getCurrentDestination();
        // A fast double tap would otherwise try to navigate from the detail screen and crash.
        if (current == null || current.getId() != R.id.watchlistFragment) {
            return;
        }
        navController.navigate(WatchlistFragmentDirections.actionWatchlistToCoinDetail(
                coin.getId(), coin.getName()));
    }
}
