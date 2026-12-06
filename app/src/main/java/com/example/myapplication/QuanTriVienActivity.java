package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class QuanTriVienActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quan_tri_vien);

        ImageButton btnDangXuat = findViewById(R.id.nutdangxuat);
        btnDangXuat.setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        findViewById(R.id.nutquanlyhoclieu).setOnClickListener(v -> moDanhSachHocLieuQuanTri());
        findViewById(R.id.nutxemtatca).setOnClickListener(v -> moDanhSachHocLieuQuanTri());

        findViewById(R.id.nutthemhoclieu).setOnClickListener(v ->
                startActivity(new Intent(QuanTriVienActivity.this, ThemSuaHocLieuActivity.class))
        );

        findViewById(R.id.nutquanlysinhvien).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, QuanLySinhVienActivity.class);
            intent.putExtra("VAI_TRO", "QUAN_TRI");
            startActivity(intent);
        });

        findViewById(R.id.nutguithongbao).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, GuiThongBaoActivity.class);
            intent.putExtra("VAI_TRO", "QUAN_TRI");
            startActivity(intent);
        });
    }

    private void moDanhSachHocLieuQuanTri() {
        Intent intent = new Intent(QuanTriVienActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", "QUAN_TRI");
        startActivity(intent);
    }
}
