package com.foodsuggestionai.app.model;

import java.util.List;

public class DetectResponse {

    private String title;
    private String category;
    private String image;
    private String url;
    private double similarity;
    private List<String> ingredients;

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getImage() { return image; }
    public String getUrl() { return url; }
    public double getSimilarity() { return similarity; }
    public List<String> getIngredients() { return ingredients; }
}
