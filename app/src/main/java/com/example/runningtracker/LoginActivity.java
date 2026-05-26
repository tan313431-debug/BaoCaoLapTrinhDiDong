package com.example.runningtracker;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private Button btnHelpLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etUser = findViewById(R.id.etUserLogin);
        EditText etPass = findViewById(R.id.etPassLogin);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvReg = findViewById(R.id.tvGoToRegister);
        btnHelpLogin = findViewById(R.id.btnHelpLogin);


        btnLogin.setOnClickListener(v -> {
            String user = etUser.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Nhập đầy đủ thông tin !", Toast.LENGTH_SHORT).show();
                return;
            }


            new Thread(() -> {
                MyDatabaseHelper dbHelper = new MyDatabaseHelper(LoginActivity.this);
                SQLiteDatabase db = dbHelper.getReadableDatabase();


                String sql = "SELECT * FROM User WHERE username = ? AND password = ?";
                Cursor cursor = db.rawQuery(sql, new String[]{user, pass});

                boolean isLoginSuccess = cursor.moveToFirst();
                cursor.close();
                db.close();

                // Quay lại luồng giao diện chính để hiển thị thông báo
                runOnUiThread(() -> {
                    if (isLoginSuccess) {
                        Toast.makeText(LoginActivity.this, "Đăng nhập bằng SQLite Assets !", Toast.LENGTH_SHORT).show();

                        // Chuyển sang màn hình chính bản đồ
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Sai tên hoặc mật khẩu !", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });


        tvReg.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            startActivity(intent);
        });


        btnHelpLogin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ContactActivity.class);
            startActivity(intent);
        });
    }
}