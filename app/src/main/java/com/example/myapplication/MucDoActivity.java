package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MucDoActivity extends AppCompatActivity {

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private String linhVuc = "CNTT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.muc_do_hoc);

        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTro = extraVaiTro.trim();
        }
        String extraEmail = getIntent().getStringExtra("EMAIL");
        if (extraEmail != null) {
            email = extraEmail.trim();
        }
        String extraHoTen = getIntent().getStringExtra("HO_TEN");
        if (extraHoTen != null) {
            hoTen = extraHoTen.trim();
        }
        String extraLinhVuc = getIntent().getStringExtra("LINH_VUC");
        if (extraLinhVuc != null && !extraLinhVuc.trim().isEmpty()) {
            linhVuc = extraLinhVuc.trim();
        }

        TextView tvTenLinhVuc = findViewById(R.id.tenlinhvuc);
        tvTenLinhVuc.setText(linhVuc);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        findViewById(R.id.thecoban).setOnClickListener(v -> moDanhSachHocLieu("Cơ bản"));
        findViewById(R.id.thetrungbinh).setOnClickListener(v -> moDanhSachHocLieu("Trung bình"));
        findViewById(R.id.thenangcao).setOnClickListener(v -> moDanhSachHocLieu("Nâng cao"));
    }

    private void moDanhSachHocLieu(String mucDo) {
        Intent intent = new Intent(MucDoActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        intent.putExtra("LINH_VUC", linhVuc);
        intent.putExtra("MUC_DO", mucDo);
        startActivity(intent);
    }
}
