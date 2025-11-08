package com.foodsuggestionai.app.ui.suggestions;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.adapter.FoodSuggestionAdapter;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.model.FoodSuggestion;
import com.foodsuggestionai.app.model.RecommendResponse;
import com.foodsuggestionai.app.viewmodel.SharedQueryViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SuggestionsFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private FoodSuggestionAdapter adapter;
    private final List<FoodSuggestion> suggestionList = new ArrayList<>();

    private boolean isLoading = false;
    private boolean hasMore = true;
    private int currentPage = 1;

    private String lastQuery = "tomato beef"; // query mặc định
    private String cuisine = "any";
    private String dishType = null;

    @RequiresApi(api = Build.VERSION_CODES.O)

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_suggestion, container, false);

        recyclerView = view.findViewById(R.id.recyclerView_suggestions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        progressBar = view.findViewById(R.id.progressBar_suggestions);
        adapter = new FoodSuggestionAdapter(getContext(), suggestionList, food -> {
            Intent intent = new Intent(getContext(), com.foodsuggestionai.app.ui.detail.FoodDetailActivity.class);
            intent.putExtra("food_id", food.getId());
            intent.putExtra("food_name", food.getName());
            intent.putExtra("food_description", food.getDescription());
            intent.putExtra("food_image", food.getImageUrl());
            intent.putExtra("match_percent", food.getMatchPercent());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        // ✅ Đọc query từ SharedPreferences
        SharedPreferences prefs = requireContext().getSharedPreferences("shared_query", Context.MODE_PRIVATE);
        String query = prefs.getString("query", "");

        if (!query.isEmpty()) {
            Toast.makeText(getContext(), "🍅 Ingredients: " + query, Toast.LENGTH_SHORT).show();
            lastQuery = query;
            currentPage = 1;
            loadRecommendations(currentPage);
        } else {
            // Nếu chưa có query, dùng mặc định hoặc để trống
            lastQuery = "tomato beef"; // tuỳ bạn
            loadRecommendations(currentPage);
        }

        return view;
    }


    private void loadRecommendations(int page) {
        if (isLoading) return;

        isLoading = true;
        progressBar.setVisibility(View.VISIBLE);

        Map<String, Object> body = new HashMap<>();
        body.put("query", lastQuery);       // ✅ Query cập nhật từ UploadFragment
        body.put("cuisine", cuisine);
        body.put("dish_type", dishType);
        body.put("difficulty", null);
        body.put("max_time", 120);
        body.put("page", page);
        body.put("limit", 10);

        ApiClient.getInstance(requireContext())
                .getRecommendationService()
                .getRecommendations(body)
                .enqueue(new Callback<RecommendResponse>() {
                    @Override
                    public void onResponse(Call<RecommendResponse> call, Response<RecommendResponse> response) {
                        progressBar.setVisibility(View.GONE);
                        isLoading = false;

                        if (response.isSuccessful() && response.body() != null) {
                            RecommendResponse data = response.body();
                            if (page == 1) suggestionList.clear();

                            for (RecommendResponse.Recipe r : data.getResults()) {
                                suggestionList.add(new FoodSuggestion(
                                        String.valueOf(r.getId()),
                                        r.getTitle(),
                                        r.getDescription(),
                                        r.getImage(),
                                        r.getBaseScore()
                                ));
                            }

                            adapter.notifyDataSetChanged();
                            hasMore = page * 10 < data.getTotalFound();
                        } else {
                            Toast.makeText(getContext(), "❌ API error " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RecommendResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        isLoading = false;
                        Toast.makeText(getContext(), "⚠️ " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
