package com.foodsuggestionai.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.foodsuggestionai.app.LoginActivity;
import com.foodsuggestionai.app.OnboardingActivity;
import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.utils.OnboardingHelper;

public class ProfileFragment extends Fragment {

    private CardView layoutUserInfo, layoutEditFields, layoutSurvey;
    private TextView tvName, tvEmail, tvPhone;
    private EditText etFavoriteCuisines, etDietaryPreferences, etMealTypes,
            etSkillLevel, etMaxCookTime, etFavoriteDishes, etLocale;
    private Button btnStartSurvey, btnRetakeSurvey, btnLogout;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        layoutUserInfo = root.findViewById(R.id.layout_user_info);
        layoutEditFields = root.findViewById(R.id.layout_edit_fields);
        layoutSurvey = root.findViewById(R.id.layout_survey);

        tvName = root.findViewById(R.id.tv_user_name);
        tvEmail = root.findViewById(R.id.tv_user_email);
        tvPhone = root.findViewById(R.id.tv_user_phone);

        etFavoriteCuisines = root.findViewById(R.id.et_favorite_cuisines);
        etDietaryPreferences = root.findViewById(R.id.et_dietary_preferences);
        etMealTypes = root.findViewById(R.id.et_meal_types);
        etSkillLevel = root.findViewById(R.id.et_skill_level);
        etMaxCookTime = root.findViewById(R.id.et_max_cook_time);
        etFavoriteDishes = root.findViewById(R.id.et_favorite_dishes);
        etLocale = root.findViewById(R.id.et_locale);

        btnLogout = root.findViewById(R.id.btn_logout);
        btnStartSurvey = root.findViewById(R.id.btn_start_survey);
        btnRetakeSurvey = root.findViewById(R.id.btn_retake_survey);

        setupUI();

        return root;
    }

    private void setupUI() {
        boolean isCompleted = OnboardingHelper.isOnboardingCompleted(requireContext());

        if (!isCompleted) {
            layoutUserInfo.setVisibility(View.GONE);
            layoutEditFields.setVisibility(View.GONE);
            layoutSurvey.setVisibility(View.VISIBLE);
            btnRetakeSurvey.setVisibility(View.GONE);
        } else {
            layoutUserInfo.setVisibility(View.VISIBLE);
            layoutEditFields.setVisibility(View.VISIBLE);
            layoutSurvey.setVisibility(View.GONE);
            btnRetakeSurvey.setVisibility(View.VISIBLE);

            loadProfileData();
        }

        // Survey restart
        View.OnClickListener restartSurveyListener = v -> {
            Intent intent = new Intent(requireContext(), OnboardingActivity.class);
            intent.putExtra("force_restart", true);
            intent.putExtra("from_profile", true); // Flag to return to Profile after survey
            startActivity(intent);
        };

        btnStartSurvey.setOnClickListener(restartSurveyListener);
        btnRetakeSurvey.setOnClickListener(restartSurveyListener);

        btnLogout.setOnClickListener(v -> {
            ApiClient.getInstance(requireContext()).clearUserData();
            OnboardingHelper.resetOnboarding(requireContext());
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void loadProfileData() {
        // 🧠 Lấy dữ liệu người dùng từ SharedPreferences
        String name = OnboardingHelper.getUserPreference(requireContext(), "user_name");
        String email = OnboardingHelper.getUserPreference(requireContext(), "user_email");
        String phone = OnboardingHelper.getUserPreference(requireContext(), "user_phone");

        // 🧠 Lấy dữ liệu khảo sát từ SharedPreferences
        String favoriteCuisines = OnboardingHelper.getUserPreference(requireContext(), "favorite_cuisines");
        String dietaryPreferences = OnboardingHelper.getUserPreference(requireContext(), "dietary_preferences");
        String mealTypes = OnboardingHelper.getUserPreference(requireContext(), "meal_types");
        String skillLevel = OnboardingHelper.getUserPreference(requireContext(), "skill_level");
        String maxCookTime = OnboardingHelper.getUserPreference(requireContext(), "max_cook_time");
        String favoriteDishes = OnboardingHelper.getUserPreference(requireContext(), "favorite_dishes");
        String locale = OnboardingHelper.getUserPreference(requireContext(), "locale");

        // 🔹 Locale mặc định Việt Nam
        if (locale == null || locale.isEmpty()) {
            locale = "vi-VN";
        }

        // 🧾 Hiển thị thông tin người dùng
        tvName.setText(name != null && !name.isEmpty() ? name : "N/A");
        tvEmail.setText(email != null && !email.isEmpty() ? email : "N/A");
        tvPhone.setText(phone != null && !phone.isEmpty() ? phone : "N/A");

        // 🧾 Hiển thị thông tin khảo sát
        etFavoriteCuisines.setText(favoriteCuisines != null && !favoriteCuisines.isEmpty() ? favoriteCuisines : "N/A");
        etDietaryPreferences
                .setText(dietaryPreferences != null && !dietaryPreferences.isEmpty() ? dietaryPreferences : "N/A");
        etMealTypes.setText(mealTypes != null && !mealTypes.isEmpty() ? mealTypes : "N/A");
        etSkillLevel.setText(skillLevel != null && !skillLevel.isEmpty() ? skillLevel : "N/A");
        etMaxCookTime.setText(maxCookTime != null && !maxCookTime.isEmpty() ? maxCookTime : "N/A");
        etFavoriteDishes.setText(favoriteDishes != null && !favoriteDishes.isEmpty() ? favoriteDishes : "N/A");
        etLocale.setText(locale);
    }
}
