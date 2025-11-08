package com.foodsuggestionai.app.model;

public class FavoriteRequest {
    private String userId;

    public FavoriteRequest(String userId) {
        this.userId = userId;
    }

    public String getUserId() {
        return userId;
    }
}
