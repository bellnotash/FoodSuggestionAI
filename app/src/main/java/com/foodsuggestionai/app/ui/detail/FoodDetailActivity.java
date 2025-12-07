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
import com.google.android.material.tabs.TabLayout;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodDetailActivity extends AppCompatActivity {

    private ImageView foodImageView;
    private TextView foodNameTextView, descriptionTextView, viewMoreTextView, readyTimeTextView;
    private TextView caloriesValueTextView, cuisineValueTextView, categoryValueTextView, difficultyValueTextView;
    private ImageButton favoriteButton;
    private LinearLayout ingredientsLayout, instructionsLayout, reviewsLayout;
    private TabLayout tabLayout;
    private RatingBar ratingBar;
    private EditText commentEditText;
    private Button submitReviewButton;

    private boolean isFavorite = false;
    private boolean isDescriptionExpanded = false;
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

        // Setup action bar with back navigation
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Dish Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize views
        foodImageView = findViewById(R.id.imageView_food_detail);
        foodNameTextView = findViewById(R.id.textView_food_name_detail);
        descriptionTextView = findViewById(R.id.text_description);
        viewMoreTextView = findViewById(R.id.text_view_more);
        readyTimeTextView = findViewById(R.id.text_ready_time);
        caloriesValueTextView = findViewById(R.id.text_calories_value);
        cuisineValueTextView = findViewById(R.id.text_cuisine_value);
        categoryValueTextView = findViewById(R.id.text_category_value);
        difficultyValueTextView = findViewById(R.id.text_difficulty_value);
        favoriteButton = findViewById(R.id.button_favorite_detail);
        tabLayout = findViewById(R.id.tab_layout);
        ingredientsLayout = findViewById(R.id.layout_ingredients);
        instructionsLayout = findViewById(R.id.layout_instructions);
        reviewsLayout = findViewById(R.id.layout_reviews);
        ratingBar = findViewById(R.id.rating_bar_detail);
        commentEditText = findViewById(R.id.editText_comment);
        submitReviewButton = findViewById(R.id.button_submit_review);

        // Get data from Intent
        Intent intent = getIntent();
        foodId = intent.getStringExtra("food_id");

        // Load dish details from API
        loadDishDetailFromApi(foodId);

        // Check favorite status
        checkFavoriteStatus();

        // Favorite button toggle
        favoriteButton.setOnClickListener(v -> toggleFavorite());

        // View More toggle
        viewMoreTextView.setOnClickListener(v -> toggleDescription());

        // Tab selection listener
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    // Ingredients tab
                    ingredientsLayout.setVisibility(View.VISIBLE);
                    instructionsLayout.setVisibility(View.GONE);
                } else {
                    // Instructions tab
                    ingredientsLayout.setVisibility(View.GONE);
                    instructionsLayout.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        // Submit review button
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
    }

    private void toggleDescription() {
        if (isDescriptionExpanded) {
            descriptionTextView.setMaxLines(2);
            viewMoreTextView.setText(R.string.view_more);
            isDescriptionExpanded = false;
        } else {
            descriptionTextView.setMaxLines(Integer.MAX_VALUE);
            viewMoreTextView.setText(R.string.view_less);
            isDescriptionExpanded = true;
        }
    }

    private void populateDishInfoCards(DishDetailResponse dish) {
        // Calories
        if (dish.getCalories() != null && dish.getCalories() > 0) {
            caloriesValueTextView.setText(String.valueOf(dish.getCalories()));
        } else {
            caloriesValueTextView.setText("N/A");
        }

        // Cuisine
        if (dish.getCuisine() != null && !dish.getCuisine().isEmpty()) {
            cuisineValueTextView.setText(capitalize(dish.getCuisine()));
        } else {
            cuisineValueTextView.setText("N/A");
        }

        // Category (or MealType)
        String category = dish.getMealType();
        if (category == null || category.isEmpty()) {
            category = dish.getCategory();
        }
        if (category != null && !category.isEmpty()) {
            categoryValueTextView.setText(capitalize(category));
        } else {
            categoryValueTextView.setText("N/A");
        }

        // Difficulty
        if (dish.getDifficulty() != null && !dish.getDifficulty().isEmpty()) {
            difficultyValueTextView.setText(capitalize(dish.getDifficulty()));
        } else {
            difficultyValueTextView.setText("N/A");
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty())
            return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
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

                            // Basic info
                            foodNameTextView.setText(dish.getTitle());
                            descriptionTextView.setText(dish.getDescription());

                            // Time badge - use readyInMinutes if available, otherwise readyIn
                            if (dish.getReadyInMinutes() != null && dish.getReadyInMinutes() > 0) {
                                readyTimeTextView.setText(dish.getReadyInMinutes() + " Min");
                            } else if (dish.getReadyIn() != null && !dish.getReadyIn().isEmpty()) {
                                readyTimeTextView.setText(dish.getReadyIn());
                            } else {
                                readyTimeTextView.setText("N/A");
                            }

                            // Food image
                            Glide.with(FoodDetailActivity.this)
                                    .load(dish.getImageUrl())
                                    .placeholder(R.drawable.ic_restaurant_black_24dp)
                                    .centerCrop()
                                    .into(foodImageView);

                            // Populate dish info cards
                            populateDishInfoCards(dish);

                            // Ingredients
                            renderIngredients(dish.getIngredients());

                            // Directions
                            renderDirections(dish.getDirections());

                            // Load reviews
                            loadReviews(dishId);

                        } else {
                            Toast.makeText(FoodDetailActivity.this, "Dish not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<DishDetailResponse> call, Throwable t) {
                        Toast.makeText(FoodDetailActivity.this, "⚠️ Failed to load: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void renderIngredients(List<String> ingredients) {
        ingredientsLayout.removeAllViews();

        if (ingredients == null || ingredients.isEmpty()) {
            addEmptyText(ingredientsLayout, "No ingredients provided.");
            return;
        }

        int count = 0;
        for (String ingItem : ingredients) {
            if (ingItem == null)
                continue;

            // Split by semicolon if multiple in one string
            String[] parts = ingItem.split("\\s*;\\s*");
            for (String ing : parts) {
                ing = ing.trim();
                if (ing.isEmpty())
                    continue;
                count++;

                LinearLayout itemLayout = new LinearLayout(this);
                itemLayout.setOrientation(LinearLayout.HORIZONTAL);
                itemLayout.setPadding(0, 8, 0, 8);
                itemLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                // Add emoji icon
                TextView emoji = new TextView(this);
                emoji.setText(getIngredientEmoji(ing) + "  ");
                emoji.setTextSize(24f);
                itemLayout.addView(emoji);

                // Add ingredient text
                TextView item = new TextView(this);
                item.setText(ing);
                item.setTextSize(16f);
                item.setTextColor(getColor(R.color.text_dark));
                itemLayout.addView(item);

                ingredientsLayout.addView(itemLayout);
            }
        }

        // Update count in header (find first TextView and update)
        if (count > 0 && ingredientsLayout.getChildCount() > 0) {
            View firstChild = ingredientsLayout.getChildAt(0);
            if (firstChild instanceof TextView) {
                ((TextView) firstChild).setText(count + " Item");
            }
        }

        if (count == 0) {
            addEmptyText(ingredientsLayout, "No valid ingredients found.");
        }
    }

    private String getIngredientEmoji(String ingredient) {
        String lower = ingredient.toLowerCase();

        // Common ingredient emojis
        if (lower.contains("chip") || lower.contains("tortilla"))
            return "🌮";
        if (lower.contains("avocado"))
            return "🥑";
        if (lower.contains("cabbage") || lower.contains("lettuce"))
            return "🥬";
        if (lower.contains("peanut"))
            return "🥜";
        if (lower.contains("onion"))
            return "🧅";
        if (lower.contains("tomato"))
            return "🍅";
        if (lower.contains("carrot"))
            return "🥕";
        if (lower.contains("potato"))
            return "🥔";
        if (lower.contains("pepper") || lower.contains("chili"))
            return "🌶️";
        if (lower.contains("garlic"))
            return "🧄";
        if (lower.contains("chicken"))
            return "🍗";
        if (lower.contains("beef") || lower.contains("meat"))
            return "🥩";
        if (lower.contains("fish"))
            return "🐟";
        if (lower.contains("egg"))
            return "🥚";
        if (lower.contains("cheese"))
            return "🧀";
        if (lower.contains("milk"))
            return "🥛";
        if (lower.contains("rice"))
            return "🍚";
        if (lower.contains("bread"))
            return "🍞";
        if (lower.contains("mushroom"))
            return "🍄";
        if (lower.contains("corn"))
            return "🌽";
        if (lower.contains("lemon") || lower.contains("lime"))
            return "🍋";
        if (lower.contains("oil") || lower.contains("butter"))
            return "🧈";
        if (lower.contains("salt") || lower.contains("sugar"))
            return "🧂";

        // Default
        return "🥘";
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
            if (step.isEmpty())
                continue;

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
                                            : R.drawable.ic_favorite_outline_24dp);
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

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
