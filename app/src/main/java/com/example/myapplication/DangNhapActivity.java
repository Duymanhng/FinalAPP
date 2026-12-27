package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.ChuoiHocHelper;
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

            nutdangnhap.setEnabled(false);
            nutdangnhap.setText("Đang đồng bộ tài khoản...");

            DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                nutdangnhap.setEnabled(true);
                nutdangnhap.setText(R.string.login_button);

                String userId = DongBoFirebase.chuanHoaUserId(email);
                String hoTen;
                String vaiTroKetQua;
                String lop;
                String truong;

                if (tk != null) {
                    if (tk.getMatKhau() != null && !tk.getMatKhau().isEmpty() && !tk.getMatKhau().equals(matKhau)) {
                        onhapmatkhau.setError("Mật khẩu không chính xác");
                        onhapmatkhau.requestFocus();
                        return;
                    }
                    hoTen = tk.getHoTen() != null && !tk.getHoTen().isEmpty() ? tk.getHoTen() : email;
                    vaiTroKetQua = tk.getVaiTro() != null && !tk.getVaiTro().isEmpty() ? tk.getVaiTro() : "SINH_VIEN";
                    lop = tk.getLop() != null ? tk.getLop() : "";
                    truong = tk.getTruong() != null ? tk.getTruong() : "";

                    // Kiểm tra vai trò chặt chẽ: accountRole phải khớp tab đang chọn (vaitro)
                    if (!vaiTroKetQua.equalsIgnoreCase(vaitro)) {
                        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                        prefs.edit()
                                .remove("USER_ID")
                                .remove("VAI_TRO")
                                .remove("EMAIL")
                                .remove("HO_TEN")
                                .remove("KHOA_HOC")
                                .remove("CHUYEN_NGANH")
                                .apply();

                        String tenTab = "QUAN_TRI".equalsIgnoreCase(vaitro) ? "Quản trị viên" : "Sinh viên";
                        String tenRoleTk = "QUAN_TRI".equalsIgnoreCase(vaiTroKetQua) ? "Quản trị viên" : "Sinh viên";
                        String reason = "Tài khoản thuộc vai trò " + tenRoleTk + ", không thể đăng nhập bằng tab " + tenTab + ".";

                        Toast.makeText(DangNhapActivity.this, reason, Toast.LENGTH_LONG).show();
                        onhapemail.setError("Vai trò tài khoản (" + tenRoleTk + ") không khớp với tab đang chọn (" + tenTab + ")");
                        onhapemail.requestFocus();
                        return;
                    }
                } else {
                    SharedPreferences oldPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                    hoTen = oldPrefs.getString("HO_TEN", "");
                    if (hoTen.trim().isEmpty()) hoTen = email;
                    vaiTroKetQua = vaitro;
                    lop = "";
                    truong = "";
                    TaiKhoan moi = new TaiKhoan(userId, hoTen, email, matKhau, vaiTroKetQua, lop, truong);
                    DatabaseHelper.getInstance(this).luuTaiKhoan(moi);
                    DongBoFirebase.dayTaiKhoanLenMay(this, moi);
                }

                SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                prefs.edit()
                        .putString("USER_ID", userId)
                        .putString("VAI_TRO", vaiTroKetQua)
                        .putString("EMAIL", email)
                        .putString("HO_TEN", hoTen)
                        .putString("KHOA_HOC", lop)
                        .putString("CHUYEN_NGANH", truong)
                        .apply();

                ChuoiHocHelper.ghiNhanDangNhap(this);

                Intent intent = new Intent(DangNhapActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTroKetQua);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }));
        });

        nutdangky.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhapActivity.this, DangKyActivity.class);
            intent.putExtra("VAI_TRO", vaitro);
            startActivity(intent);
        });

        nutquenmatkhau.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhapActivity.this, QuenMatKhauActivity.class);
            String emailHienTai = onhapemail.getText().toString().trim();
            if (!emailHienTai.isEmpty()) {
                intent.putExtra("EMAIL", emailHienTai);
            }
            startActivity(intent);
        });
    }

    private void capnhattab(boolean chonSinhVien) {
        vaitro = chonSinhVien ? "SINH_VIEN" : "QUAN_TRI";
        if (onhapemail != null) onhapemail.setError(null);
        if (onhapmatkhau != null) onhapmatkhau.setError(null);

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
