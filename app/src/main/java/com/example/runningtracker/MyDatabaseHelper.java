package com.example.runningtracker;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class MyDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Running.db";
    // Tăng version lên 3 hoặc cao hơn số hiện tại của mày để SQLite tự động dọn dẹp cấu trúc cũ
    private static final int DATABASE_VERSION = 3;

    public MyDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Bảng User
        db.execSQL("CREATE TABLE IF NOT EXISTS User (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL, " +
                "email TEXT)");

        // Bảng Run lưu thông tin tóm tắt tổng quan
        db.execSQL("CREATE TABLE IF NOT EXISTS Run (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "userId INTEGER, " +
                "timestamp INTEGER, " +
                "distanceMeters REAL, " +
                "durationSeconds INTEGER, " +
                "calories INTEGER, " +
                "speedKmH REAL, " +
                "startLatitude REAL, " +
                "startLongitude REAL)");

        // Bảng TrackPoint lưu toàn bộ các vết chấm tọa độ khi di chuyển để vẽ lại map
        db.execSQL("CREATE TABLE IF NOT EXISTS TrackPoint (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "runId INTEGER, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "timestamp INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS User");
        db.execSQL("DROP TABLE IF EXISTS Run");
        db.execSQL("DROP TABLE IF EXISTS TrackPoint");
        onCreate(db);
    }
}