package com.example.runningtracker;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etUser = findViewById(R.id.etUserRegister);
        EditText etPass = findViewById(R.id.etPassRegister);
        EditText etEmail = findViewById(R.id.etEmailRegister);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvBack = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String user = etUser.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Username và Mật khẩu!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                MyDatabaseHelper dbHelper = new MyDatabaseHelper(RegisterActivity.this);
                SQLiteDatabase db = dbHelper.getWritableDatabase();

                ContentValues values = new ContentValues();
                values.put("username", user);
                values.put("password", pass);
                values.put("email", email);

                // Chèn vào bảng User
                long result = db.insert("User", null, values);
                db.close();

                runOnUiThread(() -> {
                    if (result != -1) {
                        Toast.makeText(RegisterActivity.this, "Đăng ký thành công rồi! Đăng nhập đi mày.", Toast.LENGTH_LONG).show();
                        finish(); // Đóng màn hình đăng ký quay về login
                    } else {
                        Toast.makeText(RegisterActivity.this, "Tài khoản đã tồn tại hoặc lỗi dữ liệu!", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });

        tvBack.setOnClickListener(v -> finish());
    }
}