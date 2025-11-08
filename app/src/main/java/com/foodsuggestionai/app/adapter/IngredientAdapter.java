package com.foodsuggestionai.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.foodsuggestionai.app.R;
import java.util.List;

public class IngredientAdapter extends RecyclerView.Adapter<IngredientAdapter.ViewHolder> {

    private final List<String> ingredients;
    private final OnIngredientRemoveListener removeListener;

    public interface OnIngredientRemoveListener {
        void onRemove(String ingredient);
    }

    public IngredientAdapter(List<String> ingredients, OnIngredientRemoveListener listener) {
        this.ingredients = ingredients;
        this.removeListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String ingredient = ingredients.get(position);
        holder.name.setText(ingredient);
        holder.removeButton.setOnClickListener(v -> removeListener.onRemove(ingredient));
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        ImageButton removeButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.ingredient_name);
            removeButton = itemView.findViewById(R.id.remove_button);
        }
    }
}
