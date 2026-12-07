package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.util.DieuHuongManHinh;

public class MucDoActivity extends AppCompatActivity {

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private String linhVuc = "CNTT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.muc_do_hoc);

        Intent intent = getIntent();
        if (intent != null) {
            String extraVaiTro = intent.getStringExtra(DieuHuongManHinh.EXTRA_VAI_TRO);
            if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
                vaiTro = extraVaiTro.trim();
            }
            String extraEmail = intent.getStringExtra(DieuHuongManHinh.EXTRA_EMAIL);
            if (extraEmail != null) {
                email = extraEmail.trim();
            }
            String extraHoTen = intent.getStringExtra(DieuHuongManHinh.EXTRA_HO_TEN);
            if (extraHoTen != null) {
                hoTen = extraHoTen.trim();
            }
            String extraLinhVuc = intent.getStringExtra(DieuHuongManHinh.EXTRA_LINH_VUC);
            if (extraLinhVuc != null && !extraLinhVuc.trim().isEmpty()) {
                linhVuc = extraLinhVuc.trim();
            }
        }

        TextView tvTenLinhVuc = findViewById(R.id.tenlinhvuc);
        if (tvTenLinhVuc != null) {
            tvTenLinhVuc.setText(linhVuc);
        }

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        View theCoBan = findViewById(R.id.thecoban);
        if (theCoBan != null) {
            theCoBan.setOnClickListener(v -> moDanhSachTheoMucDo("Cơ bản"));
        }

        View theTrungBinh = findViewById(R.id.thetrungbinh);
        if (theTrungBinh != null) {
            theTrungBinh.setOnClickListener(v -> moDanhSachTheoMucDo("Trung bình"));
        }

        View theNangCao = findViewById(R.id.thenangcao);
        if (theNangCao != null) {
            theNangCao.setOnClickListener(v -> moDanhSachTheoMucDo("Nâng cao"));
        }
    }

    private void moDanhSachTheoMucDo(String mucDo) {
        DieuHuongManHinh.moDanhSachHocLieu(this, linhVuc, mucDo, vaiTro);
    }
}
