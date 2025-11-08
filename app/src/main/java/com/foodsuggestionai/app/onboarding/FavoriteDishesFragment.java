package com.foodsuggestionai.app.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.adapter.SelectableItemAdapter;
import com.foodsuggestionai.app.model.OnboardingData;
import com.foodsuggestionai.app.model.SelectableItem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoriteDishesFragment extends OnboardingStepFragment {
    
    private static final int MAX_SELECTIONS = 5;
    
    // Complete list of popular dishes from all cuisines - EXACTLY as provided by user
    private static final String[][] ALL_POPULAR_DISHES = {
        {"pho", "Pho Bo", "Vietnamese"},
        {"banh_mi", "Banh Mi", "Vietnamese"},
        {"com_tam", "Com Tam", "Vietnamese"},
        {"bun_cha", "Bun Cha", "Vietnamese"},
        {"sushi", "Sushi", "Japanese"},
        {"ramen", "Ramen", "Japanese"},
        {"kimbap", "Kimbap", "Korean"},
        {"kimchi", "Kimchi", "Korean"},
        {"pad_thai", "Pad Thai", "Thai"},
        {"tom_yum", "Tom Yum", "Thai"},
        {"kung_pao", "Kung Pao Chicken", "Chinese"},
        {"fried_rice", "Fried Rice", "Chinese"},
        {"curry", "Curry", "Indian"},
        {"naan", "Naan Bread", "Indian"},
        {"pizza", "Pizza", "Italian"},
        {"pasta", "Pasta", "Italian"},
        {"croissant", "Croissant", "French"},
        {"ratatouille", "Ratatouille", "French"},
        {"tacos", "Tacos", "Mexican"},
        {"guacamole", "Guacamole", "Mexican"}
    };

    // Map of cuisine to popular dishes for filtering
    private static final Map<String, String[][]> CUISINE_DISHES = new HashMap<String, String[][]>() {{
        put("vietnamese", new String[][]{
            {"pho", "Pho Bo", "Vietnamese"},
            {"banh_mi", "Banh Mi", "Vietnamese"},
            {"com_tam", "Com Tam", "Vietnamese"},
            {"bun_cha", "Bun Cha", "Vietnamese"}
        });
        put("japanese", new String[][]{
            {"sushi", "Sushi", "Japanese"},
            {"ramen", "Ramen", "Japanese"}
        });
        put("korean", new String[][]{
            {"kimbap", "Kimbap", "Korean"},
            {"kimchi", "Kimchi", "Korean"}
        });
        put("thai", new String[][]{
            {"pad_thai", "Pad Thai", "Thai"},
            {"tom_yum", "Tom Yum", "Thai"}
        });
        put("chinese", new String[][]{
            {"kung_pao", "Kung Pao Chicken", "Chinese"},
            {"fried_rice", "Fried Rice", "Chinese"}
        });
        put("indian", new String[][]{
            {"curry", "Curry", "Indian"},
            {"naan", "Naan Bread", "Indian"}
        });
        put("italian", new String[][]{
            {"pizza", "Pizza", "Italian"},
            {"pasta", "Pasta", "Italian"}
        });
        put("french", new String[][]{
            {"croissant", "Croissant", "French"},
            {"ratatouille", "Ratatouille", "French"}
        });
        put("mexican", new String[][]{
            {"tacos", "Tacos", "Mexican"},
            {"guacamole", "Guacamole", "Mexican"}
        });
        put("american", new String[][]{
            {"burger", "Burger", "American"},
            {"bbq_ribs", "BBQ Ribs", "American"}
        });
        put("mediterranean", new String[][]{
            {"hummus", "Hummus", "Mediterranean"},
            {"falafel", "Falafel", "Mediterranean"}
        });
        put("middle_eastern", new String[][]{
            {"shawarma", "Shawarma", "Middle Eastern"},
            {"kebab", "Kebab", "Middle Eastern"}
        });
    }};
    
    private RecyclerView recyclerView;
    private SelectableItemAdapter adapter;
    private TextView selectionCounter;
    private List<SelectableItem> dishItems;
    
    public static FavoriteDishesFragment newInstance(OnboardingData onboardingData) {
        FavoriteDishesFragment fragment = new FavoriteDishesFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public String getStepTitle() {
        return "Your Favorite Dishes";
    }
    
    @Override
    public String getStepDescription() {
        return "Select up to 5 dishes you love. We'll use this to recommend similar foods you might enjoy.";
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorite_dishes, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadPreviousSelections();
        
        return view;
    }
    
    private void initializeViews(View view) {
        TextView titleText = view.findViewById(R.id.step_title);
        TextView descriptionText = view.findViewById(R.id.step_description);
        recyclerView = view.findViewById(R.id.dishes_recycler_view);
        selectionCounter = view.findViewById(R.id.selection_counter);
        
        titleText.setText(getStepTitle());
        descriptionText.setText(getStepDescription());
        
        updateSelectionCounter(0);
    }
    
    private void setupRecyclerView() {
        // Create dish items based on selected cuisines
        dishItems = createDishItemsFromSelectedCuisines();
        
        // Setup adapter
        adapter = new SelectableItemAdapter(getContext(), dishItems, true, MAX_SELECTIONS);
        adapter.setOnItemClickListener((item, position) -> {
            updateSelectionCounter(adapter.getSelectedItems().size());
            updateOnboardingData();
            notifyDataChanged();
        });
        
        // Setup RecyclerView
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), getSpanCount());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }
    
    private List<SelectableItem> createDishItemsFromSelectedCuisines() {
        List<SelectableItem> items = new ArrayList<>();
        
        if (onboardingData != null && onboardingData.getFavoriteCuisines() != null && 
            !onboardingData.getFavoriteCuisines().isEmpty()) {
            // Show dishes from selected cuisines first
            List<String> selectedCuisines = onboardingData.getFavoriteCuisines();
            
            for (String cuisine : selectedCuisines) {
                String[][] dishes = CUISINE_DISHES.get(cuisine);
                if (dishes != null) {
                    for (String[] dish : dishes) {
                        items.add(new SelectableItem(dish[0], dish[1], dish[2]));
                    }
                }
            }
            
            // Add remaining popular dishes from other cuisines
            for (String[] dish : ALL_POPULAR_DISHES) {
                String dishId = dish[0];
                boolean alreadyAdded = false;
                
                for (SelectableItem existingItem : items) {
                    if (existingItem.getId().equals(dishId)) {
                        alreadyAdded = true;
                        break;
                    }
                }
                
                if (!alreadyAdded) {
                    items.add(new SelectableItem(dish[0], dish[1], dish[2]));
                }
            }
        } else {
            // If no cuisines selected, show all popular dishes
            for (String[] dish : ALL_POPULAR_DISHES) {
                items.add(new SelectableItem(dish[0], dish[1], dish[2]));
            }
        }
        
        return items;
    }
    
    private String getCuisineName(String cuisineId) {
        switch (cuisineId) {
            case "vietnamese": return "Vietnamese";
            case "chinese": return "Chinese";
            case "japanese": return "Japanese";
            case "korean": return "Korean";
            case "thai": return "Thai";
            case "indian": return "Indian";
            case "italian": return "Italian";
            case "french": return "French";
            case "mexican": return "Mexican";
            case "american": return "American";
            case "mediterranean": return "Mediterranean";
            case "middle_eastern": return "Middle Eastern";
            default: return "International";
        }
    }
    
    private int getSpanCount() {
        // 2 columns on all devices to show more dishes
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int dpWidth = (int) (screenWidth / getResources().getDisplayMetrics().density);
        return dpWidth > 600 ? 3 : 2; // 3 columns on tablet, 2 columns on mobile
    }
    
    private void loadPreviousSelections() {
        if (onboardingData != null && onboardingData.getFavoriteDishes() != null) {
            List<String> selectedDishes = onboardingData.getFavoriteDishes();
            
            for (SelectableItem item : dishItems) {
                if (selectedDishes.contains(item.getId())) {
                    item.setSelected(true);
                }
            }
            
            adapter.notifyDataSetChanged();
            updateSelectionCounter(selectedDishes.size());
        }
    }
    
    private void updateSelectionCounter(int count) {
        selectionCounter.setText(getString(R.string.selection_counter_dishes, count));
        
        // Change text color based on selection status
        if (count == 0) {
            selectionCounter.setTextColor(getResources().getColor(R.color.error_red));
        } else if (count == MAX_SELECTIONS) {
            selectionCounter.setTextColor(getResources().getColor(R.color.success_green));
        } else {
            selectionCounter.setTextColor(getResources().getColor(R.color.text_gray));
        }
    }
    
    private void updateOnboardingData() {
        if (onboardingData != null) {
            List<String> selectedDishIds = new ArrayList<>();
            for (SelectableItem item : adapter.getSelectedItems()) {
                selectedDishIds.add(item.getId());
            }
            onboardingData.setFavoriteDishes(selectedDishIds);
        }
    }
}
