package com.foodsuggestionai.app.ui.favorites;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class FavoritesViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public FavoritesViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Your favorite foods will appear here! \n\nStart exploring and save your favorite AI-suggested recipes and dishes.");
    }

    public LiveData<String> getText() {
        return mText;
    }
}
