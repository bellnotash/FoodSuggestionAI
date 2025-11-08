package com.foodsuggestionai.app.model;

public class FoodSuggestion {
    private String id;

    private double matchPercent; // 🔥 thêm trường này
    private String name;
    private String description;
    private String imageUrl;
    private boolean favorite;

    public FoodSuggestion(String id, String name, String description, String imageUrl, double matchPercent) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.favorite = false;
        this.matchPercent = matchPercent;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public boolean isFavorite() { return favorite; }

    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public double getMatchPercent() { return matchPercent; }

}
