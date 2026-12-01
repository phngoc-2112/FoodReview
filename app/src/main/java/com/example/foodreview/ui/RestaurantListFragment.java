package com.example.foodreview.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.foodreview.R;
import com.example.foodreview.databinding.FragmentRestaurantListBinding;

public class RestaurantListFragment extends Fragment {
    public RestaurantListFragment() { super(R.layout.fragment_restaurant_list); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentRestaurantListBinding binding = FragmentRestaurantListBinding.bind(view);
        RestaurantListViewModel viewModel = new ViewModelProvider(
                this, RestaurantListViewModel.FACTORY
        ).get(RestaurantListViewModel.class);

        RestaurantAdapter adapter = new RestaurantAdapter(restaurantId -> {
            Bundle args = new Bundle();
            args.putLong("restaurantId", restaurantId);
            NavHostFragment.findNavController(this).navigate(R.id.action_list_to_detail, args);
        }, viewModel::toggleFavorite);
        adapter.setStateRestorationPolicy(
                androidx.recyclerview.widget.RecyclerView.Adapter
                        .StateRestorationPolicy.PREVENT_WHEN_EMPTY
        );
        binding.restaurantList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.restaurantList.setAdapter(adapter);

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        binding.chipAll.setTag("all");
        binding.chipVietnamese.setTag("vietnamese");
        binding.chipKorean.setTag("korean");
        binding.chipCafe.setTag("cafe");
        binding.chipOther.setTag("other");
        binding.chipAll.setOnClickListener(v -> viewModel.setCuisine("all"));
        binding.chipVietnamese.setOnClickListener(v -> viewModel.setCuisine("vietnamese"));
        binding.chipKorean.setOnClickListener(v -> viewModel.setCuisine("korean"));
        binding.chipCafe.setOnClickListener(v -> viewModel.setCuisine("cafe"));
        binding.chipOther.setOnClickListener(v -> viewModel.setCuisine("other"));
        binding.favoritesSwitch.setOnCheckedChangeListener((button, checked) ->
                viewModel.setFavoritesOnly(checked));
        binding.sortButton.setOnClickListener(v -> {
            RestaurantListUiState current = viewModel.getState().getValue();
            String next = current == null || "recommended".equals(current.sort)
                    ? "name" : ("name".equals(current.sort) ? "newest" : "recommended");
            viewModel.setSort(next);
        });

        // Slide 9, 36, 38: observe the VIEW lifecycle, not the Fragment instance.
        viewModel.getState().observe(getViewLifecycleOwner(), ui -> {
            binding.progress.setVisibility(ui.loading ? View.VISIBLE : View.GONE);
            binding.emptyText.setVisibility(
                    !ui.loading && ui.restaurants.isEmpty() ? View.VISIBLE : View.GONE
            );
            if (ui.favoritesOnly && ui.favoriteCount == 0) {
                binding.emptyText.setText(R.string.empty_favorite_results);
            } else if (!ui.query.isEmpty() || !"all".equals(ui.cuisine)) {
                binding.emptyText.setText(R.string.empty_search_results);
            } else {
                binding.emptyText.setText(R.string.empty_restaurants);
            }
            adapter.submitList(ui.restaurants);
            if (!binding.searchInput.getText().toString().equals(ui.query)) {
                binding.searchInput.setText(ui.query);
                binding.searchInput.setSelection(binding.searchInput.length());
            }
            binding.favoritesSwitch.setChecked(ui.favoritesOnly);
            binding.resultCountText.setText(getString(R.string.result_count, ui.restaurants.size()));
            int orderLabel = "name".equals(ui.sort) ? R.string.sort_name
                    : ("newest".equals(ui.sort) ? R.string.sort_newest : R.string.sort_recommended);
            binding.sortButton.setContentDescription(getString(R.string.sort_accessibility,
                    getString(orderLabel)));
            for (int index = 0; index < binding.cuisineChips.getChildCount(); index++) {
                View child = binding.cuisineChips.getChildAt(index);
                if (child instanceof com.google.android.material.chip.Chip
                        && child.getTag() != null) {
                    com.google.android.material.chip.Chip chip =
                            (com.google.android.material.chip.Chip) child;
                    chip.setChecked(child.getTag().equals(ui.cuisine));
                }
            }
            binding.demoButton.setEnabled(!ui.demoBusy);
            binding.messageText.setVisibility(ui.messageRes == 0 ? View.GONE : View.VISIBLE);
            if (ui.messageRes != 0) binding.messageText.setText(ui.messageRes);
        });

        binding.demoButton.setOnClickListener(v -> viewModel.addDemo());

        binding.addButton.setOnClickListener(v -> NavHostFragment.findNavController(this)
                .navigate(R.id.action_list_to_add));
    }

}
