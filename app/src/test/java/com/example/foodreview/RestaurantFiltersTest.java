package com.example.foodreview;

import com.example.foodreview.data.Restaurant;
import com.example.foodreview.data.RestaurantSummary;
import com.example.foodreview.ui.RestaurantFilters;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class RestaurantFiltersTest {
    private static RestaurantSummary restaurant(long id, String name, String address,
            String cuisine, boolean favorite, double rating) {
        return new RestaurantSummary(new Restaurant(id, name, address, "", cuisine,
                "Quận 1", "", favorite), rating, rating == 0 ? 0 : 2);
    }

    @Test public void normalizesVietnameseAccentsAndD() {
        assertEquals("quan 1", RestaurantFilters.normalize("Quận 1"));
        assertEquals("da nang", RestaurantFilters.normalize("Đà Nẵng"));
    }

    @Test public void filtersByAccentInsensitiveTermsCuisineAndFavorites() {
        List<RestaurantSummary> all = Arrays.asList(
                restaurant(1, "Bún Chả Góc Phố", "42 Võ Văn Tần", "Món Việt", true, 4.5),
                restaurant(2, "Seoul Grill", "230 Trần Hưng Đạo", "Korean", false, 4.0));
        List<RestaurantSummary> result = RestaurantFilters.filter(all, "bun cha", "vietnamese",
                true, "recommended");
        assertEquals(1, result.size());
        assertEquals("Bún Chả Góc Phố", result.get(0).restaurant.name);
    }

    @Test public void recommendedSortPutsHighestRatedFirst() {
        List<RestaurantSummary> all = Arrays.asList(
                restaurant(1, "A", "", "Món Việt", false, 3.0),
                restaurant(2, "B", "", "Món Việt", false, 4.9));
        assertEquals("B", RestaurantFilters.filter(all, "", "all", false,
                "recommended").get(0).restaurant.name);
    }
}
