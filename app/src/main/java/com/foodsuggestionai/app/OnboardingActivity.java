package com.foodsuggestionai.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.foodsuggestionai.app.model.OnboardingData;
import com.foodsuggestionai.app.onboarding.CookingTimeFragment;
import com.foodsuggestionai.app.onboarding.CuisinesFragment;
import com.foodsuggestionai.app.onboarding.DietaryRestrictionsFragment;
import com.foodsuggestionai.app.onboarding.FavoriteDishesFragment;
import com.foodsuggestionai.app.onboarding.MealTypesFragment;
import com.foodsuggestionai.app.onboarding.OnboardingStepFragment;
import com.foodsuggestionai.app.api.ApiClient;

public class OnboardingActivity extends AppCompatActivity implements OnboardingStepFragment.OnStepCompleteListener {

    private static final int TOTAL_STEPS = 5;
    private int currentStep = 1;

    private OnboardingData onboardingData;
    private ProgressBar progressBar;
    private TextView stepIndicator;
    private ImageButton exitButton;
    private Button backButton;
    private Button editButton;
    private Button continueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        // ✅ Check if onboarding is already completed
        SharedPreferences prefs = getSharedPreferences("onboarding", MODE_PRIVATE);
        boolean forceRestart = getIntent().getBooleanExtra("force_restart", false);
        boolean fromProfile = getIntent().getBooleanExtra("from_profile", false);

        if (!forceRestart && prefs.getBoolean("completed", false)) {
            navigateToMainActivity();
            return;
        } else if (forceRestart) {
            prefs.edit().putBoolean("completed", false).apply();
            // Save flag to know we came from Profile
            if (fromProfile) {
                prefs.edit().putBoolean("return_to_profile", true).apply();
            }
        }

