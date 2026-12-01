package com.example.foodreview.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ColumnInfo;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

// Slide 18, 34, 37: one object is one row in the restaurants table.
@Entity(tableName = "restaurants")
public final class Restaurant {
    @PrimaryKey(autoGenerate = true)
    public final long id;
    @NonNull public final String name;
    @NonNull public final String address;
    @NonNull public final String phone;
    @NonNull @ColumnInfo(defaultValue = "''") public final String cuisine;
    @NonNull @ColumnInfo(defaultValue = "''") public final String district;
    @NonNull @ColumnInfo(defaultValue = "''") public final String openingHours;
    @ColumnInfo(defaultValue = "0") public final boolean favorite;

    @Ignore
    public Restaurant(long id, @NonNull String name,
                      @NonNull String address, @NonNull String phone) {
        this(id, name, address, phone, "", "", "", false);
    }

    public Restaurant(long id, @NonNull String name, @NonNull String address,
                      @NonNull String phone, @NonNull String cuisine,
                      @NonNull String district, @NonNull String openingHours,
                      boolean favorite) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.phone = phone;
        this.cuisine = cuisine;
        this.district = district;
        this.openingHours = openingHours;
        this.favorite = favorite;
    }
}
