package com.foodsuggestionai.app.ui.home;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.foodsuggestionai.app.OnboardingActivity;
import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.databinding.FragmentHomeBinding;
import com.foodsuggestionai.app.utils.OnboardingHelper;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        HomeViewModel homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        showLoadingThenContent();

        setupUI();

        return root;
    }

    private void showLoadingThenContent() {
        binding.loadingView.setVisibility(View.VISIBLE);
        binding.homeContent.setVisibility(View.GONE);

        // Giả lập tải dữ liệu 2.5s
        new Handler().postDelayed(() -> {
            if (binding != null) {
                binding.loadingView.setVisibility(View.GONE);
                binding.homeContent.setVisibility(View.VISIBLE);
            }
        }, 0);
    }

    private void setupUI() {
        Button getStartedButton = binding.buttonGetStarted;
        getStartedButton.setOnClickListener(v -> {
            OnboardingHelper.resetOnboarding(getContext());
            startActivity(new android.content.Intent(getContext(), OnboardingActivity.class));
        });

        Button uploadPhotosButton = binding.buttonUploadPhotos;
        uploadPhotosButton.setOnClickListener(v -> {
            if (!OnboardingHelper.isOnboardingCompleted(getContext())) {
                Toast.makeText(getContext(), "Please complete onboarding first!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (getActivity() != null) {
                androidx.navigation.NavController navController =
                        androidx.navigation.Navigation.findNavController(getActivity(), R.id.nav_host_fragment_activity_main);
                navController.navigate(R.id.navigation_upload);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
