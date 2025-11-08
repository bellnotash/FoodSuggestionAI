package com.foodsuggestionai.app.model;

import java.util.List;

public class User {

    private String _id;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private String locale;
    private String skill_level;
    private int max_cook_time;

    private List<String> favorite_cuisines;
    private List<String> dietary_preferences;
    private List<String> favorite_dishes;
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
