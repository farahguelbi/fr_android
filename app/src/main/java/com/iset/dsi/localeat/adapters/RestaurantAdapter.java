package com.iset.dsi.localeat.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.iset.dsi.localeat.R;
import com.iset.dsi.localeat.models.Restaurant;

import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.Holder> {

    private final List<Restaurant> restaurants;
    private final OnRestaurantClickListener listener;

    // Click listener interface
    public interface OnRestaurantClickListener {
        void onRestaurantClick(Restaurant restaurant);
    }

    // Constructor
    public RestaurantAdapter(List<Restaurant> restaurants, OnRestaurantClickListener listener) {
        this.restaurants = restaurants;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_restaurant, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Restaurant restaurant = restaurants.get(position);
        holder.bind(restaurant, listener);
    }

    @Override
    public int getItemCount() {
        return restaurants.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        TextView tvName, tvAddress, tvType;
        ImageView ivFavorite;

        Holder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRestaurantName);
            tvAddress = itemView.findViewById(R.id.tvRestaurantAddress);
            tvType = itemView.findViewById(R.id.tvPlaceType);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
        }

        void bind(Restaurant restaurant, OnRestaurantClickListener listener) {
            tvName.setText(restaurant.getName());
            tvAddress.setText(restaurant.getAddress());
            tvType.setText(restaurant.getDisplayType());

            // Click to open details
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRestaurantClick(restaurant);
                }
            });
        }
    }
}