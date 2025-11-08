package com.foodsuggestionai.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.databinding.ActivityUploadPhotosBinding;
import com.foodsuggestionai.app.model.DetectResponse;

public class UploadPhotosActivity extends AppCompatActivity {

    private ActivityUploadPhotosBinding binding;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<String> permissionLauncher;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityUploadPhotosBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupUI();
        setupImagePicker();
        setupPermissionLauncher();
    }
    
    private void setupUI() {
        // Set up the upload area click listener
        binding.uploadArea.setOnClickListener(v -> {
            checkPermissionAndOpenGallery();
        });
        
        // Set up the select photos button
        binding.selectPhotosButton.setOnClickListener(v -> {
            checkPermissionAndOpenGallery();
        });
        
        // Set up the analyze button
        binding.analyzeButton.setOnClickListener(v -> {
            // TODO: Implement AI analysis
            Toast.makeText(this, "AI Analysis starting...", Toast.LENGTH_SHORT).show();
            // Navigate to results screen
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select an image first.", Toast.LENGTH_SHORT).show();
                return;
            }
//            navigateToResults();
        });
        
        // Initially hide analyze button until photos are selected
        binding.analyzeButton.setVisibility(View.GONE);
    }

    private File createTempFileFromUri(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload_", ".jpg", getCacheDir());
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
        StringBuilder sb = new StringBuilder();
        sb.append("🍽️ Dish: ").append(data.getTitle()).append("\n");
        sb.append("📂 Category: ").append(data.getCategory()).append("\n");
        sb.append("🔗 Source: ").append(data.getUrl()).append("\n\n");
        sb.append("🥬 Ingredients:\n");
        for (String ing : data.getIngredients()) {
            sb.append("• ").append(ing).append("\n");
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("AI Detected Recipe")
                .setMessage(sb.toString())
                .setPositiveButton("OK", null)
                .show();
    }



    private void uploadImageToServer(Uri imageUri) {
        Toast.makeText(this, "Uploading image...", Toast.LENGTH_SHORT).show();
        binding.analyzeButton.setEnabled(false);

        try {
            // Convert URI -> File
            File file = createTempFileFromUri(imageUri);

            RequestBody requestFile = RequestBody.create(
                    MediaType.parse("image/*"), file);

            MultipartBody.Part body = MultipartBody.Part.createFormData("image", file.getName(), requestFile);

            ApiClient.getInstance(this).getImageService().uploadImage(body)
                    .enqueue(new Callback<DetectResponse>() {
                        @Override
                        public void onResponse(Call<DetectResponse> call, Response<DetectResponse> response) {
                            binding.analyzeButton.setEnabled(true);
                            if (response.isSuccessful() && response.body() != null) {
                                DetectResponse data = response.body();
                                showResult(data);
                            } else {
                                Toast.makeText(UploadPhotosActivity.this, "Error: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<DetectResponse> call, Throwable t) {
                            binding.analyzeButton.setEnabled(true);
                            Toast.makeText(UploadPhotosActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });

        } catch (Exception e) {
            Toast.makeText(this, "Error preparing image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        // Display the selected image
                        binding.selectedImageView.setImageURI(imageUri);
                        binding.selectedImageView.setVisibility(View.VISIBLE);
                        binding.uploadInstructions.setText("Great! Photo uploaded successfully");
                        binding.analyzeButton.setVisibility(View.VISIBLE);
                        selectedImageUri = imageUri;
                        Toast.makeText(this, "Photo selected successfully!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        );
    }
    
    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openGallery();
                } else {
                    Toast.makeText(this, "Permission denied. Cannot access photos.", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }
    
    private void checkPermissionAndOpenGallery() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
            == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
    }
    
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }
    
    private void navigateToResults() {
        // TODO: Navigate to AI results screen
        Toast.makeText(this, "Analyzing ingredients... Results coming soon!", Toast.LENGTH_LONG).show();
        
        // For now, go back to main activity with tab bar
        finish(); // This will return to MainActivity with tab bar intact
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
