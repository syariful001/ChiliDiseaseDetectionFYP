package com.example.chilidiseasedetectionfyp;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    ImageView imageView;
    TextView tvDisease, tvTimestamp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);
        imageView = findViewById(R.id.resultImage);
        tvDisease = findViewById(R.id.resultDisease);
        tvTimestamp = findViewById(R.id.resultTimestamp);

        String imageUri = getIntent().getStringExtra("imageUri");
        String disease = getIntent().getStringExtra("disease");
        String timestamp = getIntent().getStringExtra("timestamp");

        if (imageUri != null) {
            imageView.setImageURI(Uri.parse(imageUri));
        }

        tvDisease.setText(disease != null ? disease : "Unknown");
        tvTimestamp.setText(timestamp != null ? timestamp : "");
    }
}
