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
import java.util.List;

public class MealTypesFragment extends OnboardingStepFragment {
    
    private static final String[][] MEAL_TYPES = {
        {"breakfast", "Breakfast", "Morning meals"},
        {"lunch", "Lunch", "Midday meals"},
        {"dinner", "Dinner", "Evening meals"},
        {"appetizer", "Appetizer", "Small starter dishes"},
        {"dessert", "Dessert", "Sweet treats"},
        {"snack", "Snack", "Light bites"},
        {"brunch", "Brunch", "Late morning meals"},
        {"tea_time", "Tea Time", "Afternoon refreshments"}
    };
    
    private RecyclerView recyclerView;
    private SelectableItemAdapter adapter;
    private TextView validationMessage;
    private List<SelectableItem> mealTypeItems;
    
    public static MealTypesFragment newInstance(OnboardingData onboardingData) {
        MealTypesFragment fragment = new MealTypesFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public String getStepTitle() {
        return "Meal Types You Enjoy";
    }
    
    @Override
    public String getStepDescription() {
        return "Select the types of meals you're interested in. Choose at least one to continue.";
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meal_types, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadPreviousSelections();
        updateValidationMessage();
        
        return view;
    }
    
    private void initializeViews(View view) {
        TextView titleText = view.findViewById(R.id.step_title);
        TextView descriptionText = view.findViewById(R.id.step_description);
        recyclerView = view.findViewById(R.id.meal_types_recycler_view);
        validationMessage = view.findViewById(R.id.validation_message);
        
        titleText.setText(getStepTitle());
        descriptionText.setText(getStepDescription());
    }
    
    private void setupRecyclerView() {
        // Create meal type items
        mealTypeItems = new ArrayList<>();
        for (String[] mealType : MEAL_TYPES) {
            mealTypeItems.add(new SelectableItem(mealType[0], mealType[1], mealType[2]));
        }
        
        // Setup adapter
        adapter = new SelectableItemAdapter(getContext(), mealTypeItems, true);
        adapter.setOnItemClickListener((item, position) -> {
            updateOnboardingData();
            updateValidationMessage();
            notifyDataChanged();
        });
        
        // Setup RecyclerView
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), getSpanCount());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }
    
    private int getSpanCount() {
        // 4 columns on tablet/desktop, 2 columns on mobile
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int dpWidth = (int) (screenWidth / getResources().getDisplayMetrics().density);
        return dpWidth > 600 ? 4 : 2;
    }
    
    private void loadPreviousSelections() {
        if (onboardingData != null && onboardingData.getMealTypes() != null) {
            List<String> selectedMealTypes = onboardingData.getMealTypes();
            
            for (SelectableItem item : mealTypeItems) {
                if (selectedMealTypes.contains(item.getId())) {
                    item.setSelected(true);
                }
            }
            
            adapter.notifyDataSetChanged();
        }
    }
    
    private void updateValidationMessage() {
        int selectedCount = adapter.getSelectedItems().size();
        
        if (selectedCount == 0) {
            validationMessage.setVisibility(View.VISIBLE);
            validationMessage.setText(R.string.meal_types_validation_error);
            validationMessage.setTextColor(getResources().getColor(R.color.error_red));
        } else {
            validationMessage.setVisibility(View.GONE);
        }
    }
    
    private void updateOnboardingData() {
        if (onboardingData != null) {
            List<String> selectedMealTypeIds = new ArrayList<>();
            for (SelectableItem item : adapter.getSelectedItems()) {
                selectedMealTypeIds.add(item.getId());
            }
            onboardingData.setMealTypes(selectedMealTypeIds);
        }
    }
}
