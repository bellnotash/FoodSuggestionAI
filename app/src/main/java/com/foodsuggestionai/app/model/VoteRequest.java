package com.foodsuggestionai.app.model;

public class VoteRequest { private String userId;
    private double rating;
    private String comment;

    public VoteRequest(String userId, double rating, String comment) {
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
    }

    public String getUserId() {
        return userId;
    }

    public double getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}
