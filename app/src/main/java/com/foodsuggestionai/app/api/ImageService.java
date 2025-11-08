package com.foodsuggestionai.app.api;

import com.foodsuggestionai.app.model.DetectResponse;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ImageService {
    @Multipart
    @POST("image/detect-ingredients")
    Call<DetectResponse> uploadImage(@Part MultipartBody.Part image);
}