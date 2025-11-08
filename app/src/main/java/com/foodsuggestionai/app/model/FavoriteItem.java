package com.foodsuggestionai.app.model;

public class FavoriteItem {
    private String _id;
    private Dish dish;

    public String getId() { return _id; }
    public Dish getDish() { return dish; }

    public static class Dish {
        private String _id;
        private int id;
        private String title;
        private String description;
        private String image_url;
        private String cuisine;

        public String getId() { return _id; }
        public int getIntId() { return id; }
        public String getTitle() { return title; }
        public String getDescription() { return description == null ? "" : description; }
        public String getImageUrl() { return image_url; }
        public String getCuisine() { return cuisine; }
    }
}
