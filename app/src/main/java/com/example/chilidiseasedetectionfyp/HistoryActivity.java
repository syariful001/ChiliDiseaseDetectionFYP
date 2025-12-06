package com.example.chilidiseasedetectionfyp;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    HistoryAdapter adapter;
    ArrayList<HistoryModel> historyList;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.historyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db = new DatabaseHelper(this);
        historyList = new ArrayList<>();

        loadHistory();
    }

    private void loadHistory() {

        Cursor cursor = null;

        try {
            cursor = db.getHistory();

            if (cursor == null) {
                Toast.makeText(this, "History database unavailable.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (cursor.getCount() == 0) {
                Toast.makeText(this, "No detection history found.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check column existence safely
            int idxImage = cursor.getColumnIndex("image_path");
            int idxDisease = cursor.getColumnIndex("predicted_disease");
            int idxTimestamp = cursor.getColumnIndex("timestamp");

            if (idxImage == -1 || idxDisease == -1 || idxTimestamp == -1) {
                Toast.makeText(this, "History table is outdated. Reinstall the app.", Toast.LENGTH_LONG).show();
                return;
            }

            while (cursor.moveToNext()) {

                String image = cursor.getString(idxImage);
                String disease = cursor.getString(idxDisease);
                String timestamp = cursor.getString(idxTimestamp);

                // Prevent null crash
                if (image == null || image.trim().isEmpty()) {
                    image = "invalid";
                }

                historyList.add(new HistoryModel(image, disease, timestamp));
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error loading history: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
            return;

        } finally {
            if (cursor != null) cursor.close();
        }

        adapter = new HistoryAdapter(historyList, this);
        recyclerView.setAdapter(adapter);
    }
}
