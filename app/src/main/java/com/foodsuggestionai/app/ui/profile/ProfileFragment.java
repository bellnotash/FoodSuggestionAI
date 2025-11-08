package com.foodsuggestionai.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.foodsuggestionai.app.LoginActivity;
import com.foodsuggestionai.app.OnboardingActivity;
import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.utils.OnboardingHelper;

public class ProfileFragment extends Fragment {

    private LinearLayout layoutUserInfo, layoutEditFields, layoutSurvey;
    private TextView tvName, tvEmail, tvPhone;
    private EditText etLocale, etSkillLevel, etMaxCookTime, etDietaryPreferences;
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

        etLocale = root.findViewById(R.id.et_locale);
        etSkillLevel = root.findViewById(R.id.et_skill_level);
        etMaxCookTime = root.findViewById(R.id.et_max_cook_time);
        etDietaryPreferences = root.findViewById(R.id.et_dietary_preferences);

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
        // 🧠 Lấy dữ liệu từ SharedPreferences
        String name = OnboardingHelper.getUserPreference(requireContext(), "user_name");
        String email = OnboardingHelper.getUserPreference(requireContext(), "user_email");
        String phone = OnboardingHelper.getUserPreference(requireContext(), "user_phone");

        String locale = OnboardingHelper.getUserPreference(requireContext(), "locale");
        String skillLevel = OnboardingHelper.getUserPreference(requireContext(), "skill_level");
        String maxCookTime = OnboardingHelper.getUserPreference(requireContext(), "max_cook_time");
        String diet = OnboardingHelper.getUserPreference(requireContext(), "dietary_preferences");

        // 🔹 Locale mặc định Việt Nam
        if (locale == null || locale.isEmpty()) {
            locale = "vi-VN";
        }

        // 🧾 Hiển thị thông tin người dùng
        tvName.setText(name != null && !name.isEmpty() ? name : "N/A");
        tvEmail.setText(email != null && !email.isEmpty() ? email : "N/A");
        tvPhone.setText(phone != null && !phone.isEmpty() ? phone : "N/A");

        // 🧾 Hiển thị thông tin cấu hình
        etLocale.setText(locale);
        etSkillLevel.setText(skillLevel != null ? skillLevel : "N/A");
        etMaxCookTime.setText(maxCookTime != null ? maxCookTime : "N/A");
        etDietaryPreferences.setText(diet != null ? diet : "N/A");
    }
}
