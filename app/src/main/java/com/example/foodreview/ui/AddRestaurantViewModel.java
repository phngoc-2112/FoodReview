package com.example.foodreview.ui;

import static androidx.lifecycle.SavedStateHandleSupport.createSavedStateHandle;
import static androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.ViewModelInitializer;
import com.example.foodreview.FoodReviewApplication;
import com.example.foodreview.R;
import com.example.foodreview.data.Restaurant;
import com.example.foodreview.data.RestaurantRepository;
import java.util.Objects;

public final class AddRestaurantViewModel extends ViewModel {
    private final SavedStateHandle savedState;
    private final RestaurantRepository repository;
    private final MutableLiveData<AddRestaurantUiState> state = new MutableLiveData<>();
    private boolean saving;
    private boolean saved;
    private int messageRes;

    public AddRestaurantViewModel(SavedStateHandle savedState,
                                  RestaurantRepository repository) {
        this.savedState = savedState;
        this.repository = repository;
        publish();
    }

    public LiveData<AddRestaurantUiState> getState() { return state; }

    private String draft(String key) {
        String value = savedState.get(key);
        return value == null ? "" : value;
    }

    private void publish() {
        state.setValue(new AddRestaurantUiState(
                draft("name"), draft("address"), draft("phone"),
                draft("cuisine"), draft("district"), draft("openingHours"),
                saving, saved, messageRes
        ));
    }

    public void updateDraft(String name, String address, String phone,
                            String cuisine, String district, String openingHours) {
        if (saving || saved) return;
        savedState.set("name", name);
        savedState.set("address", address);
        savedState.set("phone", phone);
        savedState.set("cuisine", cuisine);
        savedState.set("district", district);
        savedState.set("openingHours", openingHours);
        messageRes = 0;
        publish();
    }

    // Slide 38: validation belongs to the ViewModel.
    public void save() {
        if (saving || saved) return;
        String name = draft("name").trim();
        String address = draft("address").trim();
        String phone = draft("phone").trim();
        if (name.isEmpty() || address.isEmpty()) {
            messageRes = R.string.required_fields;
            publish();
            return;
        }

        saving = true;
        messageRes = 0;
        publish();
        repository.add(new Restaurant(0, name, address, phone,
                        draft("cuisine").trim(), draft("district").trim(),
                        draft("openingHours").trim(), false),
                new RestaurantRepository.SaveCallback() {
                    @Override
                    public void onSuccess() {
                        saving = false;
                        saved = true;
                        publish();
                    }

                    @Override
                    public void onFailure() {
                        saving = false;
                        messageRes = R.string.save_failed;
                        publish();
                    }
                });
    }

    // Slide 13: the screen acknowledges a one-shot status after receiving it.
    public void consumeSaved() {
        saved = false;
        publish();
    }

    public static final ViewModelProvider.Factory FACTORY =
            ViewModelProvider.Factory.from(new ViewModelInitializer<>(
                    AddRestaurantViewModel.class, extras -> {
                        FoodReviewApplication app = (FoodReviewApplication)
                                Objects.requireNonNull(extras.get(APPLICATION_KEY));
                        return new AddRestaurantViewModel(
                                createSavedStateHandle(extras), app.getRestaurantRepository()
                        );
                    }
            ));
}
