package com.example.myapplication;

import android.app.Activity;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.myapplication.util.EmailOtpService;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;

public class QuenMatKhauActivity extends Activity {
    private ImageButton nutquaylai;
    private EditText onhapemail;
    private MaterialButton nutguima;
    private TextView tieudequenmatkhau, tieudephuquenmatkhau;
    private TextView tvtrangthaiguima, nutdangnhap;
    private LinearLayout khungnhapma, khungmatkhaumoi, khungchantrang;

    private boolean cheDoDoiMatKhau = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quen_mat_khau);

        EmailOtpService.xoaMa(this);

        nutquaylai = findViewById(R.id.nutquaylai);
        tieudequenmatkhau = findViewById(R.id.tieudequenmatkhau);
        tieudephuquenmatkhau = findViewById(R.id.tieudephuquenmatkhau);
        onhapemail = findViewById(R.id.onhapemail);
        nutguima = findViewById(R.id.nutguima);
        tvtrangthaiguima = findViewById(R.id.tvtrangthaiguima);
        khungnhapma = findViewById(R.id.khungnhapma);
        khungmatkhaumoi = findViewById(R.id.khungmatkhaumoi);
        khungchantrang = findViewById(R.id.khungchantrang);
        nutdangnhap = findViewById(R.id.nutdangnhap);

        if (khungnhapma != null) khungnhapma.setVisibility(View.GONE);
        if (khungmatkhaumoi != null) khungmatkhaumoi.setVisibility(View.GONE);

        cheDoDoiMatKhau = getIntent().getBooleanExtra("CHE_DO_DOI_MAT_KHAU", false);
        String emailTruyenSang = getIntent().getStringExtra("EMAIL");
        if (emailTruyenSang != null && !emailTruyenSang.trim().isEmpty()) {
            onhapemail.setText(emailTruyenSang.trim());
        }

        if (cheDoDoiMatKhau) {
            tieudequenmatkhau.setText("Đổi mật khẩu");
            tieudephuquenmatkhau.setText("Hệ thống sẽ gửi liên kết đặt lại mật khẩu qua email đã xác thực.");
            if (emailTruyenSang != null && !emailTruyenSang.trim().isEmpty()) {
                onhapemail.setEnabled(false);
            }
            khungchantrang.setVisibility(View.GONE);
        } else {
            tieudephuquenmatkhau.setText("Nhập email tài khoản để nhận liên kết đặt lại mật khẩu an toàn.");
        }

        nutguima.setText("Gửi liên kết đặt lại mật khẩu");
        nutquaylai.setOnClickListener(v -> finish());
        nutdangnhap.setOnClickListener(v -> finish());
        nutguima.setOnClickListener(v -> xuLyGuiResetEmail());
    }

    private void xuLyGuiResetEmail() {
        String email = onhapemail.getText().toString().trim();
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            onhapemail.setError("Định dạng email không hợp lệ");
            onhapemail.requestFocus();
            return;
        }

        nutguima.setEnabled(false);
        nutguima.setText("Đang gửi yêu cầu...");

        FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (isFinishing() || isDestroyed()) return;
                    nutguima.setEnabled(true);
                    nutguima.setText("Gửi lại liên kết đặt lại mật khẩu");

                    // Thông báo chung chống dò email (account enumeration)
                    tvtrangthaiguima.setVisibility(View.VISIBLE);
                    tvtrangthaiguima.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_soft));
                    tvtrangthaiguima.setTextColor(ContextCompat.getColor(this, R.color.text_body));
                    tvtrangthaiguima.setText("Nếu email " + email + " tồn tại trên hệ thống, liên kết đặt lại mật khẩu đã được gửi. Vui lòng kiểm tra hộp thư (kể cả Spam).");
                    Toast.makeText(this, "Đã xử lý yêu cầu đặt lại mật khẩu", Toast.LENGTH_SHORT).show();
                });
    }
}
