package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.google.android.material.button.MaterialButton;

public class DangKyActivity extends Activity {
    String vaitro = "SINH_VIEN";
    ImageButton nutquaylai;
    TextView tabsinhvien, tabquantri, nutdangnhap;
    EditText onhaphovaten, onhapmatkhau, onhapemail, onhapxacnhanmatkhau;
    CheckBox hopdongydieukhoan;
    MaterialButton nutdangky;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dang_ky);

        nutquaylai = findViewById(R.id.nutquaylai);
        tabsinhvien = findViewById(R.id.tabsinhvien);
        tabquantri = findViewById(R.id.tabquantri);
        onhaphovaten = findViewById(R.id.onhaphovaten);
        onhapemail = findViewById(R.id.onhapemail);
        onhapmatkhau = findViewById(R.id.onhapmatkhau);
        onhapxacnhanmatkhau = findViewById(R.id.onhapxacnhanmatkhau);
        hopdongydieukhoan = findViewById(R.id.hopdongydieukhoan);
        nutdangky = findViewById(R.id.nutdangky);
        nutdangnhap = findViewById(R.id.nutdangnhap);

        String vaitrochuyensang = getIntent().getStringExtra("VAI_TRO");
        capnhattab(!"QUAN_TRI".equals(vaitrochuyensang));

        tabsinhvien.setOnClickListener(v -> capnhattab(true));
        tabquantri.setOnClickListener(v -> capnhattab(false));
        nutquaylai.setOnClickListener(v -> finish());

        nutdangnhap.setOnClickListener(v -> {
            Intent intent = new Intent(DangKyActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        nutdangky.setOnClickListener(v -> {
            String hoTen = onhaphovaten.getText().toString().trim();
            String email = onhapemail.getText().toString().trim();
            String matKhau = onhapmatkhau.getText().toString();
            String xacNhan = onhapxacnhanmatkhau.getText().toString();

            if (hoTen.isEmpty()) {
                onhaphovaten.setError("Vui lòng nhập họ và tên");
                onhaphovaten.requestFocus();
                return;
            }
            if (email.isEmpty()) {
                onhapemail.setError("Vui lòng nhập email");
                onhapemail.requestFocus();
                return;
            }
            if (matKhau.length() < 6) {
                onhapmatkhau.setError("Mật khẩu tối thiểu 6 ký tự");
                onhapmatkhau.requestFocus();
                return;
            }
            if (!xacNhan.equals(matKhau)) {
                onhapxacnhanmatkhau.setError("Mật khẩu xác nhận không khớp");
                onhapxacnhanmatkhau.requestFocus();
                return;
            }
            if (!hopdongydieukhoan.isChecked()) {
                Toast.makeText(this, "Vui lòng đồng ý với điều khoản sử dụng", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = DongBoFirebase.chuanHoaUserId(email);
            TaiKhoan tk = new TaiKhoan(userId, hoTen, email, matKhau, vaitro, "K74 - Chính quy", "Công nghệ thông tin");
            DatabaseHelper.getInstance(this).luuTaiKhoan(tk);
            DongBoFirebase.dayTaiKhoanLenMay(this, tk);

            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("VAI_TRO", vaitro)
                    .putString("HO_TEN", hoTen)
                    .putString("EMAIL", email)
                    .putString("KHOA_HOC", tk.getLop())
                    .putString("CHUYEN_NGANH", tk.getTruong())
                    .apply();

            Intent intent = new Intent(DangKyActivity.this, MainActivity.class);
            intent.putExtra("VAI_TRO", vaitro);
            intent.putExtra("HO_TEN", hoTen);
            intent.putExtra("EMAIL", email);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void capnhattab(boolean chonSinhVien) {
        vaitro = chonSinhVien ? "SINH_VIEN" : "QUAN_TRI";
        TextView selected = chonSinhVien ? tabsinhvien : tabquantri;
        TextView unselected = chonSinhVien ? tabquantri : tabsinhvien;

        selected.setBackgroundResource(R.drawable.bg_rounded_12);
        selected.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.bg_card));
        selected.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        unselected.setBackground(null);
        unselected.setBackgroundTintList(null);
        unselected.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
    }
}
