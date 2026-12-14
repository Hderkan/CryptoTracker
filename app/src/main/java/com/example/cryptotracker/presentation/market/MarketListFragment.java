package com.example.cryptotracker.presentation.market;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.cryptotracker.databinding.FragmentMarketListBinding;
import com.example.cryptotracker.domain.model.Coin;
import com.example.cryptotracker.domain.model.Resource;
import com.example.cryptotracker.presentation.common.CoinAdapter;
import com.example.cryptotracker.presentation.util.ErrorMessages;
import com.google.android.material.snackbar.Snackbar;

import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

/** Lists the top coins by market cap with search, pull-to-refresh and offline fallback. */
@AndroidEntryPoint
public class MarketListFragment extends Fragment {

    private static final long SEARCH_DEBOUNCE_MS = 300L;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());

    @Nullable
    private FragmentMarketListBinding binding;
    @Nullable
    private Runnable pendingSearch;
    @Nullable
    private Snackbar errorSnackbar;
    private MarketListViewModel viewModel;
    private CoinAdapter adapter;

    private final TextWatcher searchWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            scheduleSearch(s.toString());
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMarketListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentMarketListBinding binding = requireBinding();
        viewModel = new ViewModelProvider(this).get(MarketListViewModel.class);

        adapter = new CoinAdapter(this::openDetail);
        binding.coinList.setAdapter(adapter);
        binding.coinList.setHasFixedSize(true);

        binding.swipeRefresh.setOnRefreshListener(viewModel::refresh);
        binding.state.retryButton.setOnClickListener(v -> viewModel.refresh());
        binding.searchInput.addTextChangedListener(searchWatcher);

        viewModel.getCoins().observe(getViewLifecycleOwner(), this::render);
    }

    @Override
    public void onDestroyView() {
        cancelPendingSearch();
        dismissErrorSnackbar();
        if (binding != null) {
            binding.searchInput.removeTextChangedListener(searchWatcher);
            binding.coinList.setAdapter(null);
        }
        adapter = null;
        binding = null;
        super.onDestroyView();
    }

    /** Waits for a pause in typing before filtering, so the list is not rebuilt per keystroke. */
    private void scheduleSearch(@NonNull String text) {
        cancelPendingSearch();
        pendingSearch = () -> viewModel.setQuery(text);
        searchHandler.postDelayed(pendingSearch, SEARCH_DEBOUNCE_MS);
    }

    private void cancelPendingSearch() {
        if (pendingSearch != null) {
            searchHandler.removeCallbacks(pendingSearch);
            pendingSearch = null;
        }
    }

    private void render(@NonNull Resource<List<Coin>> resource) {
        FragmentMarketListBinding binding = requireBinding();
        List<Coin> coins = resource.getData();
        boolean hasData = coins != null && !coins.isEmpty();
        Resource.Status status = resource.getStatus();

        adapter.submitList(hasData ? coins : Collections.emptyList());
        binding.coinList.setVisibility(hasData ? View.VISIBLE : View.INVISIBLE);
        binding.progress.setVisibility(
                status == Resource.Status.LOADING && !hasData ? View.VISIBLE : View.GONE);
        binding.swipeRefresh.setRefreshing(status == Resource.Status.LOADING && hasData);

        if (status != Resource.Status.ERROR) {
            dismissErrorSnackbar();
        }

        switch (status) {
            case EMPTY:
                String query = viewModel.getQuery();
                showState(query.isEmpty()
                        ? getString(R.string.empty_markets)
                        : getString(R.string.empty_search, query), false);
                break;
            case ERROR:
                String message = getString(ErrorMessages.messageFor(resource.getErrorType()));
                if (hasData) {
                    hideState();
                    showErrorSnackbar(getString(R.string.message_showing_cached, message));
                } else {
                    dismissErrorSnackbar();
                    showState(message, true);
                }
                break;
            case LOADING:
            case SUCCESS:
            default:
                hideState();
                break;
        }
    }

    private void showState(@NonNull String message, boolean showRetry) {
        FragmentMarketListBinding binding = requireBinding();
        binding.state.stateMessage.setText(message);
        binding.state.retryButton.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        binding.state.getRoot().setVisibility(View.VISIBLE);
    }

    private void hideState() {
        requireBinding().state.getRoot().setVisibility(View.GONE);
    }

    private void showErrorSnackbar(@NonNull String message) {
        dismissErrorSnackbar();
        errorSnackbar = Snackbar.make(requireBinding().getRoot(), message,
                        Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.action_retry, v -> viewModel.refresh());
        errorSnackbar.show();
    }

    private void dismissErrorSnackbar() {
        if (errorSnackbar != null) {
            errorSnackbar.dismiss();
            errorSnackbar = null;
        }
    }

    private void openDetail(@NonNull Coin coin) {
        NavController navController = NavHostFragment.findNavController(this);
        NavDestination current = navController.getCurrentDestination();
        // A fast double tap would otherwise try to navigate from the detail screen and crash.
        if (current == null || current.getId() != R.id.marketListFragment) {
            return;
        }
        navController.navigate(MarketListFragmentDirections.actionMarketListToCoinDetail(
                coin.getId(), coin.getName()));
    }

    @NonNull
    private FragmentMarketListBinding requireBinding() {
        if (binding == null) {
            throw new IllegalStateException("Binding is only valid between onCreateView and onDestroyView");
        }
        return binding;
    }
}
