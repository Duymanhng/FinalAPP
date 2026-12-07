package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;

public class DangNhapActivity extends Activity {
    String vaitro = "SINH_VIEN";
    TextView tabsinhvien, tabquantri;
    EditText onhapemail, onhapmatkhau;
    TextView nutquenmatkhau, nutdangky;
    MaterialButton nutdangnhap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dang_nhap);

        tabsinhvien = findViewById(R.id.tabsinhvien);
        tabquantri = findViewById(R.id.tabquantri);
        onhapemail = findViewById(R.id.onhapemail);
        onhapmatkhau = findViewById(R.id.onhapmatkhau);
        nutquenmatkhau = findViewById(R.id.nutquenmatkhau);
        nutdangnhap = findViewById(R.id.nutdangnhap);
        nutdangky = findViewById(R.id.nutdangky);

        tabsinhvien.setOnClickListener(v -> capnhattab(true));
        tabquantri.setOnClickListener(v -> capnhattab(false));

        // DangNhapActivity -> MainActivity
        nutdangnhap.setOnClickListener(v -> {
            String email = onhapemail.getText().toString().trim();
            String matKhau = onhapmatkhau.getText().toString().trim();

            if (email.isEmpty()) {
                onhapemail.setError("Vui lòng nhập email");
                onhapemail.requestFocus();
                return;
            }
            if (matKhau.isEmpty()) {
                onhapmatkhau.setError("Vui lòng nhập mật khẩu");
                onhapmatkhau.requestFocus();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            String hoTen = prefs.getString("HO_TEN", "");
            prefs.edit()
                    .putString("VAI_TRO", vaitro)
                    .putString("EMAIL", email)
                    .apply();

            Intent intent = new Intent(DangNhapActivity.this, MainActivity.class);
            intent.putExtra("VAI_TRO", vaitro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // DangNhapActivity -> DangKyActivity
        nutdangky.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhapActivity.this, DangKyActivity.class);
            intent.putExtra("VAI_TRO", vaitro);
            startActivity(intent);
        });

        nutquenmatkhau.setOnClickListener(v ->
                Toast.makeText(this, "Chức năng quên mật khẩu", Toast.LENGTH_SHORT).show()
        );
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
