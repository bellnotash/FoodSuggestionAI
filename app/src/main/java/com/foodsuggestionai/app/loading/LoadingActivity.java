package com.foodsuggestionai.app.loading;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.foodsuggestionai.app.LoginActivity;
import com.foodsuggestionai.app.MainActivity;
import com.foodsuggestionai.app.R;

public class LoadingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loading);

        // Giả lập loading 2 giây
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(LoadingActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Không quay lại màn hình loading
        }, 2000);
    }
}
