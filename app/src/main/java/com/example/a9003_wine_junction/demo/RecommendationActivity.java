package com.example.a9003_wine_junction.demo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a9003_wine_junction.R;

public class RecommendationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recommendation);

        String wineName = getIntent().getStringExtra("RECOMMENDED_WINE_NAME");
        TextView tvWineName = findViewById(R.id.tv_recommended_wine);
        if (wineName != null) {
            tvWineName.setText(wineName);
        } else {
            tvWineName.setText("Unknown");
        }

        Button btnBack = findViewById(R.id.btn_back_to_result);
        btnBack.setOnClickListener(v -> finish());
    }
}
