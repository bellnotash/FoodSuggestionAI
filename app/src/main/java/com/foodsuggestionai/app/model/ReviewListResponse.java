package com.foodsuggestionai.app.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReviewListResponse extends java.util.ArrayList<ReviewListResponse.Review> {

    public static class Review {
        private String _id;
        private String comment;
        private double score;
        private String createdAt;
        private User user;

        public String getId() { return _id; }
        public String getComment() { return comment; }
        public double getRating() { return score; }
        public String getCreatedAt() { return createdAt; }
        public User getUser() { return user; }

        public String getUserName() {
            return user != null ? user.getFullName() : "Anonymous";
        }

        public String getDate() {
            try {
                SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
                Date date = input.parse(createdAt);
                SimpleDateFormat output = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                return output.format(date);
            } catch (Exception e) {
                return createdAt;
            }
        }

        public static class User {
            private String _id;
            private String fullName;
            private String email;

            public String getId() { return _id; }
            public String getFullName() { return fullName; }
            public String getEmail() { return email; }
        }
    }
}
