package com.foodsuggestionai.app.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.adapter.SelectableItemAdapter;
import com.foodsuggestionai.app.model.OnboardingData;
import com.foodsuggestionai.app.model.SelectableItem;

import java.util.ArrayList;
import java.util.List;

public class CookingTimeFragment extends OnboardingStepFragment {

    private static final Object[][] COOKING_TIMES = {
            {"quick", "Very Fast", "Under 15 minutes", 15},
            {"fast", "Fast", "15-30 minutes", 30},
            {"medium", "Medium", "30-60 minutes", 60},
            {"slow", "Slow", "1-2 hours", 120},
            {"very_slow", "Very Slow", "Over 2 hours", 180}
    };

    private RecyclerView recyclerView;
    private SelectableItemAdapter adapter;
    private TextView validationMessage;
    private List<SelectableItem> cookingTimeItems;

    public static CookingTimeFragment newInstance(OnboardingData onboardingData) {
        CookingTimeFragment fragment = new CookingTimeFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
//        fragment.setOnboardingData(onboardingData); // ✅ Truyền dữ liệu OnboardingData
        return fragment;
    }

    @Override
    public String getStepTitle() {
        return "Cooking Time Preference";
    }

    @Override
    public String getStepDescription() {
        return "How much time do you typically prefer to spend cooking? Select one option.";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cooking_time, container, false);

        initializeViews(view);
        setupRecyclerView();
        loadPreviousSelection();
        updateValidationMessage();

        return view;
    }

    private void initializeViews(View view) {
        TextView titleText = view.findViewById(R.id.step_title);
        TextView descriptionText = view.findViewById(R.id.step_description);
        recyclerView = view.findViewById(R.id.cooking_time_recycler_view);
        validationMessage = view.findViewById(R.id.validation_message);

        titleText.setText(getStepTitle());
        descriptionText.setText(getStepDescription());
    }

    private void setupRecyclerView() {
        // Create cooking time items
        cookingTimeItems = new ArrayList<>();
        for (Object[] cookingTime : COOKING_TIMES) {
            cookingTimeItems.add(new SelectableItem(
                    cookingTime[0].toString(),
                    cookingTime[1].toString(),
                    cookingTime[2].toString()
            ));
        }

        // Setup adapter for single selection
        adapter = new SelectableItemAdapter(getContext(), cookingTimeItems, false);
        adapter.setOnItemClickListener((item, position) -> {
            updateOnboardingData();
            updateValidationMessage();
            notifyDataChanged();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void loadPreviousSelection() {
        if (onboardingData != null && onboardingData.getMaxCookTime() > 0) {
            int savedTime = onboardingData.getMaxCookTime();

            for (Object[] cookingTime : COOKING_TIMES) {
                int timeValue = (int) cookingTime[3];
                if (timeValue == savedTime) {
                    for (SelectableItem item : cookingTimeItems) {
                        if (item.getId().equals(cookingTime[0])) {
                            item.setSelected(true);
                            break;
                        }
                    }
                    break;
                }
            }

            adapter.notifyDataSetChanged();
        }
    }

    private void updateValidationMessage() {
        List<SelectableItem> selectedItems = adapter.getSelectedItems();

        if (selectedItems.isEmpty()) {
            validationMessage.setVisibility(View.VISIBLE);
            validationMessage.setText(R.string.cooking_time_validation_error);
            validationMessage.setTextColor(getResources().getColor(R.color.error_red));
        } else {
            validationMessage.setVisibility(View.GONE);
        }
    }

    private void updateOnboardingData() {
        if (onboardingData != null) {
            List<SelectableItem> selectedItems = adapter.getSelectedItems();
            if (!selectedItems.isEmpty()) {
                String selectedId = selectedItems.get(0).getId();

                for (Object[] cookingTime : COOKING_TIMES) {
                    if (cookingTime[0].equals(selectedId)) {
                        onboardingData.setMaxCookTime((int) cookingTime[3]);
                        break;
                    }
                }
            } else {
                onboardingData.setMaxCookTime(0);
            }
        }
    }
}
