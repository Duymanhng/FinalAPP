package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

public class ChonDangNhapActivity extends Activity {
    MaterialButton nutfacebook, nutgoogle, nutemail;
    TextView nuttataydangky;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSharedPreferences("USER_PREFS", MODE_PRIVATE)
                .edit()
                .putBoolean("onboarding_completed", true)
                .apply();
        setContentView(R.layout.chon_dang_nhap);

        nutfacebook = findViewById(R.id.nutfacebook);
        nutgoogle = findViewById(R.id.nutgoogle);
        nutemail = findViewById(R.id.nutemail);
        nuttataydangky = findViewById(R.id.nuttataydangky);

        nutemail.setOnClickListener(v -> {
            Intent intent = new Intent(ChonDangNhapActivity.this, DangNhapActivity.class);
            startActivity(intent);
        });

        nuttataydangky.setOnClickListener(v -> {
            Intent intent = new Intent(ChonDangNhapActivity.this, DangKyActivity.class);
            startActivity(intent);
        });

        nutfacebook.setOnClickListener(v -> {
            // TODO: Kết nối SDK Facebook OAuth thực tế khi sẵn sàng
            Toast.makeText(this, "Đăng nhập Facebook đang được hoàn thiện, vui lòng dùng Email", Toast.LENGTH_SHORT).show();
        });

        nutgoogle.setOnClickListener(v -> {
            // TODO: Kết nối SDK Google Sign-In thực tế khi sẵn sàng
            Toast.makeText(this, "Đăng nhập Google đang được hoàn thiện, vui lòng dùng Email", Toast.LENGTH_SHORT).show();
        });
    }
}
