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
import java.util.Arrays;
import java.util.List;

public class CuisinesFragment extends OnboardingStepFragment {
    
    private static final int MAX_SELECTIONS = 5;
    private static final String[] CUISINES = {
        "Vietnamese", "Chinese", "Japanese", "Korean", 
        "Thai", "Indian", "Italian", "French", 
        "Mexican", "American", "Mediterranean", "Middle Eastern"
    };
    
    private RecyclerView recyclerView;
    private SelectableItemAdapter adapter;
    private TextView selectionCounter;
    private List<SelectableItem> cuisineItems;
    
    public static CuisinesFragment newInstance(OnboardingData onboardingData) {
        CuisinesFragment fragment = new CuisinesFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public String getStepTitle() {
        return "Favorite Cuisines";
    }
    
    @Override
    public String getStepDescription() {
        return "Which country's cuisine do you prefer?";
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cuisines, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadPreviousSelections();
        
        return view;
    }
    
    private void initializeViews(View view) {
        TextView titleText = view.findViewById(R.id.step_title);
        TextView descriptionText = view.findViewById(R.id.step_description);
        TextView subtitleText = view.findViewById(R.id.step_subtitle);
        recyclerView = view.findViewById(R.id.cuisines_recycler_view);
        selectionCounter = view.findViewById(R.id.selection_counter);
        
        titleText.setText(getString(R.string.step1_title));
        descriptionText.setText(getString(R.string.step1_description));
        subtitleText.setText(getString(R.string.step1_subtitle));
        
        updateSelectionCounter(0);
    }
    
    private void setupRecyclerView() {
        // Create cuisine items
        cuisineItems = new ArrayList<>();
        for (String cuisine : CUISINES) {
            cuisineItems.add(new SelectableItem(cuisine.toLowerCase().replace(" ", "_"), cuisine));
        }
        
        // Setup adapter
        adapter = new SelectableItemAdapter(getContext(), cuisineItems, true, MAX_SELECTIONS);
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
    
    private int getSpanCount() {
        // 4 columns on tablet/desktop, 2 columns on mobile
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int dpWidth = (int) (screenWidth / getResources().getDisplayMetrics().density);
        return dpWidth > 600 ? 4 : 2;
    }
    
    private void loadPreviousSelections() {
        if (onboardingData != null && onboardingData.getFavoriteCuisines() != null) {
            List<String> selectedCuisines = onboardingData.getFavoriteCuisines();
            
            for (SelectableItem item : cuisineItems) {
                if (selectedCuisines.contains(item.getId())) {
                    item.setSelected(true);
                }
            }
            
            adapter.notifyDataSetChanged();
            updateSelectionCounter(selectedCuisines.size());
        }
    }
    
    private void updateSelectionCounter(int count) {
        selectionCounter.setText(getString(R.string.selection_counter_cuisines, count));
        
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
            List<String> selectedCuisineIds = new ArrayList<>();
            for (SelectableItem item : adapter.getSelectedItems()) {
                selectedCuisineIds.add(item.getId());
            }
            onboardingData.setFavoriteCuisines(selectedCuisineIds);
        }
    }
}
