package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class TrangCaNhanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trang_ca_nhan);

        ImageButton btnQuayLai = findViewById(R.id.btnQuayLai);
        btnQuayLai.setOnClickListener(v -> finish());

        String hoTen = getIntent().getStringExtra("HO_TEN");
        String email = getIntent().getStringExtra("EMAIL");

        TextView tvHoTen = findViewById(R.id.tvHoTenCaNhan);
        TextView tvEmail = findViewById(R.id.tvEmailCaNhan);
        TextView tvAvatar = findViewById(R.id.tvAvatarChuCai);

        if (hoTen != null && !hoTen.trim().isEmpty()) {
            tvHoTen.setText(hoTen.trim());
            tvAvatar.setText(hoTen.trim().substring(0, 1).toUpperCase(Locale.ROOT));
        }
        if (email != null && !email.trim().isEmpty()) {
            tvEmail.setText(email.trim());
        }

        findViewById(R.id.btnChinhSua).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, ChinhSuaTrangCaNhanActivity.class);
            intent.putExtra("VAI_TRO", getIntent().getStringExtra("VAI_TRO"));
            intent.putExtra("HO_TEN", hoTen);
            intent.putExtra("EMAIL", email);
            startActivity(intent);
        });

        findViewById(R.id.rowTaiLieuDaLuu).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, DanhSachHocLieuActivity.class);
            intent.putExtra("VAI_TRO", getIntent().getStringExtra("VAI_TRO"));
            startActivity(intent);
        });

        findViewById(R.id.rowLichDocCaNhan).setOnClickListener(v ->
                startActivity(new Intent(TrangCaNhanActivity.this, LichDocActivity.class))
        );

        findViewById(R.id.btnDangXuat).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
