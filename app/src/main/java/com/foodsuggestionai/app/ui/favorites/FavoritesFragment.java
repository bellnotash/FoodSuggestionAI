package com.foodsuggestionai.app.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.adapter.FavoriteAdapter;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.model.FavoriteItem;
import com.foodsuggestionai.app.model.SimpleResponse;
import com.foodsuggestionai.app.ui.detail.FoodDetailActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesFragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView emptyText;
    private ImageView emptyIcon;
    private FavoriteAdapter adapter;
    private final List<FavoriteItem> favoriteList = new ArrayList<>();

    private String userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);

        recyclerView = view.findViewById(R.id.recyclerView_favorites);
        emptyText = view.findViewById(R.id.text_favorites);
        emptyIcon = view.findViewById(R.id.imageView_favorites);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        userId = ApiClient.getInstance(requireContext()).getUserId();
        if (userId == null) {
            Toast.makeText(getContext(), "Please login again", Toast.LENGTH_SHORT).show();
            return view;
        }

        adapter = new FavoriteAdapter(getContext(), favoriteList, new FavoriteAdapter.OnFavoriteClickListener() {
            @Override
            public void onRemoveFavorite(FavoriteItem item) {
                removeFavorite(item);
            }

            @Override
            public void onClick(FavoriteItem item) {
                Intent intent = new Intent(getContext(), FoodDetailActivity.class);
                intent.putExtra("food_id", item.getDish().getId());
                intent.putExtra("food_name", item.getDish().getTitle());
                intent.putExtra("food_description", item.getDish().getDescription());
                intent.putExtra("food_image", item.getDish().getImageUrl());
                intent.putExtra("match_percent", 1.0); // yêu thích nên không cần match%
                startActivity(intent);
            }
        });

        recyclerView.setAdapter(adapter);
        loadFavorites();

        return view;
    }

    private void loadFavorites() {
        ApiClient.getInstance(requireContext())
                .getRecipeService()
                .getFavorites(userId)
                .enqueue(new Callback<List<FavoriteItem>>() {
                    @Override
                    public void onResponse(Call<List<FavoriteItem>> call, Response<List<FavoriteItem>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            favoriteList.clear();
                            favoriteList.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            boolean hasData = !favoriteList.isEmpty();
                            recyclerView.setVisibility(hasData ? View.VISIBLE : View.GONE);
                            emptyText.setVisibility(hasData ? View.GONE : View.VISIBLE);
                            emptyIcon.setVisibility(hasData ? View.GONE : View.VISIBLE);
                        } else {
                            Toast.makeText(getContext(), "Failed to load favorites", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<FavoriteItem>> call, Throwable t) {
                        Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void removeFavorite(FavoriteItem item) {
        ApiClient.getInstance(requireContext())
                .getRecipeService()
                .removeFavorite(userId, item.getDish().getId())
                .enqueue(new Callback<SimpleResponse>() {
                    @Override
                    public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                        favoriteList.remove(item);
                        adapter.notifyDataSetChanged();
                        if (favoriteList.isEmpty()) {
                            recyclerView.setVisibility(View.GONE);
                            emptyText.setVisibility(View.VISIBLE);
                            emptyIcon.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<SimpleResponse> call, Throwable t) {
                        Toast.makeText(getContext(), "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
