package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.util.ChuoiHocHelper;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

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

        nutdangnhap.setOnClickListener(v -> xuLyDangNhap());

        nutdangky.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhapActivity.this, DangKyActivity.class);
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

    private void xuLyDangNhap() {
        String email = onhapemail.getText().toString().trim();
        String matKhau = onhapmatkhau.getText().toString();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onhapemail.setError("Vui lòng nhập email hợp lệ");
            onhapemail.requestFocus();
            return;
        }
        if (matKhau.isEmpty()) {
            onhapmatkhau.setError("Vui lòng nhập mật khẩu");
            onhapmatkhau.requestFocus();
            return;
        }

        nutdangnhap.setEnabled(false);
        nutdangnhap.setText("Đang xác thực...");

        FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, matKhau)
                .addOnCompleteListener(this, authTask -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (!authTask.isSuccessful()) {
                        nutdangnhap.setEnabled(true);
                        nutdangnhap.setText(R.string.login_button);
                        onhapmatkhau.setError("Email hoặc mật khẩu không chính xác");
                        onhapmatkhau.requestFocus();
                        return;
                    }

                    nutdangnhap.setText("Đang đồng bộ hồ sơ...");
                    DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        nutdangnhap.setEnabled(true);
                        nutdangnhap.setText(R.string.login_button);

                        if (tk == null || tk.getDaXoa() != 0) {
                            FirebaseAuth.getInstance().signOut();
                            Toast.makeText(
                                    DangNhapActivity.this,
                                    "Tài khoản chưa có hồ sơ hoặc đã bị khóa trên hệ thống.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        String vaiTroGoc = tk.getVaiTro() != null ? tk.getVaiTro().trim() : "";
                        String vaiTroKetQua = com.example.myapplication.util.DieuHuongManHinh.laVaiTroQuanTri(vaiTroGoc)
                                ? "QUAN_TRI"
                                : (vaiTroGoc.isEmpty() ? "SINH_VIEN" : vaiTroGoc);

                        if (!vaiTroKetQua.equalsIgnoreCase(vaitro)) {
                            FirebaseAuth.getInstance().signOut();
                            String tenTab = "QUAN_TRI".equalsIgnoreCase(vaitro) ? "Quản trị viên" : "Sinh viên";
                            String tenRoleTk = "QUAN_TRI".equalsIgnoreCase(vaiTroKetQua) ? "Quản trị viên" : "Sinh viên";
                            String reason = "Tài khoản thuộc vai trò " + tenRoleTk + ", không thể đăng nhập bằng tab " + tenTab + ".";
                            Toast.makeText(DangNhapActivity.this, reason, Toast.LENGTH_LONG).show();
                            onhapemail.setError(reason);
                            onhapemail.requestFocus();
                            return;
                        }

                        String userId = DongBoFirebase.chuanHoaUserId(email);
                        String hoTen = tk.getHoTen() != null && !tk.getHoTen().isEmpty() ? tk.getHoTen() : email;
                        String lop = tk.getLop() != null ? tk.getLop() : "";
                        String truong = tk.getTruong() != null ? tk.getTruong() : "";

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

                        Class<?> dich = "QUAN_TRI".equalsIgnoreCase(vaiTroKetQua)
                                ? QuanTriVienActivity.class
                                : MainActivity.class;
                        Intent intent = new Intent(DangNhapActivity.this, dich);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    }));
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
