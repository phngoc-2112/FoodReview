package com.example.foodreview.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import java.util.List;

@Dao
public interface RestaurantDao {
    // Blocking write: the repository calls this on a background executor.
    @Insert
    long insert(Restaurant restaurant);

    // Room observes the table and runs this query asynchronously.
    @Query("SELECT * FROM restaurants ORDER BY name COLLATE NOCASE, id DESC")
    LiveData<List<Restaurant>> observeAll();

    // Aggregate reviews independently so each restaurant appears once, including unrated ones.
    @Query("SELECT restaurants.*, COALESCE(stats.averageRating, 0.0) AS averageRating, "
            + "COALESCE(stats.reviewCount, 0) AS reviewCount FROM restaurants LEFT JOIN "
            + "(SELECT restaurantId, AVG(rating) AS averageRating, COUNT(*) AS reviewCount "
            + "FROM reviews GROUP BY restaurantId) AS stats ON restaurants.id = stats.restaurantId "
            + "ORDER BY restaurants.name COLLATE NOCASE, restaurants.id DESC")
    LiveData<List<RestaurantSummary>> observeSummaries();

    @Transaction
    @Query("SELECT * FROM restaurants WHERE id = :restaurantId")
    LiveData<RestaurantDetails> observeDetails(long restaurantId);

    @Query("UPDATE restaurants SET favorite = NOT favorite WHERE id = :restaurantId")
    int toggleFavorite(long restaurantId);

    @Insert
    long insertDish(Dish dish);

    @Insert
    long insertReview(Review review);

    @Query("SELECT EXISTS(SELECT 1 FROM restaurants WHERE name = 'Seoul Grill' "
            + "AND address = '230 Trần Hưng Đạo' AND cuisine = 'Korean' AND district = 'Quận 5')")
    boolean hasDemoRestaurant();

    @Query("SELECT EXISTS(SELECT 1 FROM restaurants WHERE name = :name AND address = :address)")
    boolean containsRestaurant(String name, String address);
}
