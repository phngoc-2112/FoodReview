package com.example.foodreview.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import com.example.foodreview.R;
import com.example.foodreview.data.Dish;
import com.example.foodreview.data.Restaurant;
import com.example.foodreview.data.Review;
import com.example.foodreview.databinding.FragmentRestaurantDetailBinding;
import com.example.foodreview.databinding.ItemDishBinding;
import com.example.foodreview.databinding.ItemReviewBinding;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RestaurantDetailFragment extends Fragment {
    public RestaurantDetailFragment() { super(R.layout.fragment_restaurant_detail); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentRestaurantDetailBinding binding = FragmentRestaurantDetailBinding.bind(view);
        RestaurantDetailViewModel viewModel = new ViewModelProvider(
                this, RestaurantDetailViewModel.FACTORY
        ).get(RestaurantDetailViewModel.class);
        boolean[] rendering = {false};
        Runnable updateDraft = () -> {
            if (!rendering[0]) viewModel.updateReviewDraft(
                    binding.authorInput.getText().toString(),
                    binding.reviewInput.getText().toString(),
                    Math.round(binding.ratingInput.getRating()));
        };
        watch(binding.authorInput, updateDraft);
        watch(binding.reviewInput, updateDraft);
        binding.ratingInput.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (fromUser) updateDraft.run();
        });
        binding.backButton.setOnClickListener(v -> NavHostFragment
                .findNavController(this).popBackStack());
        binding.favoriteButton.setOnClickListener(v -> viewModel.toggleFavorite());
        binding.submitReviewButton.setOnClickListener(v -> {
            updateDraft.run();
            viewModel.saveReview();
        });
        binding.writeReviewButton.setOnClickListener(v -> binding.detailScroll.smoothScrollTo(
                0, binding.reviewForm.getTop()));

        NumberFormat money = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        money.setCurrency(Currency.getInstance("VND"));
        money.setMaximumFractionDigits(0);
        viewModel.getState().observe(getViewLifecycleOwner(), ui -> {
            binding.progress.setVisibility(ui.loading ? View.VISIBLE : View.GONE);
            binding.notFoundText.setVisibility(
                    !ui.loading && ui.restaurant == null ? View.VISIBLE : View.GONE);
            binding.detailScroll.setVisibility(ui.restaurant == null ? View.GONE : View.VISIBLE);
            Restaurant item = ui.restaurant;
            if (item == null) return;

            binding.restaurantImage.setImageResource(RestaurantArtwork.forRestaurant(item));
            binding.nameText.setText(item.name);
            String category = item.cuisine.isEmpty() ? item.district : item.cuisine
                    + (item.district.isEmpty() ? "" : " · " + item.district);
            binding.categoryText.setText(category);
            binding.categoryText.setVisibility(category.isEmpty() ? View.GONE : View.VISIBLE);
            binding.ratingText.setText(ui.reviews.isEmpty() ? getString(R.string.no_ratings)
                    : getString(R.string.rating_summary, ui.averageRating, ui.reviews.size()));
            binding.reviewCountText.setText(getString(R.string.detail_review_count, ui.reviews.size()));
            binding.addressText.setText(item.address);
            binding.openingHoursText.setText(item.openingHours.isEmpty()
                    ? getString(R.string.not_provided) : item.openingHours);
            binding.phoneText.setText(item.phone.isEmpty()
                    ? getString(R.string.not_provided) : item.phone);
            binding.phoneSection.setEnabled(!item.phone.isEmpty());
            binding.phoneSection.setOnClickListener(v -> {
                if (item.phone.isEmpty()) return;
                try {
                    startActivity(new Intent(Intent.ACTION_DIAL,
                            Uri.fromParts("tel", item.phone, null)));
                } catch (ActivityNotFoundException exception) {
                    Toast.makeText(requireContext(), R.string.no_dialer, Toast.LENGTH_SHORT).show();
                }
            });
            binding.favoriteButton.setImageResource(item.favorite
                    ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            binding.favoriteButton.setContentDescription(getString(item.favorite
                    ? R.string.remove_favorite : R.string.add_favorite));
            binding.favoriteButton.setEnabled(!ui.favoriteUpdating);

            binding.dishesContainer.removeAllViews();
            LayoutInflater inflater = getLayoutInflater();
            for (Dish dish : ui.dishes) {
                ItemDishBinding row = ItemDishBinding.inflate(inflater,
                        binding.dishesContainer, false);
                row.nameText.setText(dish.name);
                row.priceText.setText(money.format(dish.priceVnd));
                binding.dishesContainer.addView(row.getRoot());
            }
            binding.emptyDishesText.setVisibility(ui.dishes.isEmpty() ? View.VISIBLE : View.GONE);
            binding.reviewsContainer.removeAllViews();
            for (Review review : ui.reviews) {
                ItemReviewBinding row = ItemReviewBinding.inflate(inflater,
                        binding.reviewsContainer, false);
                row.authorText.setText(review.author);
                String author = review.author.trim();
                row.avatarText.setText(author.isEmpty() ? "?" : author.substring(0, 1).toUpperCase(Locale.getDefault()));
                row.dateText.setText(new SimpleDateFormat("d MMM yyyy", Locale.getDefault())
                        .format(new Date(review.at)));
                row.ratingText.setText(getString(R.string.review_rating, review.rating));
                row.commentText.setText(review.comment);
                binding.reviewsContainer.addView(row.getRoot());
            }
            binding.emptyReviewsText.setVisibility(ui.reviews.isEmpty() ? View.VISIBLE : View.GONE);

            rendering[0] = true;
            setTextIfDifferent(binding.authorInput, ui.draftAuthor);
            setTextIfDifferent(binding.reviewInput, ui.draftComment);
            if (binding.ratingInput.getRating() != ui.draftRating) {
                binding.ratingInput.setRating(ui.draftRating);
            }
            rendering[0] = false;
            binding.authorInput.setEnabled(!ui.reviewSaving);
            binding.reviewInput.setEnabled(!ui.reviewSaving);
            binding.ratingInput.setEnabled(!ui.reviewSaving);
            binding.submitReviewButton.setEnabled(!ui.reviewSaving);
            binding.reviewProgress.setVisibility(ui.reviewSaving ? View.VISIBLE : View.GONE);
            binding.messageText.setVisibility(ui.messageRes == 0 ? View.GONE : View.VISIBLE);
            if (ui.messageRes != 0) binding.messageText.setText(ui.messageRes);
        });
    }

    private static void setTextIfDifferent(EditText input, String value) {
        if (!input.getText().toString().equals(value)) input.setText(value);
    }

    private static void watch(EditText input, Runnable action) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable text) { action.run(); }
        });
    }
}
