package com.foodsuggestionai.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class DishDetailResponse {
    private String _id;
    private int id;
    private String title;
    private String description;
    private List<String> ingredients;
    private String directions;
    private String cuisine;
    private String category;
    private String difficulty;
    private String serves;
    private String readyIn;
    @SerializedName("image_url")
    private String imageUrl; // <-- CHUẨN MAP field backend

    @SerializedName("url")
    private String sourceUrl;

    public String getId() { return _id; }
    public int getDishId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public List<String> getIngredients() { return ingredients; }
    public String getDirections() { return directions; }
    public String getCuisine() { return cuisine; }
    public String getCategory() { return category; }
    public String getDifficulty() { return difficulty; }
    public String getServes() { return serves; }
    public String getReadyIn() { return readyIn; }
    public String getImageUrl() { return imageUrl; }
}
