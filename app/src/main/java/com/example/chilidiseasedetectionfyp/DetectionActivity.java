package com.example.chilidiseasedetectionfyp;

import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class DetectionActivity extends AppCompatActivity {

    ImageView imagePreview;
    TextView tvStatus;
    DatabaseHelper dbHelper;

    private final String[] diseases = {
            "Anthracnose", "Leaf Curl", "Leaf Spot", "Whitefly", "Healthy Leaf"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detection);

        imagePreview = findViewById(R.id.imagePreview);
        tvStatus = findViewById(R.id.tvStatus);
        dbHelper = new DatabaseHelper(this);

        Intent intent = getIntent();
        String imageUriString = intent.getStringExtra("imageUri");
        Bitmap bitmap = intent.getParcelableExtra("bitmap");

        // Show image (if gallery given, show directly; if bitmap, show)
        if (imageUriString != null) {
            Uri uri = Uri.parse(imageUriString);
            imagePreview.setImageURI(uri);
        } else if (bitmap != null) {
            imagePreview.setImageBitmap(bitmap);
        }

        tvStatus.setText("Analyzing image...");

        // Simulate detection delay (2 seconds)
        new Handler().postDelayed(() -> {
            String detectedDisease = getRandomDisease();
            String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(new Date());

            // Save/copy image to internal storage and get a stable Uri string
            String savedUriString = null;
            try {
                if (imageUriString != null) {
                    savedUriString = copyUriToInternalFile(Uri.parse(imageUriString), "img_" + timestamp + ".jpg");
                } else if (bitmap != null) {
                    savedUriString = saveBitmapToInternal(bitmap, "img_" + timestamp + ".jpg");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (savedUriString == null) {
                Toast.makeText(DetectionActivity.this, "Failed to save image", Toast.LENGTH_LONG).show();
                // still proceed but use fallback
                savedUriString = imageUriString != null ? imageUriString : "captured_image";
            }

            // Insert into SQLite history
            boolean ok = dbHelper.insertHistory(savedUriString, detectedDisease, timestamp);
            if (!ok) {
                Toast.makeText(DetectionActivity.this, "Failed to save detection history", Toast.LENGTH_SHORT).show();
            }

            // Start ResultActivity with image URI and disease info
            Intent resIntent = new Intent(DetectionActivity.this, ResultActivity.class);
            resIntent.putExtra("imageUri", savedUriString);
            resIntent.putExtra("disease", detectedDisease);
            resIntent.putExtra("timestamp", timestamp);
            startActivity(resIntent);

            // Finish DetectionActivity so back goes to Dashboard
            finish();

        }, 2000);
    }

    private String getRandomDisease() {
        return diseases[new Random().nextInt(diseases.length)];
    }

    // Save bitmap into internal files dir and return Uri string
    private String saveBitmapToInternal(Bitmap bitmap, String filename) throws Exception {
        File dir = new File(getFilesDir(), "images");
        if (!dir.exists()) dir.mkdirs();
        File file = new File(dir, filename);
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            out.flush();
        }
        return Uri.fromFile(file).toString(); // file://...
    }

    // Copy content Uri to internal file and return Uri string
    private String copyUriToInternalFile(Uri sourceUri, String filename) throws Exception {
        ContentResolver resolver = getContentResolver();
        InputStream in = resolver.openInputStream(sourceUri);
        if (in == null) return null;
        File dir = new File(getFilesDir(), "images");
        if (!dir.exists()) dir.mkdirs();
        File outFile = new File(dir, filename);
        try (FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.flush();
        } finally {
            in.close();
        }
        return Uri.fromFile(outFile).toString();
    }
}
