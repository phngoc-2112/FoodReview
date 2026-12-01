package com.example.foodreview.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

// Slide 21-22, 39: one restaurant has many dishes.
@Entity(tableName = "dishes", foreignKeys = @ForeignKey(
        entity = Restaurant.class, parentColumns = "id", childColumns = "restaurantId",
        onDelete = ForeignKey.CASCADE), indices = @Index("restaurantId"))
public final class Dish {
    @PrimaryKey(autoGenerate = true) public final long id;
    public final long restaurantId;
    @NonNull public final String name;
    public final long priceVnd;

    public Dish(long id, long restaurantId, @NonNull String name, long priceVnd) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.name = name;
        this.priceVnd = priceVnd;
    }
}
