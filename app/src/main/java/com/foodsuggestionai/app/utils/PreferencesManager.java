package com.foodsuggestionai.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PreferencesManager {
    private static final String PREF_NAME = "user_preferences";
    private static final String ONBOARDING_PREF = "onboarding";
    
    // Keys
    private static final String KEY_FAVORITE_CUISINES = "favorite_cuisines";
    private static final String KEY_DIETARY_RESTRICTIONS = "dietary_restrictions";
    private static final String KEY_MEAL_TYPES = "meal_types";
    private static final String KEY_COOKING_TIME = "cooking_time_preference";
    private static final String KEY_FAVORITE_DISHES = "favorite_dishes";
    private static final String KEY_ONBOARDING_COMPLETED = "completed";
    
    private SharedPreferences preferences;
    private SharedPreferences onboardingPrefs;
    private Context context;
    
    public PreferencesManager(Context context) {
        this.context = context.getApplicationContext();
        this.preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.onboardingPrefs = context.getSharedPreferences(ONBOARDING_PREF, Context.MODE_PRIVATE);
    }
    
    // Onboarding status
    public boolean isOnboardingCompleted() {
        return onboardingPrefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }
    
    public void setOnboardingCompleted(boolean completed) {
        onboardingPrefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
    }
    
    // Favorite Cuisines
    public List<String> getFavoriteCuisines() {
        Set<String> cuisineSet = preferences.getStringSet(KEY_FAVORITE_CUISINES, new HashSet<>());
        return new ArrayList<>(cuisineSet);
    }
    
    public void setFavoriteCuisines(List<String> cuisines) {
        preferences.edit().putStringSet(KEY_FAVORITE_CUISINES, new HashSet<>(cuisines)).apply();
    }
    
    // Dietary Restrictions
    public List<String> getDietaryRestrictions() {
        Set<String> restrictionSet = preferences.getStringSet(KEY_DIETARY_RESTRICTIONS, new HashSet<>());
        return new ArrayList<>(restrictionSet);
    }
    
    public void setDietaryRestrictions(List<String> restrictions) {
        preferences.edit().putStringSet(KEY_DIETARY_RESTRICTIONS, new HashSet<>(restrictions)).apply();
    }
    
    // Meal Types
    public List<String> getMealTypes() {
        Set<String> mealTypeSet = preferences.getStringSet(KEY_MEAL_TYPES, new HashSet<>());
        return new ArrayList<>(mealTypeSet);
    }
    
    public void setMealTypes(List<String> mealTypes) {
        preferences.edit().putStringSet(KEY_MEAL_TYPES, new HashSet<>(mealTypes)).apply();
    }
    
    // Cooking Time Preference
    public String getCookingTimePreference() {
        return preferences.getString(KEY_COOKING_TIME, "");
    }
    
    public void setCookingTimePreference(String cookingTime) {
        preferences.edit().putString(KEY_COOKING_TIME, cookingTime).apply();
    }
    
    // Favorite Dishes
    public List<String> getFavoriteDishes() {
        Set<String> dishSet = preferences.getStringSet(KEY_FAVORITE_DISHES, new HashSet<>());
        return new ArrayList<>(dishSet);
    }
    
    public void setFavoriteDishes(List<String> dishes) {
        preferences.edit().putStringSet(KEY_FAVORITE_DISHES, new HashSet<>(dishes)).apply();
    }
    
    // Clear all preferences
    public void clearAllPreferences() {
        preferences.edit().clear().apply();
        onboardingPrefs.edit().clear().apply();
    }
    
    // Check if user has any preferences set
    public boolean hasAnyPreferences() {
        return !getFavoriteCuisines().isEmpty() || 
               !getDietaryRestrictions().isEmpty() || 
               !getMealTypes().isEmpty() || 
               !getCookingTimePreference().isEmpty() || 
               !getFavoriteDishes().isEmpty();
    }
}
