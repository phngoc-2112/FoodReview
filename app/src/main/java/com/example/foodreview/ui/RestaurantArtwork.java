package com.example.foodreview.ui;

import androidx.annotation.DrawableRes;
import com.example.foodreview.R;
import com.example.foodreview.data.Restaurant;

/** Illustrative photos belong only to the named demo venues, never to user-added places. */
public final class RestaurantArtwork {
    private RestaurantArtwork() {}

    @DrawableRes
    public static int forRestaurant(Restaurant restaurant) {
        switch (restaurant.name) {
            case "Seoul Grill": return R.drawable.photo_grill;
            case "Bếp Nhà Mây": return R.drawable.photo_bowl;
            case "Lặng Cà Phê": return R.drawable.photo_coffee;
            case "Bún Chả Góc Phố": return R.drawable.photo_noodles;
            case "Nori Kitchen": return R.drawable.photo_bowl;
            default: return R.drawable.restaurant_placeholder;
        }
    }
}
