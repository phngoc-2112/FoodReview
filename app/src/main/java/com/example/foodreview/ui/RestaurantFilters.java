package com.example.foodreview.ui;

import com.example.foodreview.data.Restaurant;
import com.example.foodreview.data.RestaurantSummary;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Pure Java browse rules, shared by the list and restaurant presentation. */
public final class RestaurantFilters {
    private RestaurantFilters() {}

    public static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    }

    public static String category(Restaurant restaurant) {
        String words = " " + normalize(restaurant.cuisine + " " + restaurant.name) + " ";
        if (has(words, "ca phe", "cafe", "coffee", "tra sua")) return "cafe";
        if (has(words, "han quoc", "korean", "kimchi", "seoul")) return "korean";
        if (has(words, "viet", "vietnamese", "pho", "bun", "com", "banh mi",
                "hu tieu", "chao", "mien")) return "vietnamese";
        return "other";
    }

    private static boolean has(String words, String... candidates) {
        for (String candidate : candidates) {
            if (words.contains(" " + candidate + " ")) return true;
        }
        return false;
    }

    public static List<RestaurantSummary> filter(List<RestaurantSummary> source,
            String query, String cuisine, boolean favoritesOnly, String sort) {
        String normalizedQuery = normalize(query);
        String[] terms = normalizedQuery.isEmpty() ? new String[0] : normalizedQuery.split(" ");
        List<RestaurantSummary> results = new ArrayList<>();
        for (RestaurantSummary summary : source) {
            Restaurant item = summary.restaurant;
            if (favoritesOnly && !item.favorite) continue;
            if (!"all".equals(cuisine) && !category(item).equals(cuisine)) continue;
            String searchable = normalize(item.name + " " + item.address + " "
                    + item.cuisine + " " + item.district);
            boolean matches = true;
            for (String term : terms) {
                if (!searchable.contains(term)) {
                    matches = false;
                    break;
                }
            }
            if (matches) results.add(summary);
        }
        Comparator<RestaurantSummary> byName = Comparator
                .comparing((RestaurantSummary item) -> normalize(item.restaurant.name))
                .thenComparing(Comparator.comparingLong(
                        (RestaurantSummary item) -> item.restaurant.id).reversed());
        if ("newest".equals(sort)) {
            results.sort(Comparator.comparingLong(
                    (RestaurantSummary item) -> item.restaurant.id).reversed());
        } else if ("name".equals(sort)) {
            results.sort(byName);
        } else {
            results.sort(Comparator.comparingDouble(
                    (RestaurantSummary item) -> item.averageRating).reversed()
                    .thenComparing(Comparator.comparingInt(
                            (RestaurantSummary item) -> item.reviewCount).reversed())
                    .thenComparing(byName));
        }
        return results;
    }
}
