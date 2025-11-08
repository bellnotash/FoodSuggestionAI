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

public class DietaryRestrictionsFragment extends OnboardingStepFragment {

    private static final String[][] DIETARY_PREFERENCES = {
            {"vegetarian", "Vegetarian", "No meat products"},
            {"vegan", "Vegan", "No animal products"},
            {"gluten_free", "Gluten Free", "Avoid wheat, barley"},
            {"lactose_free", "Lactose Free", "Avoid dairy products"},
            {"halal", "Halal", "Islamic dietary standards"},
            {"kosher", "Kosher", "Jewish dietary standards"},
            {"keto", "Keto", "Low carb diet"},
            {"paleo", "Paleo", "Ancient diet"},
            {"low_sodium", "Low Sodium", "Limit sodium intake"},
            {"diabetic_friendly", "Diabetic Friendly", "Low sugar and carbs"}
    };

    private RecyclerView recyclerView;
    private SelectableItemAdapter adapter;
    private TextView optionalIndicator;
    private List<SelectableItem> preferenceItems;

    public static DietaryRestrictionsFragment newInstance(OnboardingData onboardingData) {
        DietaryRestrictionsFragment fragment = new DietaryRestrictionsFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
//        fragment.setOnboardingData(onboardingData); // ✅ đảm bảo dữ liệu được gán
        return fragment;
    }

    @Override
    public String getStepTitle() {
        return getString(R.string.step2_title);
    }

    @Override
    public String getStepDescription() {
        return getString(R.string.step2_description);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dietary_restrictions, container, false);

        initializeViews(view);
        setupRecyclerView();
        loadPreviousSelections();

        return view;
    }

    private void initializeViews(View view) {
        TextView titleText = view.findViewById(R.id.step_title);
        TextView descriptionText = view.findViewById(R.id.step_description);
        recyclerView = view.findViewById(R.id.restrictions_recycler_view);
        optionalIndicator = view.findViewById(R.id.optional_indicator);

        titleText.setText(getStepTitle());
        descriptionText.setText(getStepDescription());
        optionalIndicator.setText(R.string.optional_step_indicator);
    }

    private void setupRecyclerView() {
        // Create preference items
        preferenceItems = new ArrayList<>();
        for (String[] pref : DIETARY_PREFERENCES) {
            preferenceItems.add(new SelectableItem(pref[0], pref[1], pref[2]));
        }

        adapter = new SelectableItemAdapter(getContext(), preferenceItems, true);
        adapter.setOnItemClickListener((item, position) -> {
            updateOnboardingData();
            notifyDataChanged();
        });

        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), getSpanCount());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    private int getSpanCount() {
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int dpWidth = (int) (screenWidth / getResources().getDisplayMetrics().density);
        return dpWidth > 600 ? 3 : 1;
    }

    private void loadPreviousSelections() {
        if (onboardingData != null && onboardingData.getDietaryPreferences() != null) {
            List<String> selectedPreferences = onboardingData.getDietaryPreferences();

            for (SelectableItem item : preferenceItems) {
                if (selectedPreferences.contains(item.getId())) {
                    item.setSelected(true);
                }
            }

            adapter.notifyDataSetChanged();
        }
    }

    private void updateOnboardingData() {
        if (onboardingData != null) {
            List<String> selectedPreferenceIds = new ArrayList<>();
            for (SelectableItem item : adapter.getSelectedItems()) {
                selectedPreferenceIds.add(item.getId());
            }
            onboardingData.setDietaryPreferences(selectedPreferenceIds);
        }
    }
}
