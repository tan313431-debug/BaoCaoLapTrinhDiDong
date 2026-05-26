package com.example.runningtracker;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import java.util.ArrayList;
import java.util.List;

public class MapDetailActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private int runId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map_detail);

        // Nhận RUN_ID được truyền sang từ RunAdapter khi click vào item
        runId = getIntent().getIntExtra("RUN_ID", -1);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        if (runId == -1) {
            Toast.makeText(this, "Không tìm thấy thông tin lượt chạy!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tạo Thread chạy ngầm kéo toàn bộ dữ liệu tọa độ chi tiết từ DB ra
        new Thread(() -> {
            MyDatabaseHelper dbHelper = new MyDatabaseHelper(MapDetailActivity.this);
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            List<LatLng> points = new ArrayList<>();

            // Truy vấn lọc theo runId để lấy đúng lộ trình của lượt chạy này
            Cursor cursor = db.rawQuery("SELECT latitude, longitude FROM TrackPoint WHERE runId = ? ORDER BY timestamp ASC", new String[]{String.valueOf(runId)});
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    double lat = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude"));
                    double lng = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude"));
                    points.add(new LatLng(lat, lng));
                }
                cursor.close();
            }
            db.close();

            // Đẩy dữ liệu tọa độ về Main Thread (UI Thread) để tiến hành vẽ lên Google Map
            runOnUiThread(() -> {
                if (!points.isEmpty()) {
                    // Cấu hình đường vẽ lộ trình màu xanh dương
                    PolylineOptions polylineOptions = new PolylineOptions()
                            .color(Color.BLUE)
                            .width(12f);
                    polylineOptions.addAll(points);
                    mMap.addPolyline(polylineOptions);

                    // Tạo Ghim đánh dấu mốc Điểm bắt đầu và Điểm kết thúc lộ trình
                    LatLng startPoint = points.get(0);
                    LatLng endPoint = points.get(points.size() - 1);
                    mMap.addMarker(new MarkerOptions().position(startPoint).title("Điểm xuất phát"));
                    mMap.addMarker(new MarkerOptions().position(endPoint).title("Điểm kết thúc"));


                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startPoint, 16f));
                } else {
                    Toast.makeText(MapDetailActivity.this, "Lượt chạy này không có dữ liệu lộ trình chi tiết!", Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }
}