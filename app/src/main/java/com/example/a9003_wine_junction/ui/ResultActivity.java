package com.example.a9003_wine_junction.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.a9003_wine_junction.R;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        Button backButton = findViewById(R.id.btn_back_home);
        TextView ocrTextView = findViewById(R.id.tv_ocr_result);

        String rawText = getIntent().getStringExtra("RAW_OCR_TEXT");

        if (rawText != null && !rawText.isEmpty()) {
            ocrTextView.setText(rawText);
        } else {
            ocrTextView.setText("No OCR result available");
        }

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
