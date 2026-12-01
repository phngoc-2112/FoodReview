package com.example.foodreview;

import android.app.Application;
import androidx.room.Room;
import com.example.foodreview.data.FoodReviewDatabase;
import com.example.foodreview.data.RestaurantRepository;
import com.example.foodreview.util.AppExecutors;

// Slide 20, 31: build shared dependencies once and register in Manifest.
public class FoodReviewApplication extends Application {
    private final AppExecutors executors = new AppExecutors();
    private RestaurantRepository restaurantRepository;

    @Override
    public void onCreate() {
        super.onCreate();
        FoodReviewDatabase database = Room.databaseBuilder(
                this, FoodReviewDatabase.class, "food-review.db"
        ).addMigrations(FoodReviewDatabase.MIGRATION_1_2).build();
        restaurantRepository = new RestaurantRepository(
                database, executors.diskIO(), executors.mainThread()
        );
    }

    public RestaurantRepository getRestaurantRepository() {
        return restaurantRepository;
    }
}
