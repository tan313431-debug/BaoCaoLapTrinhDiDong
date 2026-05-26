package com.example.runningtracker;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.gms.location.*;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap mMap;
    private Button btnStart;
    private Button btnGoToHistory;
    private Button btnLogout;
    private TextView tvDistance;
    private TextView tvTimer;
    private TextView tvCurrentSpeed;

    private boolean isTracking = false;
    private List<LatLng> pathPoints = new ArrayList<>();
    private Polyline polyline;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private float totalDistanceMeters = 0f;
    private Location lastLocation = null;

    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private int secondsElapsed = 0;
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTracking) {
                secondsElapsed++;
                int mins = secondsElapsed / 60;
                int secs = secondsElapsed % 60;
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", mins, secs));
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnStart = findViewById(R.id.btnStart);
        btnGoToHistory = findViewById(R.id.btnGoToHistory);
        btnLogout = findViewById(R.id.btnLogout);
        tvDistance = findViewById(R.id.tvDistance);
        tvTimer = findViewById(R.id.tvTimer);
        tvCurrentSpeed = findViewById(R.id.tvCurrentSpeed);
        mapView = findViewById(R.id.mapView);

        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (!isTracking) return;
                for (Location location : locationResult.getLocations()) {
                    float speedKmh = location.getSpeed() * 3.6f;
                    tvCurrentSpeed.setText(String.format(Locale.getDefault(), "%.1f km/h", speedKmh));

                    LatLng userPos = new LatLng(location.getLatitude(), location.getLongitude());
                    updateLocationUI(userPos);

                    if (lastLocation != null) {
                        float distanceBetween = lastLocation.distanceTo(location);
                        if (distanceBetween > 1.0) {
                            totalDistanceMeters += distanceBetween;
                            float distanceKm = totalDistanceMeters / 1000f;
                            tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", distanceKm));
                        }
                    }
                    lastLocation = location;
                }
            }
        };

        btnStart.setOnClickListener(v -> toggleTracking());

        btnGoToHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // NÚT ĐĂNG XUẤT — hỏi xác nhận trước khi thoát
        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Đăng xuất")
                    .setMessage("Bạn có chắc muốn đăng xuất không?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void toggleTracking() {
        if (isTracking) {
            isTracking = false;
            btnStart.setText("BẮT ĐẦU CHẠY");
            btnStart.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#673AB7")));

            stopLocationUpdates();
            timerHandler.removeCallbacks(timerRunnable);
            tvCurrentSpeed.setText("0.0 km/h");

            float finalDistanceKm = totalDistanceMeters / 1000f;

            double speedKmh = 0.0;
            if (secondsElapsed > 0) {
                speedKmh = (finalDistanceKm / (secondsElapsed / 3600.0));
            }
            int calories = (int) (finalDistanceKm * 60);

            double startLat = pathPoints.size() > 0 ? pathPoints.get(0).latitude : 0.0;
            double startLng = pathPoints.size() > 0 ? pathPoints.get(0).longitude : 0.0;

            double finalSpeedKmh = speedKmh;
            new Thread(() -> {
                MyDatabaseHelper dbHelper = new MyDatabaseHelper(MainActivity.this);
                android.database.sqlite.SQLiteDatabase db = dbHelper.getWritableDatabase();

                ContentValues values = new ContentValues();
                values.put("userId", 1);
                values.put("timestamp", System.currentTimeMillis());
                values.put("distanceMeters", totalDistanceMeters);
                values.put("durationSeconds", secondsElapsed);
                values.put("calories", calories);
                values.put("speedKmH", finalSpeedKmh);
                values.put("startLatitude", startLat);
                values.put("startLongitude", startLng);

                long runId = db.insert("Run", null, values);

                if (runId != -1 && pathPoints.size() > 0) {
                    db.beginTransaction();
                    try {
                        for (LatLng latLng : pathPoints) {
                            ContentValues ptValues = new ContentValues();
                            ptValues.put("runId", (int) runId);
                            ptValues.put("latitude", latLng.latitude);
                            ptValues.put("longitude", latLng.longitude);
                            ptValues.put("timestamp", System.currentTimeMillis());
                            db.insert("TrackPoint", null, ptValues);
                        }
                        db.setTransactionSuccessful();
                    } finally {
                        db.endTransaction();
                    }
                }
                db.close();

                runOnUiThread(() -> {
                    if (runId != -1) {
                        Toast.makeText(MainActivity.this, "Đã lưu lượt chạy: " + String.format(Locale.getDefault(), "%.2f", finalDistanceKm) + " km!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Lỗi lưu dữ liệu!", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();

        } else {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
                return;
            }

            isTracking = true;
            btnStart.setText("KẾT THÚC CHẠY");
            btnStart.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E91E63")));

            pathPoints.clear();
            totalDistanceMeters = 0f;
            secondsElapsed = 0;
            tvDistance.setText("0.00 km");
            tvTimer.setText("00:00");
            tvCurrentSpeed.setText("0.0 km/h");
            lastLocation = null;
            if (mMap != null) mMap.clear();

            startLocationUpdates();
            timerHandler.postDelayed(timerRunnable, 1000);
        }
    }

    private void startLocationUpdates() {
        LocationRequest locationRequest = LocationRequest.create()
                .setInterval(2000)
                .setFastestInterval(1000)
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null && mMap != null) {
                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 16f));
                }
            });
        }
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    private void updateLocationUI(LatLng pos) {
        pathPoints.add(pos);
        if (polyline != null) polyline.remove();
        polyline = mMap.addPolyline(new PolylineOptions().addAll(pathPoints).color(Color.BLUE).width(12f));
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16f));
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
                }
            });
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (mMap != null && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
            }
        }
    }

    @Override protected void onResume() { super.onResume(); mapView.onResume(); }
    @Override protected void onPause() { super.onPause(); mapView.onPause(); }
    @Override protected void onDestroy() { super.onDestroy(); timerHandler.removeCallbacks(timerRunnable); mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
}