        initializeViews();
        initializeData();
        setupClickListeners();
        showCurrentStep();
    }

    private void initializeViews() {
        progressBar = findViewById(R.id.progress_bar);
        stepIndicator = findViewById(R.id.step_indicator);
        exitButton = findViewById(R.id.exit_button);
        backButton = findViewById(R.id.back_button);
        editButton = findViewById(R.id.edit_button);
        continueButton = findViewById(R.id.continue_button);

        progressBar.setMax(TOTAL_STEPS);
        updateProgressBar();
    }

    private void initializeData() {
        onboardingData = new OnboardingData();
    }

    private void setupClickListeners() {
        exitButton.setOnClickListener(v -> showExitConfirmationDialog());

        backButton.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                showCurrentStep();
            }
        });

        continueButton.setOnClickListener(v -> {
            if (validateCurrentStep()) {
                if (currentStep < TOTAL_STEPS) {
                    currentStep++;
                    showCurrentStep();
                } else {
                    completeOnboarding();
                }
            }
        });

        editButton.setOnClickListener(v -> {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof OnboardingStepFragment) {
                resetCurrentStepData();
                showCurrentStep();
            }
        });
    }

    private void showCurrentStep() {
        updateProgressBar();
        updateStepIndicator();
        updateNavigationButtons();

        Fragment fragment = createFragmentForStep(currentStep);
        if (fragment != null) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.setCustomAnimations(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                    R.anim.slide_in_left,
                    R.anim.slide_out_right);
            transaction.replace(R.id.fragment_container, fragment);
            transaction.commit();
        }
    }

    private Fragment createFragmentForStep(int step) {
        switch (step) {
            case 1:
                return CuisinesFragment.newInstance(onboardingData);
            case 2:
                return DietaryRestrictionsFragment.newInstance(onboardingData);
            case 3:
                return MealTypesFragment.newInstance(onboardingData);
            case 4:
                return CookingTimeFragment.newInstance(onboardingData);
            case 5:
                return FavoriteDishesFragment.newInstance(onboardingData);
            default:
                return null;
        }
    }

    private void updateProgressBar() {
        progressBar.setProgress(currentStep);
    }

    private void updateStepIndicator() {
        stepIndicator.setText(getString(R.string.step_indicator, currentStep, TOTAL_STEPS));
    }

    private void updateNavigationButtons() {
        backButton.setVisibility(currentStep > 1 ? View.VISIBLE : View.INVISIBLE);
        editButton.setVisibility(hasCurrentStepSelections() ? View.VISIBLE : View.GONE);

        continueButton.setText(currentStep == TOTAL_STEPS ? R.string.finish : R.string.continue_button);
        continueButton.setEnabled(validateCurrentStep());
    }

    private boolean hasCurrentStepSelections() {
        switch (currentStep) {
            case 1:
                return onboardingData.getFavoriteCuisines().size() > 0;
            case 2:
                return onboardingData.getDietaryPreferences().size() > 0;
            case 3:
                return onboardingData.getMealTypes().size() > 0;
            case 4:
                return onboardingData.getMaxCookTime() > 0;
            case 5:
                return onboardingData.getFavoriteDishes().size() > 0;
            default:
                return false;
        }
    }

    private void resetCurrentStepData() {
        switch (currentStep) {
            case 1:
                onboardingData.getFavoriteCuisines().clear();
                break;
            case 2:
                onboardingData.getDietaryPreferences().clear();
                break;
            case 3:
                onboardingData.getMealTypes().clear();
                break;
            case 4:
                onboardingData.setMaxCookTime(0);
                break;
            case 5:
                onboardingData.getFavoriteDishes().clear();
                break;
        }
    }

    private boolean validateCurrentStep() {
        switch (currentStep) {
            case 1:
                return onboardingData.isStep1Valid();
            case 2:
                return onboardingData.isStep2Valid();
            case 3:
                return onboardingData.isStep3Valid();
            case 4:
                return onboardingData.isStep4Valid();
            case 5:
                return onboardingData.isStep5Valid();
            default:
                return false;
        }
    }

    private void completeOnboarding() {
        continueButton.setEnabled(false);
        continueButton.setText("Saving...");

        saveOnboardingData();

        ApiClient.getInstance(this).saveOnboardingData(onboardingData, new ApiClient.ApiCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    SharedPreferences prefs = getSharedPreferences("onboarding", MODE_PRIVATE);
                    prefs.edit().putBoolean("completed", true).apply();

                    // Check if we should return to Profile
                    boolean returnToProfile = prefs.getBoolean("return_to_profile", false);
                    if (returnToProfile) {
                        prefs.edit().putBoolean("return_to_profile", false).apply();
                        Toast.makeText(OnboardingActivity.this, "Survey completed!", Toast.LENGTH_SHORT).show();
                        navigateToMainActivityWithProfile();
                    } else {
                        Toast.makeText(OnboardingActivity.this, R.string.onboarding_complete, Toast.LENGTH_SHORT)
                                .show();
                        navigateToMainActivityWithUpload();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    continueButton.setEnabled(true);
                    continueButton.setText(R.string.finish);
                    Toast.makeText(OnboardingActivity.this, "Failed to save preferences: " + error, Toast.LENGTH_LONG)
                            .show();

                    SharedPreferences prefs = getSharedPreferences("onboarding", MODE_PRIVATE);
                    prefs.edit().putBoolean("completed", true).apply();

                    // Check if we should return to Profile
                    boolean returnToProfile = prefs.getBoolean("return_to_profile", false);
                    if (returnToProfile) {
                        prefs.edit().putBoolean("return_to_profile", false).apply();
                        new android.os.Handler().postDelayed(OnboardingActivity.this::navigateToMainActivityWithProfile,
                                2000);
                    } else {
                        new android.os.Handler().postDelayed(OnboardingActivity.this::navigateToMainActivityWithUpload,
                                2000);
                    }
                });
            }
        });
    }

    private void saveOnboardingData() {
        SharedPreferences prefs = getSharedPreferences("user_preferences", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putStringSet("favorite_cuisines",
                new java.util.HashSet<>(onboardingData.getFavoriteCuisines()));
        editor.putStringSet("dietary_preferences",
                new java.util.HashSet<>(onboardingData.getDietaryPreferences()));
        editor.putStringSet("meal_types",
                new java.util.HashSet<>(onboardingData.getMealTypes()));
        editor.putInt("max_cook_time", onboardingData.getMaxCookTime());
        editor.putStringSet("favorite_dishes",
                new java.util.HashSet<>(onboardingData.getFavoriteDishes()));
        editor.putString("skill_level", onboardingData.getSkillLevel());

        editor.apply();
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToMainActivityWithUpload() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("navigate_to_upload_tab", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void navigateToMainActivityWithProfile() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("navigate_to_profile_tab", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showExitConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Onboarding")
                .setMessage("Are you sure you want to exit? Your progress will be lost.")
                .setPositiveButton("Exit", (dialog, which) -> navigateToMainActivity())
                .setNegativeButton("Stay", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onStepDataChanged() {
        continueButton.setEnabled(validateCurrentStep());
    }

    @Override
    public OnboardingData getOnboardingData() {
        return onboardingData;
    }

    @Override
    public void onBackPressed() {
        if (currentStep > 1) {
            currentStep--;
            showCurrentStep();
        } else {
            super.onBackPressed();
        }
    }
}
