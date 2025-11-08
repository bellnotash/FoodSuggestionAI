package com.foodsuggestionai.app.model;

import java.util.ArrayList;
import java.util.List;

public class OnboardingData {
    private List<String> favoriteCuisines;
    private List<String> dietaryPreferences;
    private List<String> mealTypes;
    private int maxCookTime;  // thay cookingTimePreference
    private List<String> favoriteDishes;
    private String skillLevel; // thêm mới

    public OnboardingData() {
        this.favoriteCuisines = new ArrayList<>();
        this.dietaryPreferences = new ArrayList<>();
        this.mealTypes = new ArrayList<>();
        this.maxCookTime = 30;
        this.favoriteDishes = new ArrayList<>();
        this.skillLevel = "beginner";
    }

    // Getters and Setters
    public List<String> getFavoriteCuisines() {
        return favoriteCuisines;
    }

    public void setFavoriteCuisines(List<String> favoriteCuisines) {
        this.favoriteCuisines = favoriteCuisines;
    }

    public List<String> getDietaryPreferences() {
        return dietaryPreferences;
    }

    public void setDietaryPreferences(List<String> dietaryPreferences) {
        this.dietaryPreferences = dietaryPreferences;
    }

    public List<String> getMealTypes() {
        return mealTypes;
    }

    public void setMealTypes(List<String> mealTypes) {
        this.mealTypes = mealTypes;
    }

    public int getMaxCookTime() {
        return maxCookTime;
    }

    public void setMaxCookTime(int maxCookTime) {
        this.maxCookTime = maxCookTime;
    }

    public List<String> getFavoriteDishes() {
        return favoriteDishes;
    }

    public void setFavoriteDishes(List<String> favoriteDishes) {
        this.favoriteDishes = favoriteDishes;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }

    // Validation methods
    public boolean isStep1Valid() {
        return favoriteCuisines.size() >= 1 && favoriteCuisines.size() <= 5;
    }

    public boolean isStep2Valid() {
        return true; // Optional step
    }

    public boolean isStep3Valid() {
        return mealTypes.size() >= 1;
    }

    public boolean isStep4Valid() {
        return maxCookTime > 0;
    }

    public boolean isStep5Valid() {
        return favoriteDishes.size() >= 1 && favoriteDishes.size() <= 5;
    }
}
