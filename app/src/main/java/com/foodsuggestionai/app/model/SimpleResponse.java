package com.foodsuggestionai.app.model;

public class SimpleResponse {
    private boolean success;
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    // Nếu muốn dễ debug
    @Override
    public String toString() {
        return "SimpleResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                '}';
    }
}
