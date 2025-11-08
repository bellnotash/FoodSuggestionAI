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
import com.foodsuggestionai.app.model.FoodSuggestion;

import java.util.List;

public class FoodSuggestionAdapter extends RecyclerView.Adapter<FoodSuggestionAdapter.ViewHolder> {

    public interface OnFoodClickListener {
        void onFoodClick(FoodSuggestion food);
    }

    private final List<FoodSuggestion> foodList;
    private final Context context;
    private final OnFoodClickListener listener;

    public FoodSuggestionAdapter(Context context, List<FoodSuggestion> foodList, OnFoodClickListener listener) {
        this.context = context;
        this.foodList = foodList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FoodSuggestion food = foodList.get(position);

        holder.foodName.setText(food.getName());
        holder.foodDescription.setText(food.getDescription());
        holder.matchPercentText.setText(String.format("Match: %.1f%%", food.getMatchPercent() * 100));

        // Load ảnh bằng Glide
        Glide.with(context)
                .load(food.getImageUrl())
                .placeholder(R.drawable.ic_restaurant_black_24dp)
                .centerCrop()
                .into(holder.foodImage);

        // Cập nhật icon yêu thích (❤️)
        holder.favoriteButton.setImageResource(
                food.isFavorite()
                        ? R.drawable.ic_favorite_black_24dp
                        : R.drawable.ic_favorite_outline_24dp
        );

        // Sự kiện khi nhấn nút ❤️
        holder.favoriteButton.setOnClickListener(v -> {
            food.setFavorite(!food.isFavorite());
            notifyItemChanged(position);
            String msg = food.isFavorite()
                    ? "Added " + food.getName() + " to favorites ❤️"
                    : "Removed " + food.getName() + " from favorites";
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
        });

        // Sự kiện click vào toàn bộ item → mở chi tiết
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFoodClick(food);
            } else {
                Toast.makeText(context, "View details for " + food.getName(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return foodList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView foodImage;
        TextView foodName, foodDescription, matchPercentText;
        ImageButton favoriteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            foodImage = itemView.findViewById(R.id.imageView_food);
            foodName = itemView.findViewById(R.id.textView_food_name);
            foodDescription = itemView.findViewById(R.id.textView_food_description);
            favoriteButton = itemView.findViewById(R.id.button_favorite);
            matchPercentText = itemView.findViewById(R.id.text_match_percent);
        }
    }
}
