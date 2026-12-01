package com.example.foodreview.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Restaurant.class, Dish.class, Review.class},
        version = 2, exportSchema = true)
public abstract class FoodReviewDatabase extends RoomDatabase {
    public abstract RestaurantDao restaurantDao();

    // Slide 23: preserve version-1 restaurants while adding new columns/tables.
    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE restaurants ADD COLUMN cuisine TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE restaurants ADD COLUMN district TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE restaurants ADD COLUMN openingHours TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE restaurants ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0");
            db.execSQL("CREATE TABLE IF NOT EXISTS dishes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, restaurantId INTEGER NOT NULL, name TEXT NOT NULL, priceVnd INTEGER NOT NULL, FOREIGN KEY(restaurantId) REFERENCES restaurants(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_dishes_restaurantId ON dishes (restaurantId)");
            db.execSQL("CREATE TABLE IF NOT EXISTS reviews (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, restaurantId INTEGER NOT NULL, author TEXT NOT NULL, comment TEXT NOT NULL, rating INTEGER NOT NULL, at INTEGER NOT NULL, FOREIGN KEY(restaurantId) REFERENCES restaurants(id) ON UPDATE NO ACTION ON DELETE CASCADE)");
            db.execSQL("CREATE INDEX IF NOT EXISTS index_reviews_restaurantId ON reviews (restaurantId)");
        }
    };
}
