package com.foodsuggestionai.app.model;

import java.util.List;

public class RecommendResponse {
    private String status;
    private String query_used;
    private List<Recipe> results;
    private int page;
    private int limit;
    private int total_found;
    public List<Recipe> getResults() { return results; }

    public static class Recipe {
        private int id;
        private String title;
        private String description;
        private String image;
        private double base_score;

        public int getId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description; }
        public String getImage() { return image; }
        public double getBaseScore() { return base_score; }
    }
    public int getTotalFound() {
        return total_found;
    }
}
