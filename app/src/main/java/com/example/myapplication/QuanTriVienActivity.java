package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;

public class QuanTriVienActivity extends AppCompatActivity {

    private String vaiTro = "QUAN_TRI";
    private String email = "";
    private String hoTen = "";
    private DatabaseHelper db;
    private TextView tvSoHocLieu;
    private TextView tvSoSinhVien;
    private TextView tvSoLuotDoc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quan_tri_vien);
        db = DatabaseHelper.getInstance(this);
        tvSoHocLieu = findViewById(R.id.sohoclieu);
        tvSoSinhVien = findViewById(R.id.sosinhvien);
        tvSoLuotDoc = findViewById(R.id.soluotdoc);

        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTro = extraVaiTro.trim();
        } else {
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            vaiTro = prefs.getString("VAI_TRO", "SINH_VIEN");
        }

        if (!"QUAN_TRI".equalsIgnoreCase(vaiTro)) {
            Toast.makeText(this, "Truy cập bị từ chối: Yêu cầu quyền Quản trị viên.", Toast.LENGTH_LONG).show();
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit().clear().apply();
            Intent intent = new Intent(QuanTriVienActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        String extraEmail = getIntent().getStringExtra("EMAIL");
        if (extraEmail != null) {
            email = extraEmail.trim();
        }
        String extraHoTen = getIntent().getStringExtra("HO_TEN");
        if (extraHoTen != null) {
            hoTen = extraHoTen.trim();
        }

        ImageButton btnDangXuat = findViewById(R.id.nutdangxuat);
        btnDangXuat.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit()
                    .remove("VAI_TRO")
                    .remove("EMAIL")
                    .remove("HO_TEN")
                    .remove("USER_ID")
                    .remove("KHOA_HOC")
                    .remove("CHUYEN_NGANH")
                    .apply();
            Intent intent = new Intent(QuanTriVienActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        ImageButton btnMoHocVien = findViewById(R.id.nutmohocvien);
        if (btnMoHocVien != null) {
            btnMoHocVien.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("MO_TU_ADMIN", true);
                startActivity(intent);
            });
        }

        findViewById(R.id.nutquanlyhoclieu).setOnClickListener(v -> moDanhSachHocLieuQuanTri());
        findViewById(R.id.nutxemtatca).setOnClickListener(v -> moDanhSachHocLieuQuanTri());

        findViewById(R.id.nutthemhoclieu).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, ThemSuaHocLieuActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutquanlysinhvien).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, QuanLySinhVienActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutguithongbao).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, GuiThongBaoActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        android.view.View btnXemGiaoDienUser = findViewById(R.id.nutxemgiaodienuser);
        if (btnXemGiaoDienUser != null) {
            btnXemGiaoDienUser.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("CHE_DO_XEM_USER", true);
                startActivity(intent);
            });
        }

        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    private void dongBoSoLieuTuFirebase() {
        DongBoFirebase.dongBoDuLieuQuanTriVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                capNhatSoLieu();
            }
        }));
    }

    private void capNhatSoLieu() {
        if (db == null) return;
        if (tvSoHocLieu != null) {
            tvSoHocLieu.setText(String.valueOf(db.layTatCaHocLieu().size()));
        }
        if (tvSoSinhVien != null) {
            tvSoSinhVien.setText(String.valueOf(db.demSoSinhVien()));
        }
        if (tvSoLuotDoc != null) {
            tvSoLuotDoc.setText(String.valueOf(db.demLuotDocTuan()));
        }
    }

    private void moDanhSachHocLieuQuanTri() {
        Intent intent = new Intent(QuanTriVienActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        startActivity(intent);
    }
}
