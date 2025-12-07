package com.foodsuggestionai.app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.api.ApiResponse;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText inputEmail;
    private Button btnSendResetLink;
    private TextView txtGoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);

        // Setup action bar with back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Forgot Password");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Set padding cho edge-to-edge

        initViews();
        setEvents();
    }

    private void initViews() {
        inputEmail = findViewById(R.id.inputEmail);
        btnSendResetLink = findViewById(R.id.btnSendResetLink);
        txtGoLogin = findViewById(R.id.txtGoLogin);
    }

    private void setEvents() {
        btnSendResetLink.setOnClickListener(v -> sendResetLink());
        txtGoLogin.setOnClickListener(v -> finish()); // quay về login
    }

    private void sendResetLink() {
        String email = inputEmail.getText().toString().trim();

        if (email.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập email!", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiClient.getInstance(this).forgotPassword(email, new ApiClient.ApiCallback<ApiResponse>() {
            @Override
            public void onSuccess(ApiResponse result) {
                Toast.makeText(ForgotPasswordActivity.this, "✅ " + result.getMessage(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ForgotPasswordActivity.this, "❌ " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
