package com.foodsuggestionai.app.ui.profile;

import java.util.List;
public class UserProfileModel {
    private String user_id;
    private String locale;
    private String skill_level;
    private Integer max_cook_time;
    private List<String> dietary_preferences;
    private String created_at;
    private String updated_at;

    // --- Getters & Setters ---
    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getSkill_level() {
        return skill_level;
    }

    public void setSkill_level(String skill_level) {
        this.skill_level = skill_level;
    }

    public Integer getMax_cook_time() {
        return max_cook_time;
    }

    public void setMax_cook_time(Integer max_cook_time) {
        this.max_cook_time = max_cook_time;
    }

    public List<String> getDietary_preferences() {
        return dietary_preferences;
    }

    public void setDietary_preferences(List<String> dietary_preferences) {
        this.dietary_preferences = dietary_preferences;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(String updated_at) {
        this.updated_at = updated_at;
    }
}
