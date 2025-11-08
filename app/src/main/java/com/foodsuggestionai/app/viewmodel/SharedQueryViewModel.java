package com.foodsuggestionai.app.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SharedQueryViewModel extends ViewModel {

    private final MutableLiveData<String> queryLiveData = new MutableLiveData<>();

    public void setQuery(String query) {
        queryLiveData.setValue(query);
    }

    public LiveData<String> getQuery() {
        return queryLiveData;
    }
}
