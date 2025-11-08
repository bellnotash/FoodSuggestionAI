package com.foodsuggestionai.app.api;

import com.foodsuggestionai.app.model.RecommendResponse;

import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface RecommendationService {
    @POST("recommendations")
    Call<RecommendResponse> getRecommendations(@Body Map<String, Object> body);

}
