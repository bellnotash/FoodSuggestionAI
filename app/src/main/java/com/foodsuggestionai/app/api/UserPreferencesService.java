package com.foodsuggestionai.app.api;

import com.foodsuggestionai.app.model.OnboardingData;
import com.foodsuggestionai.app.model.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface UserPreferencesService {
    
    @POST("users/{userId}/profile")
    Call<ApiResponse<Void>> saveUserProfile(
        @Path("userId") String userId,
        @Body UserProfileRequest request
    );
    
    @POST("users/{userId}/favorite-cuisines")
    Call<ApiResponse<Void>> saveFavoriteCuisines(
        @Path("userId") String userId,
        @Body FavoriteCuisinesRequest request
    );
    
    @POST("users/{userId}/dietary-restrictions")
    Call<ApiResponse<Void>> saveDietaryRestrictions(
        @Path("userId") String userId,
        @Body DietaryRestrictionsRequest request
    );
    
    @POST("users/{userId}/meal-preferences")
    Call<ApiResponse<Void>> saveMealPreferences(
        @Path("userId") String userId,
        @Body MealPreferencesRequest request
    );
    
    @POST("users/{userId}/cooking-preferences")
    Call<ApiResponse<Void>> saveCookingPreferences(
        @Path("userId") String userId,
        @Body CookingPreferencesRequest request
    );
    
    @POST("users/{userId}/favorite-dishes")
    Call<ApiResponse<Void>> saveFavoriteDishes(
        @Path("userId") String userId,
        @Body FavoriteDishesRequest request
    );
    
    // Complete onboarding in one call
    @PUT("users/{userId}/profile")
    Call<User> completeOnboarding(
        @Path("userId") String userId,
        @Body OnboardingData onboardingData
    );
}
