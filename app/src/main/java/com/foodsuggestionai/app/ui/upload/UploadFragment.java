package com.foodsuggestionai.app.ui.upload;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodsuggestionai.app.R;
import com.foodsuggestionai.app.adapter.IngredientAdapter;
import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.databinding.FragmentUploadBinding;
import com.foodsuggestionai.app.model.DetectResponse;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import androidx.lifecycle.ViewModelProvider;
import com.foodsuggestionai.app.viewmodel.SharedQueryViewModel;

public class UploadFragment extends Fragment {

    private FragmentUploadBinding binding;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    private List<String> ingredients = new ArrayList<>();
    private IngredientAdapter adapter;
    private Uri selectedImageUri;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentUploadBinding.inflate(inflater, container, false);

        setupUI();
        setupImagePicker();
        setupPermissionLauncher();

        return binding.getRoot();
    }

    private void setupUI() {
        binding.uploadArea.setOnClickListener(v -> checkPermissionAndOpenGallery());
        binding.selectPhotosButton.setOnClickListener(v -> checkPermissionAndOpenGallery());

        binding.analyzeButton.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(getContext(), "Please select an image first.", Toast.LENGTH_SHORT).show();
                return;
            }
            uploadImageToServer(selectedImageUri);
        });

        binding.viewDishSuggestionsButton.setOnClickListener(v -> {
            String query = String.join(" ", ingredients);

            // ✅ Lưu query vào SharedPreferences
            SharedPreferences prefs = requireContext().getSharedPreferences("shared_query", Context.MODE_PRIVATE);
            prefs.edit().putString("query", query).apply();

            Toast.makeText(getContext(), "Saved ingredients: " + query, Toast.LENGTH_SHORT).show();

            // ✅ Chuyển sang tab Suggestion
            com.google.android.material.bottomnavigation.BottomNavigationView navView =
                    requireActivity().findViewById(R.id.nav_view);
            if (navView != null) {
                navView.setSelectedItemId(R.id.navigation_suggestion);
            }
        });






        binding.analyzeButton.setVisibility(View.GONE);
    }

    private void uploadImageToServer(Uri imageUri) {
        Toast.makeText(getContext(), "Uploading image...", Toast.LENGTH_SHORT).show();
        binding.analyzeButton.setEnabled(false);

        try {
            File file = createTempFileFromUri(imageUri);

            RequestBody requestFile = RequestBody.create(
                    MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("image", file.getName(), requestFile);

            ApiClient.getInstance(requireContext()).getImageService().uploadImage(body)
                    .enqueue(new Callback<DetectResponse>() {
                        @Override
                        public void onResponse(Call<DetectResponse> call, Response<DetectResponse> response) {
                            binding.analyzeButton.setEnabled(true);
                            if (response.isSuccessful() && response.body() != null) {
                                showResult(response.body());
                            } else {
                                Toast.makeText(getContext(), "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<DetectResponse> call, Throwable t) {
                            binding.analyzeButton.setEnabled(true);
                            Toast.makeText(getContext(), "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(getContext(), "Error preparing image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createTempFileFromUri(Uri uri) throws IOException {
        InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload_", ".jpg", requireContext().getCacheDir());
        try (OutputStream outputStream = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
        }
        inputStream.close();
        return tempFile;
    }

    private void showResult(DetectResponse data) {
        // Cập nhật UI cho món ăn
        binding.ingredientSection.setVisibility(View.VISIBLE);

        // Clear danh sách cũ
        ingredients.clear();

        // Thêm nguyên liệu từ response
        if (data.getIngredients() != null && !data.getIngredients().isEmpty()) {
            ingredients.addAll(data.getIngredients());
        }

        // Hiển thị tiêu đề món ăn và thông tin chi tiết
        String dishInfo = "🍽️ " + data.getTitle() + "\n"
                + "📂 " + (data.getCategory() != null ? data.getCategory() : "Unknown") + "\n"
                + (data.getUrl() != null ? "🔗 " + data.getUrl() : "");

        Toast.makeText(getContext(), "Detected: " + data.getTitle(), Toast.LENGTH_SHORT).show();

        // Cập nhật danh sách nguyên liệu
        if (adapter == null) {
            adapter = new IngredientAdapter(ingredients, ingredient -> {
                ingredients.remove(ingredient);
                adapter.notifyDataSetChanged();
                if (ingredients.isEmpty()) {
                    binding.analyzeButton.setVisibility(View.GONE);
                }
            });
            binding.ingredientRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
            binding.ingredientRecycler.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }

        // Cập nhật header của danh sách (tên món)
//        TextView headerText = new TextView(requireContext());
//        headerText.setText(dishInfo);
//        headerText.setTextColor(getResources().getColor(R.color.text_dark));
//        headerText.setTextSize(16);
//        headerText.setPadding(0, 0, 0, 24);

        // Nếu LinearLayout chưa có header, thêm vào trên RecyclerView
        if (binding.ingredientSection.getChildCount() > 0) {
            View firstChild = binding.ingredientSection.getChildAt(0);
            if (!(firstChild instanceof TextView && ((TextView) firstChild).getText().toString().contains("🍽️"))) {
//                binding.ingredientSection.addView(headerText, 0);
            }
        }

        // Xử lý nút Add Ingredient
        binding.addIngredientButton.setOnClickListener(v -> {
            String newIngredient = binding.addIngredientInput.getText().toString().trim();
            if (!newIngredient.isEmpty()) {
                ingredients.add(newIngredient);
                adapter.notifyDataSetChanged();
                binding.addIngredientInput.setText("");
            } else {
                Toast.makeText(getContext(), "Please enter an ingredient name", Toast.LENGTH_SHORT).show();
            }
        });




    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            binding.selectedImageView.setImageURI(imageUri);
                            selectedImageUri = imageUri;
                            binding.selectedImageView.setVisibility(View.VISIBLE);
                            binding.uploadInstructions.setText("✅ Photo uploaded successfully");
                            binding.analyzeButton.setVisibility(View.VISIBLE);
                        }
                    }
                }
        );
    }

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) openGallery();
                    else Toast.makeText(getContext(), "Permission denied. Cannot access photos.", Toast.LENGTH_SHORT).show();
                }
        );
    }

    private void checkPermissionAndOpenGallery() {
        String permission = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission)
                == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            permissionLauncher.launch(permission);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
