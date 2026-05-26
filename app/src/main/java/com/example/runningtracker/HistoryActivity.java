package com.example.runningtracker;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.runningtracker.adapter.RunAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private TextView tvTotalDistance, tvTotalDuration, tvAvgDistance, tvAvgSpeed, tvTotalCalories;
    private RecyclerView recyclerViewRuns;
    private RunAdapter runAdapter;
    private List<Run> runList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        // NÚT QUAY LẠI
        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tvTotalDistance = findViewById(R.id.tvTotalDistance);
        tvTotalDuration = findViewById(R.id.tvTotalDuration);
        tvAvgDistance = findViewById(R.id.tvAvgDistance);
        tvAvgSpeed = findViewById(R.id.tvAvgSpeed);
        tvTotalCalories = findViewById(R.id.tvTotalCalories);

        recyclerViewRuns = findViewById(R.id.recyclerViewRuns);
        recyclerViewRuns.setLayoutManager(new LinearLayoutManager(this));
        runAdapter = new RunAdapter(this, runList);
        recyclerViewRuns.setAdapter(runAdapter);

        loadHistoryData();
    }

    private void loadHistoryData() {
        new Thread(() -> {
            MyDatabaseHelper dbHelper = new MyDatabaseHelper(HistoryActivity.this);
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            Cursor cursor = db.rawQuery("SELECT * FROM Run ORDER BY id DESC", null);

            if (cursor == null || cursor.getCount() == 0) {
                if (cursor != null) cursor.close();
                db.close();
                return;
            }

            float totalMeters = 0;
            int totalSeconds = 0;
            int totalCalories = 0;
            List<Run> loadedRuns = new ArrayList<>();

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                int userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId"));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow("timestamp"));
                float distanceMeters = cursor.getFloat(cursor.getColumnIndexOrThrow("distanceMeters"));
                int durationSeconds = cursor.getInt(cursor.getColumnIndexOrThrow("durationSeconds"));
                int calories = cursor.getInt(cursor.getColumnIndexOrThrow("calories"));
                double speedKmH = cursor.getDouble(cursor.getColumnIndexOrThrow("speedKmH"));
                double startLat = cursor.getDouble(cursor.getColumnIndexOrThrow("startLatitude"));
                double startLng = cursor.getDouble(cursor.getColumnIndexOrThrow("startLongitude"));

                totalMeters += distanceMeters;
                totalSeconds += durationSeconds;
                totalCalories += calories;

                loadedRuns.add(new Run(id, userId, timestamp, distanceMeters, durationSeconds, calories, speedKmH, startLat, startLng));
            }
            cursor.close();
            db.close();

            int count = loadedRuns.size();
            float finalTotalKm = totalMeters / 1000f;
            float avgDistanceKm = count > 0 ? finalTotalKm / count : 0;

            int totalHours = totalSeconds / 3600;
            int totalMins = (totalSeconds % 3600) / 60;
            int totalSecs = totalSeconds % 60;
            String formattedTotalTime = String.format(Locale.getDefault(), "%02d:%02d:%02d", totalHours, totalMins, totalSecs);

            float avgSpeedKmh = totalSeconds > 0 ? (finalTotalKm / (totalSeconds / 3600f)) : 0f;

            final int finalTotalCalories = totalCalories;
            final float finalAvgSpeed = avgSpeedKmh;
            final float finalAvgDistance = avgDistanceKm;

            runOnUiThread(() -> {
                tvTotalDistance.setText(String.format(Locale.getDefault(), "%.2f km", finalTotalKm));
                tvTotalDuration.setText(formattedTotalTime);
                tvAvgDistance.setText(String.format(Locale.getDefault(), "%.2f km", finalAvgDistance));
                tvAvgSpeed.setText(String.format(Locale.getDefault(), "%.1f km/h", finalAvgSpeed));
                tvTotalCalories.setText(finalTotalCalories + " kcal");

                runList.clear();
                runList.addAll(loadedRuns);
                runAdapter.notifyDataSetChanged();
            });
        }).start();
    }
}