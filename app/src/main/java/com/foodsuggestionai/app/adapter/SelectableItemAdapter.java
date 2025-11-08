package com.foodsuggestionai.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.model.SelectableItem;

import java.util.ArrayList;
import java.util.List;

public class SelectableItemAdapter extends RecyclerView.Adapter<SelectableItemAdapter.ViewHolder> {
    
    private List<SelectableItem> items;
    private Context context;
    private OnItemClickListener onItemClickListener;
    private boolean multiSelect;
    private int maxSelections;
    
    public interface OnItemClickListener {
        void onItemClick(SelectableItem item, int position);
    }
    
    public SelectableItemAdapter(Context context, List<SelectableItem> items, boolean multiSelect) {
        this.context = context;
        this.items = items;
        this.multiSelect = multiSelect;
        this.maxSelections = Integer.MAX_VALUE;
    }
    
    public SelectableItemAdapter(Context context, List<SelectableItem> items, boolean multiSelect, int maxSelections) {
        this.context = context;
        this.items = items;
        this.multiSelect = multiSelect;
        this.maxSelections = maxSelections;
    }
    
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_selectable_card, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SelectableItem item = items.get(position);
        
        holder.titleText.setText(item.getName());
        
        // Set description if available
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            holder.descriptionText.setVisibility(View.VISIBLE);
            holder.descriptionText.setText(item.getDescription());
        } else {
            holder.descriptionText.setVisibility(View.GONE);
        }
        
        // Update selection state
        updateCardAppearance(holder, item);
        
        // Set click listener
        holder.cardView.setOnClickListener(v -> {
            if (item.isEnabled()) {
                handleItemClick(item, position);
            }
        });
        
        // Update enabled state
        holder.cardView.setAlpha(item.isEnabled() ? 1.0f : 0.5f);
        holder.cardView.setClickable(item.isEnabled());
    }
    
    private void handleItemClick(SelectableItem item, int position) {
        if (multiSelect) {
            // Handle multi-select logic
            if (item.isSelected()) {
                // Deselect item
                item.setSelected(false);
                updateSelectionLimits();
            } else {
                // Check if we can select more items
                int selectedCount = getSelectedCount();
                if (selectedCount < maxSelections) {
                    item.setSelected(true);
                    updateSelectionLimits();
                }
            }
        } else {
            // Handle single select logic
            // Deselect all other items
            for (SelectableItem otherItem : items) {
                otherItem.setSelected(false);
            }
            // Select this item
            item.setSelected(true);
        }
        
        notifyDataSetChanged();
        
        if (onItemClickListener != null) {
            onItemClickListener.onItemClick(item, position);
        }
    }
    
    private void updateSelectionLimits() {
        int selectedCount = getSelectedCount();
        
        if (selectedCount >= maxSelections) {
            // Disable unselected items
            for (SelectableItem item : items) {
                if (!item.isSelected()) {
                    item.setEnabled(false);
                }
            }
        } else {
            // Enable all items
            for (SelectableItem item : items) {
                item.setEnabled(true);
            }
        }
    }
    
    private int getSelectedCount() {
        int count = 0;
        for (SelectableItem item : items) {
            if (item.isSelected()) {
                count++;
            }
        }
        return count;
    }
    
    private void updateCardAppearance(ViewHolder holder, SelectableItem item) {
        // Create drawable for border effect
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setCornerRadius(dpToPx(12));
        
        if (item.isSelected()) {
            // Selected state - orange background, white text, darker orange border
            drawable.setColor(ContextCompat.getColor(context, R.color.primary_orange));
            drawable.setStroke(dpToPx(2), ContextCompat.getColor(context, R.color.primary_orange_dark));
            
            holder.titleText.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            holder.descriptionText.setTextColor(ContextCompat.getColor(context, android.R.color.white));
            holder.checkIcon.setVisibility(View.VISIBLE);
            
            // Add elevation for selected state
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                holder.cardView.setCardElevation(6f);
            }
        } else if (!item.isEnabled()) {
            // Disabled state - light gray background and border
            drawable.setColor(ContextCompat.getColor(context, R.color.background_light_gray));
            drawable.setStroke(dpToPx(1), ContextCompat.getColor(context, R.color.border_light));
            
            holder.titleText.setTextColor(ContextCompat.getColor(context, R.color.text_light_gray));
            holder.descriptionText.setTextColor(ContextCompat.getColor(context, R.color.text_light_gray));
            holder.checkIcon.setVisibility(View.GONE);
            
            // Reduced elevation for disabled state
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                holder.cardView.setCardElevation(1f);
            }
        } else {
            // Unselected state - white background, dark text, medium gray border
            drawable.setColor(ContextCompat.getColor(context, android.R.color.white));
            drawable.setStroke(dpToPx(1), ContextCompat.getColor(context, R.color.border_medium));
            
            holder.titleText.setTextColor(ContextCompat.getColor(context, R.color.text_dark));
            holder.descriptionText.setTextColor(ContextCompat.getColor(context, R.color.text_gray));
            holder.checkIcon.setVisibility(View.GONE);
            
            // Normal elevation for unselected state
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                holder.cardView.setCardElevation(2f);
            }
        }
        
        // Apply the drawable as background
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.JELLY_BEAN) {
            holder.cardView.setBackground(drawable);
        } else {
            holder.cardView.setBackgroundDrawable(drawable);
        }
        
        // Disable CardView's own background to show our custom drawable
        holder.cardView.setCardBackgroundColor(android.graphics.Color.TRANSPARENT);
    }
    
    private int dpToPx(int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    public List<SelectableItem> getSelectedItems() {
        List<SelectableItem> selectedItems = new ArrayList<>();
        for (SelectableItem item : items) {
            if (item.isSelected()) {
                selectedItems.add(item);
            }
        }
        return selectedItems;
    }
    
    public void clearSelections() {
        for (SelectableItem item : items) {
            item.setSelected(false);
            item.setEnabled(true);
        }
        notifyDataSetChanged();
    }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView titleText;
        TextView descriptionText;
        ImageView checkIcon;
        
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            titleText = itemView.findViewById(R.id.title_text);
            descriptionText = itemView.findViewById(R.id.description_text);
            checkIcon = itemView.findViewById(R.id.check_icon);
        }
    }
}
