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
import com.example.foodreview.data.RestaurantDetails;
import com.example.foodreview.data.RestaurantRepository;
import com.example.foodreview.data.Review;
import java.util.Objects;

public final class RestaurantDetailViewModel extends ViewModel {
    private final RestaurantRepository repository;
    private final SavedStateHandle savedState;
    private final long restaurantId;
    private final MediatorLiveData<RestaurantDetailUiState> state = new MediatorLiveData<>();
    private RestaurantDetails details;
    private boolean loading = true;
    private boolean favoriteUpdating;
    private boolean reviewSaving;
    private int messageRes;

    public RestaurantDetailViewModel(SavedStateHandle savedState,
                                     RestaurantRepository repository) {
        this.savedState = savedState;
        this.repository = repository;
        Long id = savedState.get("restaurantId");
        restaurantId = id == null ? 0 : id;
        publish();
        state.addSource(repository.observeDetails(restaurantId), value -> {
            details = value;
            loading = false;
            publish();
        });
    }

    public LiveData<RestaurantDetailUiState> getState() { return state; }

    private String draft(String key) {
        String value = savedState.get(key);
        return value == null ? "" : value;
    }

    private int draftRating() {
        Integer rating = savedState.get("reviewRating");
        return rating == null ? 5 : rating;
    }

    private void publish() {
        state.setValue(new RestaurantDetailUiState(loading, details, favoriteUpdating,
                reviewSaving, messageRes, draft("reviewAuthor"), draft("reviewComment"),
                draftRating()));
    }

    public void updateReviewDraft(String author, String comment, int rating) {
        if (reviewSaving) return;
        savedState.set("reviewAuthor", author);
        savedState.set("reviewComment", comment);
        savedState.set("reviewRating", rating);
        messageRes = 0;
        publish();
    }

    public void toggleFavorite() {
        if (details == null || favoriteUpdating) return;
        favoriteUpdating = true;
        messageRes = 0;
        publish();
        repository.toggleFavorite(restaurantId, new RestaurantRepository.SaveCallback() {
            @Override public void onSuccess() {
                favoriteUpdating = false;
                publish();
            }
            @Override public void onFailure() {
                favoriteUpdating = false;
                messageRes = R.string.operation_failed;
                publish();
            }
        });
    }

    public void saveReview() {
        if (details == null || reviewSaving) return;
        String author = draft("reviewAuthor").trim();
        String comment = draft("reviewComment").trim();
        int rating = draftRating();
        if (author.isEmpty() || comment.isEmpty() || rating < 1 || rating > 5) {
            messageRes = R.string.review_required;
            publish();
            return;
        }
        reviewSaving = true;
        messageRes = 0;
        publish();
        repository.addReview(new Review(0, restaurantId, author, comment,
                rating, System.currentTimeMillis()), new RestaurantRepository.SaveCallback() {
            @Override public void onSuccess() {
                reviewSaving = false;
                savedState.set("reviewComment", "");
                messageRes = R.string.review_saved;
                publish();
            }
            @Override public void onFailure() {
                reviewSaving = false;
                messageRes = R.string.operation_failed;
                publish();
            }
        });
    }

    public static final ViewModelProvider.Factory FACTORY =
            ViewModelProvider.Factory.from(new ViewModelInitializer<>(
                    RestaurantDetailViewModel.class, extras -> {
                        FoodReviewApplication app = (FoodReviewApplication)
                                Objects.requireNonNull(extras.get(APPLICATION_KEY));
                        return new RestaurantDetailViewModel(createSavedStateHandle(extras),
                                app.getRestaurantRepository());
                    }));
}
