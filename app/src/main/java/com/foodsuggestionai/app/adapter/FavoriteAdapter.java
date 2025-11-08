package com.foodsuggestionai.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.model.FavoriteItem;
import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.ViewHolder> {

    public interface OnFavoriteClickListener {
        void onRemoveFavorite(FavoriteItem item);
        void onClick(FavoriteItem item);
    }

    private final Context context;
    private final List<FavoriteItem> favorites;
    private final OnFavoriteClickListener listener;

    public FavoriteAdapter(Context context, List<FavoriteItem> favorites, OnFavoriteClickListener listener) {
        this.context = context;
        this.favorites = favorites;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FavoriteItem item = favorites.get(position);
        FavoriteItem.Dish dish = item.getDish();

        holder.name.setText(dish.getTitle());
        holder.description.setText(dish.getDescription().isEmpty() ? "No description available" : dish.getDescription());

        Glide.with(context)
                .load(dish.getImageUrl())
                .placeholder(R.drawable.ic_restaurant_black_24dp)
                .centerCrop()
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> listener.onClick(item));

        holder.removeButton.setOnClickListener(v -> {
            listener.onRemoveFavorite(item);
            Toast.makeText(context, "Removed " + dish.getTitle() + " from favorites 💔", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return favorites.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, description;
        ImageButton removeButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imageView_favorite_food);
            name = itemView.findViewById(R.id.textView_favorite_name);
            description = itemView.findViewById(R.id.textView_favorite_description);
            removeButton = itemView.findViewById(R.id.button_remove_favorite);
        }
    }
}
