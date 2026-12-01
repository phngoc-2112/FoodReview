package com.example.foodreview.ui;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.ViewModelInitializer;
import com.example.foodreview.FoodReviewApplication;
import com.example.foodreview.R;
import com.example.foodreview.data.RestaurantRepository;
import com.example.foodreview.data.RestaurantSummary;
import java.util.Collections;
import java.util.Objects;
import java.util.List;

public final class RestaurantListViewModel extends ViewModel {
    private final MediatorLiveData<RestaurantListUiState> state =
            new MediatorLiveData<>();
    private final RestaurantRepository repository;
    private final SavedStateHandle savedState;
    private List<RestaurantSummary> restaurants = Collections.emptyList();
    private boolean loading = true;
    private boolean demoBusy;
    private int messageRes;

    public RestaurantListViewModel(RestaurantRepository repository) {
        this(new SavedStateHandle(), repository);
    }

    public RestaurantListViewModel(SavedStateHandle savedState, RestaurantRepository repository) {
        this.savedState = savedState;
        this.repository = repository;
        publish();
        state.addSource(repository.observeSummaries(), items -> {
            restaurants = items == null ? Collections.emptyList() : items;
            loading = false;
            publish();
        });
    }

    private String value(String key, String fallback) {
        String value = savedState.get(key);
        return value == null ? fallback : value;
    }

    private void publish() {
        String query = value("browseQuery", "");
        String cuisine = value("browseCuisine", "all");
        String sort = value("browseSort", "recommended");
        boolean favoritesOnly = Boolean.TRUE.equals(savedState.get("browseFavoritesOnly"));
        int favoriteCount = 0;
        for (RestaurantSummary item : restaurants) if (item.restaurant.favorite) favoriteCount++;
        state.setValue(new RestaurantListUiState(loading,
                RestaurantFilters.filter(restaurants, query, cuisine, favoritesOnly, sort),
                demoBusy, messageRes, query, cuisine, favoritesOnly, sort,
                restaurants.size(), favoriteCount));
    }

    public void setQuery(String query) {
        String next = query == null ? "" : query;
        if (value("browseQuery", "").equals(next)) return;
        savedState.set("browseQuery", next);
        publish();
    }

    public void setCuisine(String cuisine) {
        if (!"all".equals(cuisine) && !"vietnamese".equals(cuisine)
                && !"korean".equals(cuisine) && !"cafe".equals(cuisine)
                && !"other".equals(cuisine)) return;
        if (value("browseCuisine", "all").equals(cuisine)) return;
        savedState.set("browseCuisine", cuisine);
        publish();
    }

    public void setFavoritesOnly(boolean favoritesOnly) {
        if (Boolean.TRUE.equals(savedState.get("browseFavoritesOnly")) == favoritesOnly) return;
        savedState.set("browseFavoritesOnly", favoritesOnly);
        publish();
    }

    public void setSort(String sort) {
        if (!"recommended".equals(sort) && !"name".equals(sort)
                && !"newest".equals(sort)) return;
        if (value("browseSort", "recommended").equals(sort)) return;
        savedState.set("browseSort", sort);
        publish();
    }

    public void addDemo() {
        if (demoBusy) return;
        demoBusy = true;
        messageRes = 0;
        publish();
        repository.addDemo(new RestaurantRepository.SaveCallback() {
            @Override public void onSuccess() {
                demoBusy = false;
                messageRes = R.string.demo_ready;
                publish();
            }
            @Override public void onFailure() {
                demoBusy = false;
                messageRes = R.string.operation_failed;
                publish();
            }
        });
    }

    public void toggleFavorite(long restaurantId) {
        repository.toggleFavorite(restaurantId, new RestaurantRepository.SaveCallback() {
            @Override public void onSuccess() { }
            @Override public void onFailure() { messageRes = R.string.operation_failed; publish(); }
        });
    }

    public LiveData<RestaurantListUiState> getState() { return state; }

    public static final ViewModelProvider.Factory FACTORY =
            ViewModelProvider.Factory.from(new ViewModelInitializer<>(
                    RestaurantListViewModel.class, extras -> {
                        FoodReviewApplication app = (FoodReviewApplication)
                                Objects.requireNonNull(extras.get(APPLICATION_KEY));
                        return new RestaurantListViewModel(createSavedStateHandle(extras),
                                app.getRestaurantRepository());
                    }
            ));
}
