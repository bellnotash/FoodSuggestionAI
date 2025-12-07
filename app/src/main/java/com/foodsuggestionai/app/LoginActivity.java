package com.foodsuggestionai.app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.foodsuggestionai.app.api.ApiClient;
import com.foodsuggestionai.app.api.LoginResponse;

public class LoginActivity extends AppCompatActivity {

    private EditText inputEmail, inputPassword;
    private Button btnLogin;
    private CheckBox checkboxRememberMe;
    private TextView txtGoRegister, txtForgotPassword;
    private ProgressBar progressBar;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        if (ApiClient.getInstance(this).isUserLoggedIn()) {
            // User is already logged in, go directly to MainActivity
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        initViews();
        loadSavedCredentials();
        setEvents();
    }

    private void initViews() {
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        btnLogin = findViewById(R.id.btnLogin);
        checkboxRememberMe = findViewById(R.id.checkboxRememberMe);
        txtGoRegister = findViewById(R.id.txtGoRegister);
        txtForgotPassword = findViewById(R.id.txtForgotPassword);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setEvents() {

        // ➤ Login
        btnLogin.setOnClickListener(v -> doLogin());

        // ➤ Navigate Register
        txtGoRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        // ➤ Navigate Forgot Password
        txtForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });
    }

    private void doLogin() {
        String email = inputEmail.getText().toString().trim();
        String pass = inputPassword.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please enter email and password!", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        ApiClient.getInstance(this).login(email, pass, new ApiClient.ApiCallback<LoginResponse>() {
            @Override
            public void onSuccess(LoginResponse result) {

                btnLogin.setEnabled(true);

                // Save credentials if remember me is checked
                if (checkboxRememberMe.isChecked()) {
                    saveCredentials(email, pass);
                } else {
                    clearCredentials();
                }

                Toast.makeText(LoginActivity.this,
                        "Welcome " + result.getUser().getFullName(),
                        Toast.LENGTH_SHORT).show();

                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();
            }

            @Override
            public void onError(String error) {

                btnLogin.setEnabled(true);

                Toast.makeText(LoginActivity.this,
                        "Login failed: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadSavedCredentials() {
        String savedEmail = sharedPreferences.getString("email", "");
        String savedPassword = sharedPreferences.getString("password", "");
        boolean rememberMe = sharedPreferences.getBoolean("rememberMe", false);

        if (rememberMe && !savedEmail.isEmpty()) {
            inputEmail.setText(savedEmail);
            inputPassword.setText(savedPassword);
            checkboxRememberMe.setChecked(true);
        }
    }

    private void saveCredentials(String email, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("email", email);
        editor.putString("password", password);
        editor.putBoolean("rememberMe", true);
        editor.apply();
    }

    private void clearCredentials() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove("email");
        editor.remove("password");
        editor.putBoolean("rememberMe", false);
        editor.apply();
    }
}
