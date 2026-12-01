package com.example.foodreview.ui;

import androidx.annotation.Nullable;
import com.example.foodreview.data.Dish;
import com.example.foodreview.data.Restaurant;
import com.example.foodreview.data.RestaurantDetails;
import com.example.foodreview.data.Review;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class RestaurantDetailUiState {
    public final boolean loading;
    @Nullable public final Restaurant restaurant;
    public final List<Dish> dishes;
    public final List<Review> reviews;
    public final double averageRating;
    public final boolean favoriteUpdating;
    public final boolean reviewSaving;
    public final int messageRes;
    public final String draftAuthor;
    public final String draftComment;
    public final int draftRating;

    public RestaurantDetailUiState(boolean loading, @Nullable RestaurantDetails details,
            boolean favoriteUpdating, boolean reviewSaving, int messageRes,
            String draftAuthor, String draftComment, int draftRating) {
        this.loading = loading;
        this.restaurant = details == null ? null : details.restaurant;
        List<Dish> dishList = new ArrayList<>();
        List<Review> reviewList = new ArrayList<>();
        if (details != null) {
            dishList.addAll(details.dishes);
            reviewList.addAll(details.reviews);
        }
        dishList.sort(Comparator.comparingLong(item -> item.id));
        reviewList.sort((a, b) -> Long.compare(b.at, a.at));
        this.dishes = Collections.unmodifiableList(dishList);
        this.reviews = Collections.unmodifiableList(reviewList);
        int sum = 0;
        for (Review review : reviewList) sum += review.rating;
        this.averageRating = reviewList.isEmpty() ? 0 : (double) sum / reviewList.size();
        this.favoriteUpdating = favoriteUpdating;
        this.reviewSaving = reviewSaving;
        this.messageRes = messageRes;
        this.draftAuthor = draftAuthor;
        this.draftComment = draftComment;
        this.draftRating = draftRating;
    }
}
