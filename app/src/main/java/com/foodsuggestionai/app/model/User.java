package com.foodsuggestionai.app.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class User {

    @SerializedName("_id")
    private String _id;

    @SerializedName("fullName")
    private String fullName;

    @SerializedName("email")
    private String email;

    @SerializedName("phone")
    private String phone;

    @SerializedName("role")
    private String role;

    @SerializedName("locale")
    private String locale;

    @SerializedName("skill_level")
    private String skill_level;

    @SerializedName("max_cook_time")
    private int max_cook_time;

    @SerializedName("favorite_cuisines")
    private List<String> favorite_cuisines;

    // Map dietary_restrictions from backend to dietary_preferences in app
    @SerializedName("dietary_restrictions")
    private List<String> dietary_preferences;

    @SerializedName("favorite_dishes")
    private List<String> favorite_dishes;

    @SerializedName("meal_types")
    private List<String> meal_types;

    // --- Getters ---

    public String getId() {
        return _id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }

    public String getLocale() {
        return locale;
    }

    public String getSkillLevel() {
        return skill_level;
    }

    public int getMaxCookTime() {
        return max_cook_time;
    }

    public List<String> getFavoriteCuisines() {
        return favorite_cuisines;
    }

    public List<String> getDietaryPreferences() {
        return dietary_preferences;
    }

    public List<String> getFavoriteDishes() {
        return favorite_dishes;
    }

    public List<String> getMealTypes() {
        return meal_types;
    }
}
