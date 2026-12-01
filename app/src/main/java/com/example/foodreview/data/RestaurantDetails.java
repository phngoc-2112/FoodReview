package com.example.foodreview.data;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

// A query result, not a table. @Transaction on the DAO makes all reads consistent.
public class RestaurantDetails {
    @Embedded public Restaurant restaurant;
    @Relation(parentColumn = "id", entityColumn = "restaurantId")
    public List<Dish> dishes;
    @Relation(parentColumn = "id", entityColumn = "restaurantId")
    public List<Review> reviews;
}
