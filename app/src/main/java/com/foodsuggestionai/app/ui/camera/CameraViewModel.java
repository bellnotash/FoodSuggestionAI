package com.foodsuggestionai.app.ui.camera;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class CameraViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public CameraViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Scan your food with AI-powered recognition! \n\nTake a photo to get instant food suggestions and nutritional information.");
    }

    public LiveData<String> getText() {
        return mText;
    }
}
