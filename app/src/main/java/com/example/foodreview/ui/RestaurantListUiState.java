package com.example.foodreview.ui;

import com.example.foodreview.data.RestaurantSummary;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RestaurantListUiState {
    public final boolean loading;
    public final List<RestaurantSummary> restaurants;
    public final boolean demoBusy;
    public final int messageRes;

    public final String query;
    public final String cuisine;
    public final boolean favoritesOnly;
    public final String sort;
    public final int totalCount;
    public final int favoriteCount;

    public RestaurantListUiState(boolean loading, List<RestaurantSummary> restaurants,
            boolean demoBusy, int messageRes, String query, String cuisine,
            boolean favoritesOnly, String sort, int totalCount, int favoriteCount) {
        this.loading = loading;
        this.restaurants = Collections.unmodifiableList(new ArrayList<>(restaurants));
        this.demoBusy = demoBusy;
        this.messageRes = messageRes;
        this.query = query;
        this.cuisine = cuisine;
        this.favoritesOnly = favoritesOnly;
        this.sort = sort;
        this.totalCount = totalCount;
        this.favoriteCount = favoriteCount;
    }
}
