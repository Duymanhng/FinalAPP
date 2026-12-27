package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.EmailOtpService;
import com.google.android.material.button.MaterialButton;

public class QuenMatKhauActivity extends Activity {
    private ImageButton nutquaylai;
    private EditText onhapemail, onhapmaxacthuc, onhapmatkhaumoi, onhapxacnhanmatkhaumoi;
    private MaterialButton nutguima, nutxacnhanma, nutdatlaimatkhau;
    private TextView tieudequenmatkhau, tieudephuquenmatkhau;
    private TextView tvtrangthaiguima, nutguilaima, nutdangnhap;
    private LinearLayout khungnhapma, khungmatkhaumoi, khungchantrang;

    private boolean cheDoDoiMatKhau = false;

    private TaiKhoan taiKhoanDangKhoiPhuc;
    private String maOtpHienTai;
    private long hanSuDungMs = 0L;
    private int soLanNhapSai = 0;
    private boolean daXacThucMa = false;
    private CountDownTimer countDownTimer;
    private boolean dangTrongCooldown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quen_mat_khau);

        nutquaylai = findViewById(R.id.nutquaylai);
        tieudequenmatkhau = findViewById(R.id.tieudequenmatkhau);
        tieudephuquenmatkhau = findViewById(R.id.tieudephuquenmatkhau);
        onhapemail = findViewById(R.id.onhapemail);
        nutguima = findViewById(R.id.nutguima);
        tvtrangthaiguima = findViewById(R.id.tvtrangthaiguima);
        khungnhapma = findViewById(R.id.khungnhapma);
        onhapmaxacthuc = findViewById(R.id.onhapmaxacthuc);
        nutxacnhanma = findViewById(R.id.nutxacnhanma);
        nutguilaima = findViewById(R.id.nutguilaima);
        khungmatkhaumoi = findViewById(R.id.khungmatkhaumoi);
        onhapmatkhaumoi = findViewById(R.id.onhapmatkhaumoi);
        onhapxacnhanmatkhaumoi = findViewById(R.id.onhapxacnhanmatkhaumoi);
        nutdatlaimatkhau = findViewById(R.id.nutdatlaimatkhau);
        khungchantrang = findViewById(R.id.khungchantrang);
        nutdangnhap = findViewById(R.id.nutdangnhap);

        cheDoDoiMatKhau = getIntent().getBooleanExtra("CHE_DO_DOI_MAT_KHAU", false);
        String emailTruyenSang = getIntent().getStringExtra("EMAIL");
        if (emailTruyenSang != null && !emailTruyenSang.trim().isEmpty()) {
            onhapemail.setText(emailTruyenSang.trim());
        }

        if (cheDoDoiMatKhau) {
            tieudequenmatkhau.setText("Đổi mật khẩu");
            tieudephuquenmatkhau.setText("Xác thực email tài khoản bằng mã 4 chữ số trước khi cập nhật mật khẩu mới");
            if (emailTruyenSang != null && !emailTruyenSang.trim().isEmpty()) {
                onhapemail.setEnabled(false);
            }
            khungchantrang.setVisibility(View.GONE);
        }

        nutquaylai.setOnClickListener(v -> finish());
        nutdangnhap.setOnClickListener(v -> finish());

        nutguima.setOnClickListener(v -> xuLyKiemTraVaGuiMa());
        nutguilaima.setOnClickListener(v -> xuLyKiemTraVaGuiMa());
        nutxacnhanma.setOnClickListener(v -> xuLyXacNhanMa());
        nutdatlaimatkhau.setOnClickListener(v -> xuLyDatLaiMatKhau());
    }

    private void xuLyKiemTraVaGuiMa() {
        if (dangTrongCooldown) {
            Toast.makeText(this, "Vui lòng chờ giây lát trước khi gửi lại mã xác thực.", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = onhapemail.getText().toString().trim();

        if (email.isEmpty()) {
            onhapemail.setError("Vui lòng nhập email đã đăng ký");
            onhapemail.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onhapemail.setError("Định dạng email không hợp lệ");
            onhapemail.requestFocus();
            return;
        }

        nutguima.setEnabled(false);
        nutguima.setText("Đang kiểm tra tài khoản...");
        nutguilaima.setEnabled(false);

        DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;

            if (tk == null) {
                nutguima.setEnabled(true);
                nutguima.setText("Gửi mã xác thực 4 chữ số");
                nutguilaima.setEnabled(true);
                onhapemail.setError("Email chưa được đăng ký trong hệ thống");
                onhapemail.requestFocus();
                Toast.makeText(this, "Không tìm thấy tài khoản với email này.", Toast.LENGTH_SHORT).show();
                return;
            }

            taiKhoanDangKhoiPhuc = tk;
            daXacThucMa = false;
            soLanNhapSai = 0;
            khungmatkhaumoi.setVisibility(View.GONE);
            nutguima.setText("Đang gửi mã xác thực...");

            EmailOtpService.guiMaXacThuc(this, email, (thanhCong, laCheDoDemo, maDemo, thongBao) -> {
                if (isFinishing() || isDestroyed()) return;

                if (!thanhCong) {
                    nutguima.setEnabled(true);
                    nutguima.setText("Gửi lại mã xác thực");
                    nutguilaima.setEnabled(true);
                    tvtrangthaiguima.setVisibility(View.VISIBLE);
                    tvtrangthaiguima.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.rose_soft));
                    tvtrangthaiguima.setTextColor(ContextCompat.getColor(this, R.color.rose));
                    tvtrangthaiguima.setText(thongBao);
                    Toast.makeText(this, thongBao, Toast.LENGTH_LONG).show();
                    return;
                }

                // Bắt đầu cooldown 30 giây chống spam gửi lại
                batDauCooldown(30);

                // Lưu mã vừa tạo từ EmailOtpService (nếu demo thì lấy trực tiếp maDemo; nếu webhook thì đọc từ prefs)
                maOtpHienTai = maDemo != null ? maDemo : getSharedPreferences("EDUTIER_OTP_PREFS", MODE_PRIVATE).getString("OTP_CODE", null);
                hanSuDungMs = System.currentTimeMillis() + EmailOtpService.OTP_TTL_MS;

                // Chỉ hiển thị mã OTP test trên Toast/TextView khi BuildConfig.DEBUG hoặc khi laCheDoDemo (fallback demo)
                String thongBaoHienThi = thongBao;
                if (!BuildConfig.DEBUG && !laCheDoDemo) {
                    thongBaoHienThi = "Đã gửi mã xác thực 4 chữ số tới email " + email + ". Vui lòng kiểm tra hộp thư.";
                }

                tvtrangthaiguima.setVisibility(View.VISIBLE);
                tvtrangthaiguima.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_soft));
                tvtrangthaiguima.setTextColor(ContextCompat.getColor(this, R.color.text_body));
                tvtrangthaiguima.setText(thongBaoHienThi);

                khungnhapma.setVisibility(View.VISIBLE);
                onhapmaxacthuc.setText("");
                onhapmaxacthuc.setError(null);
                onhapmaxacthuc.requestFocus();

                if (BuildConfig.DEBUG || laCheDoDemo) {
                    Toast.makeText(this, thongBaoHienThi, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Đã gửi mã xác thực tới email. Vui lòng kiểm tra hộp thư.", Toast.LENGTH_SHORT).show();
                }
            });
        }));
    }

    private void batDauCooldown(int seconds) {
        dangTrongCooldown = true;
        nutguima.setEnabled(false);
        nutguilaima.setEnabled(false);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        countDownTimer = new CountDownTimer(seconds * 1000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (isFinishing() || isDestroyed()) return;
                long sec = millisUntilFinished / 1000;
                String text = "Gửi lại mã (" + sec + "s)";
                nutguima.setText(text);
                nutguilaima.setText(text);
            }

            @Override
            public void onFinish() {
                if (isFinishing() || isDestroyed()) return;
                dangTrongCooldown = false;
                nutguima.setEnabled(true);
                nutguima.setText("Gửi lại mã xác thực");
                nutguilaima.setEnabled(true);
                nutguilaima.setText("Gửi lại mã");
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void xuLyXacNhanMa() {
        if (maOtpHienTai == null || taiKhoanDangKhoiPhuc == null) {
            Toast.makeText(this, "Vui lòng gửi mã xác thực trước", Toast.LENGTH_SHORT).show();
            return;
        }

        if (System.currentTimeMillis() > hanSuDungMs) {
            daXacThucMa = false;
            maOtpHienTai = null;
            khungmatkhaumoi.setVisibility(View.GONE);
            onhapmaxacthuc.setError("Mã xác thực đã hết hạn");
            onhapmaxacthuc.requestFocus();
            Toast.makeText(this, "Mã xác thực đã hết hạn (quá 5 phút). Vui lòng gửi lại mã mới.", Toast.LENGTH_LONG).show();
            return;
        }

        String maNhap = onhapmaxacthuc.getText().toString().trim();
        if (maNhap.length() != 4) {
            onhapmaxacthuc.setError("Vui lòng nhập đủ 4 chữ số");
            onhapmaxacthuc.requestFocus();
            return;
        }

        if (!maNhap.equals(maOtpHienTai)) {
            daXacThucMa = false;
            khungmatkhaumoi.setVisibility(View.GONE);
            soLanNhapSai++;
            int conLai = EmailOtpService.getMaxAttempts() - soLanNhapSai;
            if (conLai <= 0) {
                maOtpHienTai = null;
                onhapmaxacthuc.setError("Nhập sai quá số lần cho phép");
                Toast.makeText(this, "Bạn đã nhập sai quá " + EmailOtpService.getMaxAttempts() + " lần. Vui lòng gửi lại mã mới.", Toast.LENGTH_LONG).show();
            } else {
                onhapmaxacthuc.setError("Mã xác thực không đúng");
                onhapmaxacthuc.requestFocus();
                Toast.makeText(this, "Sai mã xác thực 4 chữ số (còn " + conLai + " lần thử).", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        // Xác thực thành công -> mở bước đặt mật khẩu mới
        daXacThucMa = true;
        onhapemail.setEnabled(false);
        nutguima.setVisibility(View.GONE);
        khungnhapma.setVisibility(View.GONE);

        tvtrangthaiguima.setVisibility(View.VISIBLE);
        tvtrangthaiguima.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.teal_soft));
        tvtrangthaiguima.setTextColor(ContextCompat.getColor(this, R.color.teal));
        tvtrangthaiguima.setText("Xác thực email thành công! Vui lòng nhập mật khẩu mới bên dưới.");

        khungmatkhaumoi.setVisibility(View.VISIBLE);
        onhapmatkhaumoi.requestFocus();
    }

    private void xuLyDatLaiMatKhau() {
        if (!daXacThucMa || taiKhoanDangKhoiPhuc == null || maOtpHienTai == null) {
            Toast.makeText(this, "Bạn phải xác thực đúng mã 4 chữ số trước khi đổi mật khẩu", Toast.LENGTH_LONG).show();
            return;
        }
        if (System.currentTimeMillis() > hanSuDungMs) {
            daXacThucMa = false;
            maOtpHienTai = null;
            khungmatkhaumoi.setVisibility(View.GONE);
            khungnhapma.setVisibility(View.VISIBLE);
            Toast.makeText(this, "Phiên xác thực đã hết hạn. Vui lòng gửi lại mã mới.", Toast.LENGTH_LONG).show();
            return;
        }

        String matKhauMoi = onhapmatkhaumoi.getText().toString();
        String xacNhan = onhapxacnhanmatkhaumoi.getText().toString();

        if (matKhauMoi.length() < 6) {
            onhapmatkhaumoi.setError("Mật khẩu mới tối thiểu 6 ký tự");
            onhapmatkhaumoi.requestFocus();
            return;
        }
        if (!xacNhan.equals(matKhauMoi)) {
            onhapxacnhanmatkhaumoi.setError("Mật khẩu xác nhận không khớp");
            onhapxacnhanmatkhaumoi.requestFocus();
            return;
        }

        taiKhoanDangKhoiPhuc.setMatKhau(matKhauMoi);
        taiKhoanDangKhoiPhuc.setCapNhatLuc(System.currentTimeMillis());
        DatabaseHelper.getInstance(this).luuTaiKhoan(taiKhoanDangKhoiPhuc);
        DongBoFirebase.dayTaiKhoanLenMay(this, taiKhoanDangKhoiPhuc);

        EmailOtpService.xoaMa(this);
        maOtpHienTai = null;
        daXacThucMa = false;

        new AlertDialog.Builder(this)
                .setTitle(cheDoDoiMatKhau ? "Đổi mật khẩu thành công" : "Đặt lại mật khẩu thành công")
                .setMessage(cheDoDoiMatKhau
                        ? "Mật khẩu mới cho tài khoản " + taiKhoanDangKhoiPhuc.getEmail() + " đã được cập nhật."
                        : "Mật khẩu cho tài khoản " + taiKhoanDangKhoiPhuc.getEmail() + " đã được cập nhật. Bạn có thể đăng nhập bằng mật khẩu mới ngay bây giờ.")
                .setCancelable(false)
                .setPositiveButton(cheDoDoiMatKhau ? "Hoàn tất" : "Về đăng nhập", (dialog, which) -> finish())
                .show();
    }
}
