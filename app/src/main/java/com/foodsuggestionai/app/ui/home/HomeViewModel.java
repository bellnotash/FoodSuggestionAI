package com.foodsuggestionai.app.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public HomeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Welcome to Food Suggestion AI! \n\nDiscover personalized food recommendations powered by artificial intelligence.");
    }

    public LiveData<String> getText() {
        return mText;
    }
}
