package com.foodsuggestionai.app.onboarding;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.foodsuggestionai.app.model.OnboardingData;

public abstract class OnboardingStepFragment extends Fragment {
    
    protected OnStepCompleteListener listener;
    protected OnboardingData onboardingData;
    
    public interface OnStepCompleteListener {
        void onStepDataChanged();
        OnboardingData getOnboardingData();
    }
    
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnStepCompleteListener) {
            listener = (OnStepCompleteListener) context;
            onboardingData = listener.getOnboardingData();
        } else {
            throw new RuntimeException(context.toString() + " must implement OnStepCompleteListener");
        }
    }
    
    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }
    
    protected void notifyDataChanged() {
        if (listener != null) {
            listener.onStepDataChanged();
        }
    }
    
    // Abstract methods to be implemented by each step
    public abstract String getStepTitle();
    public abstract String getStepDescription();
}
