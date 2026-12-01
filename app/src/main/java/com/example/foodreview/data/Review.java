package com.example.foodreview.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "reviews", foreignKeys = @ForeignKey(
        entity = Restaurant.class, parentColumns = "id", childColumns = "restaurantId",
        onDelete = ForeignKey.CASCADE), indices = @Index("restaurantId"))
public final class Review {
    @PrimaryKey(autoGenerate = true) public final long id;
    public final long restaurantId;
    @NonNull public final String author;
    @NonNull public final String comment;
    public final int rating;
    public final long at;

    public Review(long id, long restaurantId, @NonNull String author,
                  @NonNull String comment, int rating, long at) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.author = author;
        this.comment = comment;
        this.rating = rating;
        this.at = at;
    }
}
