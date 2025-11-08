package com.foodsuggestionai.app.api;

import com.foodsuggestionai.app.model.DishDetailResponse;
import com.foodsuggestionai.app.model.FavoriteCheckResponse;
import com.foodsuggestionai.app.model.FavoriteItem;
import com.foodsuggestionai.app.model.ReviewListResponse;
import com.foodsuggestionai.app.model.SimpleResponse;
import com.foodsuggestionai.app.model.VoteRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface RecipeService {
    @GET("favorites/check/{userId}/{dishId}")
    Call<FavoriteCheckResponse> checkFavorite(@Path("userId") String userId, @Path("dishId") String dishId);

    @POST("favorites/{userId}/{dishId}")
    Call<SimpleResponse> addFavorite(@Path("userId") String userId, @Path("dishId") String dishId);

    @DELETE("favorites/{userId}/{dishId}")
    Call<SimpleResponse> removeFavorite(@Path("userId") String userId, @Path("dishId") String dishId);

    @POST("ratings/{dishId}/{userId}")
    Call<SimpleResponse> voteRecipe(@Path("dishId") String dishId, @Path("userId") String userId, @Body VoteRequest body);

    @GET("ratings/{dishId}")
    Call<ReviewListResponse> getReviews(
            @Path("dishId") String dishId
    );

    @GET("favorites/{userId}")
    Call<List<FavoriteItem>> getFavorites(@Path("userId") String userId);

    @GET("dishes/{id}")
    Call<DishDetailResponse> getDishDetail(@Path("id") String id);

}
