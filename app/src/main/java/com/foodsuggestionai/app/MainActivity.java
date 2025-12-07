package com.foodsuggestionai.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.foodsuggestionai.app.UploadPhotosActivity;
import com.foodsuggestionai.app.databinding.ActivityMainBinding;
import com.foodsuggestionai.app.utils.OnboardingHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        BottomNavigationView navView = findViewById(R.id.nav_view);
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(
                R.id.navigation_home, R.id.navigation_upload, R.id.navigation_favorites, R.id.navigation_profile,
                R.id.navigation_suggestion)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);
        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.navView, navController);

        // Check if we should navigate to upload tab after onboarding
        if (getIntent().getBooleanExtra("navigate_to_upload_tab", false)) {
            // Navigate to upload tab after a short delay
            new android.os.Handler().postDelayed(() -> {
                navController.navigate(R.id.navigation_upload);
            }, 500);
        }
        // Check if we should navigate to profile tab after retaking survey
        else if (getIntent().getBooleanExtra("navigate_to_profile_tab", false)) {
            // Navigate to profile tab after a short delay
            new android.os.Handler().postDelayed(() -> {
                navController.navigate(R.id.navigation_profile);
            }, 500);
        }
        OnboardingHelper.logAllData(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_reset_onboarding) {
            resetOnboarding();
            return true;
        } else if (id == R.id.action_clear_all_data) {
            clearAllData();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void resetOnboarding() {
        OnboardingHelper.resetOnboarding(this);
        Toast.makeText(this, "Onboarding reset! Restart the app to see onboarding again.", Toast.LENGTH_LONG).show();
    }

    private void clearAllData() {
        OnboardingHelper.clearAllData(this);
        Toast.makeText(this, "All data cleared! Restart the app to see onboarding again.", Toast.LENGTH_LONG).show();
    }

}
