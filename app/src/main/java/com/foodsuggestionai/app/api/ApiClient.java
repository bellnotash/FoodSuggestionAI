package com.foodsuggestionai.app.api;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.foodsuggestionai.app.model.OnboardingData;
import com.foodsuggestionai.app.model.User;

import java.util.HashSet;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://api.foodaisuggest.online/";
    private static final String TAG = "ApiClient";

    private static final String PREFS_NAME = "user_prefs";
    private static final String KEY_TOKEN = "access_token";

    private static ApiClient instance;
    private final Context context;

    // 🔥 Khai báo các service
    private AuthService authService;
    private ImageService imageService;
    private RecipeService recipeService;
    private UserPreferencesService userPreferencesService;
    private RecommendationService recommendationService;

    private ApiClient(Context context) {
        this.context = context.getApplicationContext();
        setupRetrofit();
    }

    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context);
        }
        return instance;
    }

    private void setupRetrofit() {
        // Logging cho debug
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Tạo các service Retrofit
        authService = retrofit.create(AuthService.class);
        imageService = retrofit.create(ImageService.class);
        userPreferencesService = retrofit.create(UserPreferencesService.class);
        recommendationService = retrofit.create(RecommendationService.class);
        recipeService = retrofit.create(RecipeService.class);
    }

    // ===================== AUTH =====================
    public void login(String email, String password, ApiCallback<LoginResponse> callback) {
        LoginRequest request = new LoginRequest(email, password);
        Call<LoginResponse> call = authService.login(request);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();

                    saveToken(loginResponse.getAccessToken());
                    saveUser(loginResponse.getUser()); // ✅ Lưu user luôn sau khi login

                    Log.d(TAG, "✅ Login thành công cho " + loginResponse.getUser().getEmail());
                    callback.onSuccess(loginResponse);
                } else {
                    callback.onError("❌ Login thất bại: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                callback.onError("⚠️ Lỗi mạng: " + t.getMessage());
            }
        });
    }

    public void register(String fullName, String email, String password, String phone, ApiCallback<User> callback) {
        RegisterRequest request = new RegisterRequest(fullName, email, password, phone);

        authService.register(request).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("❌ Đăng ký thất bại: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError("⚠️ Lỗi mạng: " + t.getMessage());
            }
        });
    }

    public void forgotPassword(String email, ApiCallback<ApiResponse> callback) {
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);

        authService.forgotPassword(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("❌ Không thể gửi email khôi phục.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("⚠️ Lỗi mạng: " + t.getMessage());
            }
        });
    }

    public void resetPassword(String email, String otp, String newPassword, ApiCallback<ApiResponse> callback) {
        ResetPasswordRequest request = new ResetPasswordRequest(email, otp, newPassword);

        authService.resetPassword(request).enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("❌ Reset mật khẩu thất bại.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                callback.onError("⚠️ Lỗi mạng: " + t.getMessage());
            }
        });
    }

    // ✅ Lưu user vào SharedPreferences
    private void saveUser(User user) {
        SharedPreferences prefs = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_id", user.getId());
        editor.putString("user_name", user.getFullName());
        editor.putString("user_email", user.getEmail());
        editor.putString("user_role", user.getRole());
        editor.apply();
    }

    // ✅ Lấy user ID khi cần (ví dụ vote, favorite)
    public String getUserId() {
        SharedPreferences prefs = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
        return prefs.getString("user_id", null);
    }

    // ✅ Kiểm tra có user đã login chưa
    public boolean isUserLoggedIn() {
        SharedPreferences prefs = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
        return prefs.contains("user_id") && getToken() != null;
    }

    // ✅ Xoá thông tin user khi logout
    public void clearUserData() {
        context.getSharedPreferences("user_data", Context.MODE_PRIVATE).edit().clear().apply();
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }

    private void saveToken(String token) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TOKEN, null);
    }

    // ===================== USER PREFERENCES =====================
    public void saveOnboardingData(OnboardingData onboardingData, ApiCallback<Void> callback) {
        String userId = getUserId(); // Lấy userId hiện tại sau khi đăng nhập

        // Gọi API cập nhật profile (PUT /users/:id/profile)
        Call<User> call = userPreferencesService.completeOnboarding(userId, onboardingData);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User updatedUser = response.body();
                    saveUserInfo(response.body());
                    Log.d(TAG, "✅ Onboarding data saved successfully to backend for user: "
                            + updatedUser.getFullName() + " (" + updatedUser.getEmail() + ")");

                    callback.onSuccess(null);
                } else {
                    Log.e(TAG, "HTTP Error: " + response.code());
                    callback.onError("Failed to save preferences. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Log.e(TAG, "Network Error: " + t.getMessage());
                callback.onError("Network error. Please check your connection and try again.");
            }
        });

    }

    // ===================== GETTERS =====================
    public ImageService getImageService() {
        return imageService;
    }

    public RecommendationService getRecommendationService() {
        return recommendationService;
    }

    public UserPreferencesService getUserPreferencesService() {
        return userPreferencesService;
    }

    public RecipeService getRecipeService() {
        return recipeService;
    }

    private void saveUserInfo(User user) {
        SharedPreferences prefs = context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Save user basic info
        editor.putString("user_name", user.getFullName());
        editor.putString("user_email", user.getEmail());
        editor.putString("user_phone", user.getPhone());
        editor.putString("locale", user.getLocale());
        editor.putString("skill_level", user.getSkillLevel());
        editor.putInt("max_cook_time", user.getMaxCookTime());

        // Save survey preferences
        if (user.getFavoriteCuisines() != null)
            editor.putStringSet("favorite_cuisines", new HashSet<>(user.getFavoriteCuisines()));

        if (user.getDietaryPreferences() != null)
            editor.putStringSet("dietary_preferences", new HashSet<>(user.getDietaryPreferences()));

        if (user.getMealTypes() != null)
            editor.putStringSet("meal_types", new HashSet<>(user.getMealTypes()));

        if (user.getFavoriteDishes() != null)
            editor.putStringSet("favorite_dishes", new HashSet<>(user.getFavoriteDishes()));

        editor.apply();
    }

    // ===================== CALLBACK INTERFACE =====================
    public interface ApiCallback<T> {
        void onSuccess(T result);

        void onError(String error);
    }
}
