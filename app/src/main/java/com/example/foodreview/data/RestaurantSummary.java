package com.example.foodreview.data;

import androidx.annotation.NonNull;
import androidx.room.Embedded;
import androidx.room.Ignore;

/** The restaurant and its live review totals for a browse card. */
public final class RestaurantSummary {
    @NonNull @Embedded public Restaurant restaurant;
    public double averageRating;
    public int reviewCount;

    /** Required by Room for projection mapping. */
    public RestaurantSummary() {
        restaurant = null;
    }

    @Ignore
    public RestaurantSummary(@NonNull Restaurant restaurant, double averageRating,
                             int reviewCount) {
        this.restaurant = restaurant;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }
}
