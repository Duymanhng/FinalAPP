package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.ChuoiHocHelper;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class DangKyActivity extends Activity {
    String vaitro = "SINH_VIEN";
    ImageButton nutquaylai;
    TextView tabsinhvien, tabquantri, nutdangnhap, nutxemdieukhoan;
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
        nutxemdieukhoan = findViewById(R.id.nutxemdieukhoan);
        nutdangky = findViewById(R.id.nutdangky);
        nutdangnhap = findViewById(R.id.nutdangnhap);

        nutxemdieukhoan.setPaintFlags(nutxemdieukhoan.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        nutxemdieukhoan.setOnClickListener(v -> moPdfDieuKhoan());

        // Chặn leo thang quyền: tự đăng ký luôn là Sinh viên
        if (tabquantri != null) {
            tabquantri.setEnabled(false);
            tabquantri.setVisibility(View.GONE);
        }
        capnhattab(true);

        tabsinhvien.setOnClickListener(v -> capnhattab(true));
        nutquaylai.setOnClickListener(v -> finish());

        nutdangnhap.setOnClickListener(v -> {
            Intent intent = new Intent(DangKyActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        nutdangky.setOnClickListener(v -> xuLyDangKy());
    }

    private void xuLyDangKy() {
        String hoTen = onhaphovaten.getText().toString().trim();
        String email = onhapemail.getText().toString().trim();
        String matKhau = onhapmatkhau.getText().toString();
        String xacNhan = onhapxacnhanmatkhau.getText().toString();

        if (hoTen.isEmpty()) {
            onhaphovaten.setError("Vui lòng nhập họ và tên");
            onhaphovaten.requestFocus();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onhapemail.setError("Vui lòng nhập email hợp lệ");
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
            hopdongydieukhoan.requestFocus();
            Toast.makeText(this, "Vui lòng tích chọn đồng ý với Điều khoản sử dụng trước khi tạo tài khoản", Toast.LENGTH_LONG).show();
            return;
        }

        nutdangky.setEnabled(false);
        nutdangky.setText("Đang kiểm tra tài khoản...");

        DongBoFirebase.taiTaiKhoanTuMayChu(this, email, existing -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            if (existing != null && existing.getDaXoa() == 0) {
                nutdangky.setEnabled(true);
                nutdangky.setText(R.string.register_button);
                onhapemail.setError("Email này đã được đăng ký");
                onhapemail.requestFocus();
                return;
            }

            nutdangky.setText("Đang tạo tài khoản...");
            FirebaseAuth.getInstance()
                    .createUserWithEmailAndPassword(email, matKhau)
                    .addOnCompleteListener(this, task -> {
                        if (isFinishing() || isDestroyed()) return;
                        if (!task.isSuccessful()) {
                            nutdangky.setEnabled(true);
                            nutdangky.setText(R.string.register_button);
                            Exception ex = task.getException();
                            if (ex instanceof FirebaseAuthUserCollisionException) {
                                onhapemail.setError("Email này đã tồn tại trên hệ thống");
                                onhapemail.requestFocus();
                            } else {
                                Toast.makeText(
                                        this,
                                        "Đăng ký thất bại: " + (ex != null ? ex.getMessage() : "Lỗi không xác định"),
                                        Toast.LENGTH_LONG
                                ).show();
                            }
                            return;
                        }

                        String userId = DongBoFirebase.chuanHoaUserId(email);
                        TaiKhoan tk = new TaiKhoan(userId, hoTen, email, "", "SINH_VIEN", "", "");
                        DatabaseHelper.getInstance(this).luuTaiKhoan(tk);
                        DongBoFirebase.dayTaiKhoanLenMay(this, tk);

                        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                        prefs.edit()
                                .putString("USER_ID", userId)
                                .putString("VAI_TRO", "SINH_VIEN")
                                .putString("HO_TEN", hoTen)
                                .putString("EMAIL", email)
                                .putString("KHOA_HOC", "")
                                .putString("CHUYEN_NGANH", "")
                                .apply();

                        ChuoiHocHelper.ghiNhanDangNhap(this);

                        Intent intent = new Intent(DangKyActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    });
        }));
    }

    private void capnhattab(boolean chonSinhVien) {
        vaitro = "SINH_VIEN";
        tabsinhvien.setBackgroundResource(R.drawable.bg_rounded_12);
        tabsinhvien.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.bg_card));
        tabsinhvien.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
    }

    private void moPdfDieuKhoan() {
        File pdfFile = new File(getCacheDir(), "dieu_khoan_su_dung.pdf");
        try (InputStream is = getAssets().open("dieu_khoan_su_dung.pdf");
             FileOutputStream fos = new FileOutputStream(pdfFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            fos.flush();
        } catch (IOException e) {
            Toast.makeText(this, "Không thể tải tệp Điều khoản sử dụng", Toast.LENGTH_SHORT).show();
            return;
        }

        Uri pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(pdfUri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);

        if (intent.resolveActivity(getPackageManager()) != null) {
            try {
                startActivity(Intent.createChooser(intent, "Mở Điều khoản sử dụng"));
            } catch (ActivityNotFoundException e) {
                hienThiThongBaoThieuAppPdf();
            }
        } else {
            hienThiThongBaoThieuAppPdf();
        }
    }

    private void hienThiThongBaoThieuAppPdf() {
        new AlertDialog.Builder(this)
                .setTitle("Chưa có ứng dụng đọc PDF")
                .setMessage("Thiết bị của bạn chưa cài đặt ứng dụng hỗ trợ mở tệp PDF (ví dụ: Google Drive, Adobe Acrobat).\n\nBạn có muốn xem tóm tắt Điều khoản sử dụng EduTier ngay tại đây không?")
                .setPositiveButton("Xem tóm tắt", (dialog, which) -> new AlertDialog.Builder(this)
                        .setTitle("Điều khoản sử dụng EduTier")
                        .setMessage("1. Phạm vi sử dụng: Hỗ trợ tra cứu học liệu, theo dõi tiến độ và ôn tập.\n\n"
                                + "2. Tài khoản & Bảo mật: Cung cấp thông tin chính xác và tự bảo mật mật khẩu.\n\n"
                                + "3. Quyền sở hữu học liệu: Không sao chép, phân phối hoặc thương mại hóa trái phép.\n\n"
                                + "4. Trách nhiệm người dùng: Tuân thủ quy định học thuật, không can thiệp hệ thống.\n\n"
                                + "5. Thay đổi điều khoản: EduTier có quyền cập nhật điều khoản và thông báo trên ứng dụng.")
                        .setPositiveButton("Đóng", null)
                        .show())
                .setNegativeButton("Đóng", null)
                .show();
    }
}
