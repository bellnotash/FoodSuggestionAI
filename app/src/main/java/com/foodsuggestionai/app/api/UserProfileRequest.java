package com.foodsuggestionai.app.api;

import java.util.List;

public class UserProfileRequest {
    private List<String> favoriteCuisines;
    private List<String> dietaryRestrictions;
    private List<String> mealTypes;
    private String cookingTimePreference;
    private List<String> favoriteDishes;
    
    public UserProfileRequest() {}
    
    public UserProfileRequest(List<String> favoriteCuisines, List<String> dietaryRestrictions, 
                            List<String> mealTypes, String cookingTimePreference, 
                            List<String> favoriteDishes) {
        this.favoriteCuisines = favoriteCuisines;
        this.dietaryRestrictions = dietaryRestrictions;
        this.mealTypes = mealTypes;
        this.cookingTimePreference = cookingTimePreference;
        this.favoriteDishes = favoriteDishes;
    }
    
    // Getters and Setters
    public List<String> getFavoriteCuisines() {
        return favoriteCuisines;
    }
    
    public void setFavoriteCuisines(List<String> favoriteCuisines) {
        this.favoriteCuisines = favoriteCuisines;
    }
    
    public List<String> getDietaryRestrictions() {
        return dietaryRestrictions;
    }
    
    public void setDietaryRestrictions(List<String> dietaryRestrictions) {
        this.dietaryRestrictions = dietaryRestrictions;
    }
    
    public List<String> getMealTypes() {
        return mealTypes;
    }
    
    public void setMealTypes(List<String> mealTypes) {
        this.mealTypes = mealTypes;
    }
    
    public String getCookingTimePreference() {
        return cookingTimePreference;
    }
    
    public void setCookingTimePreference(String cookingTimePreference) {
        this.cookingTimePreference = cookingTimePreference;
    }
    
    public List<String> getFavoriteDishes() {
        return favoriteDishes;
    }
    
    public void setFavoriteDishes(List<String> favoriteDishes) {
        this.favoriteDishes = favoriteDishes;
    }
}

class FavoriteCuisinesRequest {
    private List<String> cuisines;
    
    public FavoriteCuisinesRequest(List<String> cuisines) {
        this.cuisines = cuisines;
    }
    
    public List<String> getCuisines() {
        return cuisines;
    }
    
    public void setCuisines(List<String> cuisines) {
        this.cuisines = cuisines;
    }
}

class DietaryRestrictionsRequest {
    private List<String> restrictions;
    
    public DietaryRestrictionsRequest(List<String> restrictions) {
        this.restrictions = restrictions;
    }
    
    public List<String> getRestrictions() {
        return restrictions;
    }
    
    public void setRestrictions(List<String> restrictions) {
        this.restrictions = restrictions;
    }
}

class MealPreferencesRequest {
    private List<String> mealTypes;
    
    public MealPreferencesRequest(List<String> mealTypes) {
        this.mealTypes = mealTypes;
    }
    
    public List<String> getMealTypes() {
        return mealTypes;
    }
    
    public void setMealTypes(List<String> mealTypes) {
        this.mealTypes = mealTypes;
    }
}

class CookingPreferencesRequest {
    private String cookingTime;
    
    public CookingPreferencesRequest(String cookingTime) {
        this.cookingTime = cookingTime;
    }
    
    public String getCookingTime() {
        return cookingTime;
    }
    
    public void setCookingTime(String cookingTime) {
        this.cookingTime = cookingTime;
    }
}

class FavoriteDishesRequest {
    private List<String> dishes;
    
    public FavoriteDishesRequest(List<String> dishes) {
        this.dishes = dishes;
    }
    
    public List<String> getDishes() {
        return dishes;
    }
    
    public void setDishes(List<String> dishes) {
        this.dishes = dishes;
    }
}
