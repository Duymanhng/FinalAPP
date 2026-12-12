package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class MucDoActivity extends AppCompatActivity {

    private ImageButton nutQuayLai;
    private TextView tenLinhVuc;
    private ConstraintLayout theCoBan, theTrungBinh, theNangCao;

    private String maLinhVuc = "CNTT";
    private String tenLinhVucDayDu = "Công nghệ thông tin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.muc_do_hoc);

        if (getIntent() != null) {
            if (getIntent().hasExtra("LINH_VUC")) {
                maLinhVuc = getIntent().getStringExtra("LINH_VUC");
            }
            if (getIntent().hasExtra("TEN_LINH_VUC_DAY_DU")) {
                tenLinhVucDayDu = getIntent().getStringExtra("TEN_LINH_VUC_DAY_DU");
            }
        }

        anhXaView();
        thietLapSuKien();
    }

    private void anhXaView() {
        nutQuayLai = findViewById(R.id.nutquaylai);
        tenLinhVuc = findViewById(R.id.tenlinhvuc);
        theCoBan = findViewById(R.id.thecoban);
        theTrungBinh = findViewById(R.id.thetrungbinh);
        theNangCao = findViewById(R.id.thenangcao);

        tenLinhVuc.setText(tenLinhVucDayDu);
    }

    private void thietLapSuKien() {
        nutQuayLai.setOnClickListener(v -> finish());

        theCoBan.setOnClickListener(v -> moDanhSachHocLieu("Cơ bản"));
        theTrungBinh.setOnClickListener(v -> moDanhSachHocLieu("Trung bình"));
        theNangCao.setOnClickListener(v -> moDanhSachHocLieu("Nâng cao"));
    }

    private void moDanhSachHocLieu(String mucDo) {
        Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
        intent.putExtra("LINH_VUC", maLinhVuc);
        intent.putExtra("MUC_DO", mucDo);
        startActivity(intent);
    }
}
