package com.foodsuggestionai.app.ui.detail;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.api.RecipeService;
import com.foodsuggestionai.app.model.*;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodDetailActivity extends AppCompatActivity {

    private ImageView foodImageView;
    private TextView foodNameTextView, foodDescriptionTextView, matchPercentText;
    private TextView dishOrigin, dishDifficulty, dishCookTime, dishServings, dishIntro;
    private LinearLayout aboutLayout;
    private ImageButton favoriteButton;
    private LinearLayout ingredientsLayout, instructionsLayout, reviewsLayout;
    private ExtendedFloatingActionButton startCookingButton;
    private RatingBar ratingBar;
    private EditText commentEditText;
    private Button submitReviewButton;

    private boolean isFavorite = false;
    private String foodId;
    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        userId = ApiClient.getInstance(this).getUserId();
        if (userId == null) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dish Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Ánh xạ view
        foodImageView = findViewById(R.id.imageView_food_detail);
        foodNameTextView = findViewById(R.id.textView_food_name_detail);
        foodDescriptionTextView = findViewById(R.id.text_dish_intro);
        favoriteButton = findViewById(R.id.button_favorite_detail);
        matchPercentText = findViewById(R.id.text_match_percent);
        ingredientsLayout = findViewById(R.id.layout_ingredients);
        instructionsLayout = findViewById(R.id.layout_instructions);
        reviewsLayout = findViewById(R.id.layout_reviews);
        aboutLayout = findViewById(R.id.layout_about_dish);
        dishOrigin = findViewById(R.id.text_dish_origin);
        dishDifficulty = findViewById(R.id.text_dish_difficulty);
        dishCookTime = findViewById(R.id.text_dish_cook_time);
        dishServings = findViewById(R.id.text_dish_servings);
        dishIntro = findViewById(R.id.text_dish_intro);
        ratingBar = findViewById(R.id.rating_bar_detail);
        commentEditText = findViewById(R.id.editText_comment);
        submitReviewButton = findViewById(R.id.button_submit_review);

        // Nhận dữ liệu từ Intent
        Intent intent = getIntent();
        foodId = intent.getStringExtra("food_id");
        double matchPercent = intent.getDoubleExtra("match_percent", 0);
        matchPercentText.setText(String.format("Match: %.1f%%", matchPercent * 100));

        // Gọi API lấy chi tiết món ăn
        loadDishDetailFromApi(foodId);

        // Kiểm tra trạng thái yêu thích ban đầu
        checkFavoriteStatus();

        // ❤️ Toggle yêu thích
        favoriteButton.setOnClickListener(v -> toggleFavorite());

        // 🔘 Gửi đánh giá
        submitReviewButton.setOnClickListener(v -> {
            double rating = ratingBar.getRating();
            String comment = commentEditText.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(this, "Please give a rating first!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (comment.isEmpty()) {
                Toast.makeText(this, "Please enter your comment!", Toast.LENGTH_SHORT).show();
                return;
            }
            submitRating(rating, comment);
        });

        // 🧡 Nút bắt đầu nấu
    }

    private void loadDishDetailFromApi(String dishId) {
        ApiClient.getInstance(this)
                .getRecipeService()
                .getDishDetail(dishId)
                .enqueue(new Callback<DishDetailResponse>() {
                    @Override
                    public void onResponse(Call<DishDetailResponse> call, Response<DishDetailResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            DishDetailResponse dish = response.body();

                            // Thông tin cơ bản
                            foodNameTextView.setText(dish.getTitle());
                            dishIntro.setText(dish.getDescription());
                            Glide.with(FoodDetailActivity.this)
                                    .load(dish.getImageUrl())
                                    .placeholder(R.drawable.ic_restaurant_black_24dp)
                                    .centerCrop()
                                    .into(foodImageView);

                            // Giới thiệu
                            renderDishAbout(
                                    dish.getCuisine(),
                                    dish.getDifficulty(),
                                    dish.getReadyIn(),
                                    dish.getServes(),
                                    dish.getDescription()
                            );

                            // Ingredients
                            renderIngredients(dish.getIngredients());

                            // Directions
                            renderDirections(dish.getDirections());

                        } else {
                            Toast.makeText(FoodDetailActivity.this, "Dish not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<DishDetailResponse> call, Throwable t) {
                        Toast.makeText(FoodDetailActivity.this, "⚠️ Failed to load: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void renderDishAbout(String cuisine, String difficulty, String cookTime, String serves, String desc) {
        if ((cuisine == null || cuisine.isEmpty()) &&
                (difficulty == null || difficulty.isEmpty()) &&
                (cookTime == null || cookTime.isEmpty()) &&
                (serves == null || serves.isEmpty())) {
            aboutLayout.setVisibility(View.GONE);
            return;
        }

        aboutLayout.setVisibility(View.VISIBLE);
        dishOrigin.setVisibility((cuisine != null && !cuisine.isEmpty()) ? View.VISIBLE : View.GONE);
        dishDifficulty.setVisibility((difficulty != null && !difficulty.isEmpty()) ? View.VISIBLE : View.GONE);
        dishCookTime.setVisibility((cookTime != null && !cookTime.isEmpty()) ? View.VISIBLE : View.GONE);
        dishServings.setVisibility((serves != null && !serves.isEmpty()) ? View.VISIBLE : View.GONE);

        if (cuisine != null) dishOrigin.setText("🌍 Cuisine: " + cuisine);
        if (difficulty != null) dishDifficulty.setText("💪 Difficulty: " + difficulty);
        if (cookTime != null) dishCookTime.setText("⏱️ Ready in: " + cookTime);
        if (serves != null) dishServings.setText("🍽️ Serves: " + serves);
    }

    private void renderIngredients(List<String> ingredients) {
        ingredientsLayout.removeAllViews();

        if (ingredients == null || ingredients.isEmpty()) {
            addEmptyText(ingredientsLayout, "No ingredients provided.");
            return;
        }

        int count = 0;
        for (String ingItem : ingredients) {
            if (ingItem == null) continue;

            // ✳️ Cắt từng phần tử theo dấu ";" nếu có
            String[] parts = ingItem.split("\\s*;\\s*");
            for (String ing : parts) {
                ing = ing.trim();
                if (ing.isEmpty()) continue;
                count++;

                TextView item = new TextView(this);
                item.setText("• " + ing);
                item.setTextSize(17f);
                item.setTextColor(getColor(R.color.text_dark));
                item.setPadding(0, 6, 0, 6);
                ingredientsLayout.addView(item);
            }
        }

        if (count == 0) {
            addEmptyText(ingredientsLayout, "No valid ingredients found.");
        }
    }

    private void addEmptyText(LinearLayout layout, String msg) {
        TextView empty = new TextView(this);
        empty.setText(msg);
        empty.setTextColor(getColor(R.color.text_gray));
        layout.addView(empty);
    }



    private void renderDirections(String directions) {
        instructionsLayout.removeAllViews();

        if (directions == null || directions.trim().isEmpty()) {
            addEmptyText(instructionsLayout, "No cooking steps available.");
            return;
        }

        // Tách theo dấu ";" hoặc xuống dòng
        String[] steps = directions.split("\\s*;\\s*|\\r?\\n");

        LayoutInflater inflater = LayoutInflater.from(this);
        int count = 1;

        for (String step : steps) {
            step = step.trim();
            if (step.isEmpty()) continue;

            View stepView = inflater.inflate(R.layout.item_instruction_step, instructionsLayout, false);
            ((TextView) stepView.findViewById(R.id.text_step_number)).setText(String.valueOf(count++));
            ((TextView) stepView.findViewById(R.id.text_step_description)).setText(step);

            instructionsLayout.addView(stepView);
        }

        if (count == 1) {
            addEmptyText(instructionsLayout, "No valid steps found.");
        }
    }


    // ✅ Kiểm tra trạng thái yêu thích
    private void checkFavoriteStatus() {
        ApiClient.getInstance(this).getRecipeService()
                .checkFavorite(userId, foodId)
                .enqueue(new Callback<FavoriteCheckResponse>() {
                    @Override
                    public void onResponse(Call<FavoriteCheckResponse> call, Response<FavoriteCheckResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            isFavorite = response.body().isFavorite();
                            favoriteButton.setImageResource(
                                    isFavorite ? R.drawable.ic_favorite_black_24dp
                                            : R.drawable.ic_favorite_outline_24dp
                            );
                        }
                    }

                    @Override
                    public void onFailure(Call<FavoriteCheckResponse> call, Throwable t) {
                        favoriteButton.setImageResource(R.drawable.ic_favorite_outline_24dp);
                    }
                });
    }

    // ❤️ Thêm/Xoá yêu thích
    private void toggleFavorite() {
        isFavorite = !isFavorite;
        favoriteButton.setImageResource(isFavorite
                ? R.drawable.ic_favorite_black_24dp
                : R.drawable.ic_favorite_outline_24dp);

        RecipeService service = ApiClient.getInstance(this).getRecipeService();
        Call<SimpleResponse> call = isFavorite
                ? service.addFavorite(userId, foodId)
                : service.removeFavorite(userId, foodId);

        call.enqueue(new Callback<SimpleResponse>() {
            @Override
            public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getMessage();
                    if (msg == null || msg.trim().isEmpty()) {
                        msg = isFavorite ? "Added to favorites ❤️" : "Removed from favorites 💔";
                    }
                    Toast.makeText(FoodDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(FoodDetailActivity.this, "Action failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<SimpleResponse> call, Throwable t) {
                Toast.makeText(FoodDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ⭐ Gửi đánh giá
    private void submitRating(double rating, String comment) {
        ApiClient.getInstance(this).getRecipeService()
                .voteRecipe(foodId, userId, new VoteRequest(userId, rating, comment))
                .enqueue(new Callback<SimpleResponse>() {
                    @Override
                    public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(FoodDetailActivity.this, "⭐ Review submitted!", Toast.LENGTH_SHORT).show();
                            commentEditText.setText("");
                            ratingBar.setRating(0);
                            loadReviews(foodId);
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleResponse> call, Throwable t) {
                        Toast.makeText(FoodDetailActivity.this, "Failed to submit review", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // 💬 Hiển thị review người dùng
    private void loadReviews(String dishId) {
        ApiClient.getInstance(this).getRecipeService()
                .getReviews(dishId)
                .enqueue(new Callback<ReviewListResponse>() {
                    @Override
                    public void onResponse(Call<ReviewListResponse> call, Response<ReviewListResponse> response) {
                        reviewsLayout.removeAllViews();
                        if (response.isSuccessful() && response.body() != null) {
                            List<ReviewListResponse.Review> reviews = response.body();

                            if (reviews.isEmpty()) {
                                TextView empty = new TextView(FoodDetailActivity.this);
                                empty.setText("No reviews yet. Be the first to rate this dish!");
                                empty.setTextColor(getColor(R.color.text_gray));
                                empty.setPadding(8, 16, 8, 16);
                                reviewsLayout.addView(empty);
                                return;
                            }

                            for (ReviewListResponse.Review r : reviews) {
                                View itemView = getLayoutInflater().inflate(R.layout.item_review, reviewsLayout, false);

                                ((TextView) itemView.findViewById(R.id.text_user_name)).setText(r.getUserName());
                                ((RatingBar) itemView.findViewById(R.id.rating_user)).setRating((float) r.getRating());
                                ((TextView) itemView.findViewById(R.id.text_user_comment)).setText(r.getComment());
                                ((TextView) itemView.findViewById(R.id.text_review_date)).setText(r.getDate());

                                reviewsLayout.addView(itemView);
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<ReviewListResponse> call, Throwable t) {
                        Toast.makeText(FoodDetailActivity.this, "Error loading reviews", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // 🧂 Render danh sách nguyên liệu
    private void renderMockIngredients() {
        String[] ingredients = {"500g beef", "2 carrots", "3 potatoes", "1 onion", "3 cloves garlic"};
        ingredientsLayout.removeAllViews();

        for (String ingredient : ingredients) {
            TextView item = new TextView(this);
            item.setText("• " + ingredient);
            item.setTextSize(17f);
            item.setTextColor(getColor(R.color.text_dark));
            item.setPadding(0, 6, 0, 6);
            ingredientsLayout.addView(item);
        }
    }

    // 🍳 Render các bước nấu ăn có số thứ tự tròn
    private void renderMockSteps() {
        String[] steps = {
                "Preheat your oven to 400°F (200°C).",
                "Rinse chicken with cool water, then pat dry with paper towels.",
                "Mix spices and rub evenly all over the chicken.",
                "Place chicken in a baking dish and roast for 60 minutes.",
                "Let rest for 10 minutes before serving."
        };

        instructionsLayout.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < steps.length; i++) {
            View stepView = inflater.inflate(R.layout.item_instruction_step, instructionsLayout, false);
            TextView stepNumber = stepView.findViewById(R.id.text_step_number);
            TextView stepDescription = stepView.findViewById(R.id.text_step_description);

            stepNumber.setText(String.valueOf(i + 1));
            stepDescription.setText(steps[i]);

            instructionsLayout.addView(stepView);
        }
    }

    // 🧡 Dialog hướng dẫn nấu tuần tự
    private void showCookingStepsDialog() {
        final String[] steps = {"Cut vegetables", "Cook beef", "Simmer 45 mins", "Serve hot"};
        final int[] idx = {0};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setCancelable(false);
        builder.setTitle("Let's cook!");
        builder.setMessage(steps[idx[0]]);
        builder.setPositiveButton("Next", (dialog, which) -> {
            idx[0]++;
            if (idx[0] < steps.length) showNextStep(idx[0], steps);
            else Toast.makeText(this, "🎉 Done! Enjoy your meal!", Toast.LENGTH_LONG).show();
        });
        builder.show();
    }

    private void showNextStep(int index, String[] steps) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Step " + (index + 1));
        builder.setMessage(steps[index]);
        builder.setPositiveButton(index == steps.length - 1 ? "Finish" : "Next", (d, w) -> {
            if (index + 1 < steps.length) showNextStep(index + 1, steps);
            else Toast.makeText(this, "🎉 Cooking completed!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", (d, w) -> d.dismiss());
        builder.show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
