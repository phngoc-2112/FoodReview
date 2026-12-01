package com.example.foodreview.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.foodreview.data.RestaurantSummary;
import com.example.foodreview.databinding.ItemRestaurantBinding;

public final class RestaurantAdapter
        extends ListAdapter<RestaurantSummary, RestaurantAdapter.Holder> {

    public interface OnRestaurantClick { void onClick(long restaurantId); }
    public interface OnFavoriteClick { void onClick(long restaurantId); }
    private final OnRestaurantClick onRestaurantClick;
    private final OnFavoriteClick onFavoriteClick;

    private static final DiffUtil.ItemCallback<RestaurantSummary> DIFF =
            new DiffUtil.ItemCallback<RestaurantSummary>() {
                @Override
                public boolean areItemsTheSame(@NonNull RestaurantSummary oldItem,
                                               @NonNull RestaurantSummary newItem) {
                    return oldItem.restaurant.id == newItem.restaurant.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull RestaurantSummary oldItem,
                                                  @NonNull RestaurantSummary newItem) {
                    return oldItem.restaurant.name.equals(newItem.restaurant.name)
                            && oldItem.restaurant.address.equals(newItem.restaurant.address)
                            && oldItem.restaurant.phone.equals(newItem.restaurant.phone)
                            && oldItem.restaurant.cuisine.equals(newItem.restaurant.cuisine)
                            && oldItem.restaurant.district.equals(newItem.restaurant.district)
                            && oldItem.restaurant.favorite == newItem.restaurant.favorite
                            && Double.compare(oldItem.averageRating, newItem.averageRating) == 0
                            && oldItem.reviewCount == newItem.reviewCount;
                }
            };

    public RestaurantAdapter(OnRestaurantClick onRestaurantClick) {
        this(onRestaurantClick, restaurantId -> { });
    }

    public RestaurantAdapter(OnRestaurantClick onRestaurantClick, OnFavoriteClick onFavoriteClick) {
        super(DIFF);
        this.onRestaurantClick = onRestaurantClick;
        this.onFavoriteClick = onFavoriteClick;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(ItemRestaurantBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        RestaurantSummary summary = getItem(position);
        com.example.foodreview.data.Restaurant item = summary.restaurant;
        holder.binding.getRoot().setOnClickListener(v -> onRestaurantClick.onClick(item.id));
        holder.binding.nameText.setText(item.name);
        holder.binding.addressText.setText(item.address);
        holder.binding.phoneText.setText(item.phone);
        holder.binding.phoneText.setVisibility(
                item.phone.isEmpty() ? View.GONE : View.VISIBLE
        );
        holder.binding.restaurantImage.setImageResource(RestaurantArtwork.forRestaurant(item));
        String category = item.cuisine.isEmpty() ? item.district
                : item.cuisine + (item.district.isEmpty() ? "" : " · " + item.district);
        holder.binding.categoryText.setText(category);
        holder.binding.categoryText.setVisibility(category.isEmpty() ? View.GONE : View.VISIBLE);
        holder.binding.ratingText.setText(summary.reviewCount == 0
                ? holder.binding.getRoot().getContext().getString(com.example.foodreview.R.string.no_rating_short)
                : String.format(java.util.Locale.getDefault(), "★ %.1f", summary.averageRating));
        holder.binding.reviewCountText.setText(summary.reviewCount == 0
                ? holder.binding.getRoot().getContext().getString(com.example.foodreview.R.string.new_place)
                : holder.binding.getRoot().getContext().getString(
                        com.example.foodreview.R.string.review_count_short, summary.reviewCount));
        holder.binding.favoriteButton.setVisibility(View.VISIBLE);
        holder.binding.favoriteButton.setImageResource(item.favorite
                ? com.example.foodreview.R.drawable.ic_favorite
                : com.example.foodreview.R.drawable.ic_favorite_border);
        holder.binding.favoriteButton.setContentDescription(holder.binding.getRoot().getContext()
                .getString(item.favorite ? com.example.foodreview.R.string.remove_favorite
                        : com.example.foodreview.R.string.add_favorite));
        holder.binding.favoriteButton.setOnClickListener(v -> onFavoriteClick.onClick(item.id));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemRestaurantBinding binding;

        Holder(ItemRestaurantBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
