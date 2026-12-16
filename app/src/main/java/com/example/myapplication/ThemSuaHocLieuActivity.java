package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ThemSuaHocLieuActivity extends AppCompatActivity {

    private static final String[] DS_LINH_VUC = {"CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
    private static final String[] DS_MUC_DO = {"Cơ bản", "Trung bình", "Nâng cao"};

    private DatabaseHelper db;
    private HocLieu hocLieuHienTai;
    private String theLoaiDangChon = "PDF";

    private TextView tvTieuDeBieuMau;
    private EditText edtTenHocLieu;
    private Spinner spLinhVuc;
    private Spinner spMucDo;
    private TextView btnLoaiPdf;
    private TextView btnLoaiVideo;
    private TextView btnLoaiBaiGiang;
    private EditText edtDuongDan;
    private EditText edtMoTa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qtv_them_sua_xoa_hoc_lieu);
        db = DatabaseHelper.getInstance(this);

        @SuppressWarnings("deprecation")
        HocLieu extra = (HocLieu) getIntent().getSerializableExtra("HOC_LIEU");
        hocLieuHienTai = extra;

        anhXaView();
        thietLapSpinner();
        dienDuLieuNeuSua();
        thietLapSuKien();
    }

    private void anhXaView() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        tvTieuDeBieuMau = findViewById(R.id.tieudebieumau);
        edtTenHocLieu = findViewById(R.id.onhaptenhoclieu);
        spLinhVuc = findViewById(R.id.chonlinhvuc);
        spMucDo = findViewById(R.id.chonmucdo);
        btnLoaiPdf = findViewById(R.id.nutloaipdf);
        btnLoaiVideo = findViewById(R.id.nutloaivideo);
        btnLoaiBaiGiang = findViewById(R.id.nutloaibaigiang);
        edtDuongDan = findViewById(R.id.onhapduongdan);
        edtMoTa = findViewById(R.id.onhapmota);
    }

    private void thietLapSpinner() {
        ArrayAdapter<String> linhVucAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                DS_LINH_VUC
        );
        linhVucAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLinhVuc.setAdapter(linhVucAdapter);

        ArrayAdapter<String> mucDoAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                DS_MUC_DO
        );
        mucDoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMucDo.setAdapter(mucDoAdapter);
    }

    private void dienDuLieuNeuSua() {
        if (hocLieuHienTai == null) {
            tvTieuDeBieuMau.setText(R.string.add_material);
            capNhatTabTheLoai("PDF");
            return;
        }

        tvTieuDeBieuMau.setText("Chỉnh sửa học liệu");
        edtTenHocLieu.setText(hocLieuHienTai.getTieuDe());
        edtDuongDan.setText(hocLieuHienTai.getDuongDan());
        edtMoTa.setText(hocLieuHienTai.getMoTa());

        chonGiaTriSpinner(spLinhVuc, DS_LINH_VUC, hocLieuHienTai.getLinhVuc());
        chonGiaTriSpinner(spMucDo, DS_MUC_DO, hocLieuHienTai.getMucDo());

        String theLoai = hocLieuHienTai.getTheLoai();
        if (theLoai != null && theLoai.equalsIgnoreCase("Video")) {
            capNhatTabTheLoai("Video");
        } else if (theLoai != null && (theLoai.equalsIgnoreCase("Bài giảng") || theLoai.equalsIgnoreCase("Slide"))) {
            capNhatTabTheLoai("Bài giảng");
        } else {
            capNhatTabTheLoai("PDF");
        }
    }

    private void chonGiaTriSpinner(Spinner spinner, String[] danhSach, String giaTri) {
        if (giaTri == null) {
            return;
        }
        for (int i = 0; i < danhSach.length; i++) {
            if (danhSach[i].equalsIgnoreCase(giaTri.trim())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void thietLapSuKien() {
        btnLoaiPdf.setOnClickListener(v -> capNhatTabTheLoai("PDF"));
        btnLoaiVideo.setOnClickListener(v -> capNhatTabTheLoai("Video"));
        btnLoaiBaiGiang.setOnClickListener(v -> capNhatTabTheLoai("Bài giảng"));

        MaterialButton btnHuy = findViewById(R.id.nuthuy);
        btnHuy.setOnClickListener(v -> finish());

        MaterialButton btnLuu = findViewById(R.id.nutluu);
        btnLuu.setOnClickListener(v -> luuHocLieu());
    }

    private void capNhatTabTheLoai(String loai) {
        theLoaiDangChon = loai;

        datTrangThaiTab(btnLoaiPdf, "PDF".equals(loai));
        datTrangThaiTab(btnLoaiVideo, "Video".equals(loai));
        datTrangThaiTab(btnLoaiBaiGiang, "Bài giảng".equals(loai));
    }

    private void datTrangThaiTab(TextView tab, boolean dangChon) {
        tab.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        tab.setTextColor(ContextCompat.getColor(
                this,
                dangChon ? R.color.primary : R.color.text_primary
        ));
    }

    private void luuHocLieu() {
        String ten = edtTenHocLieu.getText().toString().trim();
        String duongDan = edtDuongDan.getText().toString().trim();
        String moTa = edtMoTa.getText().toString().trim();
        String linhVuc = spLinhVuc.getSelectedItem() != null ? spLinhVuc.getSelectedItem().toString() : "CNTT";
        String mucDo = spMucDo.getSelectedItem() != null ? spMucDo.getSelectedItem().toString() : "Cơ bản";

        if (ten.isEmpty()) {
            edtTenHocLieu.setError("Vui lòng nhập tên học liệu");
            edtTenHocLieu.requestFocus();
            return;
        }

        String ngayHomNay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        HocLieu ketQua;
        if (hocLieuHienTai != null) {
            hocLieuHienTai.setTieuDe(ten);
            hocLieuHienTai.setLinhVuc(linhVuc);
            hocLieuHienTai.setMucDo(mucDo);
            hocLieuHienTai.setTheLoai(theLoaiDangChon);
            hocLieuHienTai.setDuongDan(duongDan);
            hocLieuHienTai.setMoTa(moTa);
            ketQua = hocLieuHienTai;
            db.suaHocLieu(ketQua);
        } else {
            String idMoi = "HL" + System.currentTimeMillis();
            ketQua = new HocLieu(
                    idMoi,
                    ten,
                    linhVuc,
                    mucDo,
                    theLoaiDangChon,
                    ngayHomNay,
                    "",
                    5.0,
                    false,
                    duongDan,
                    moTa
            );
            db.themHocLieu(ketQua);
        }
        DongBoFirebase.dayHocLieuLenMay(this, ketQua);

        Intent data = new Intent();
        data.putExtra("HOC_LIEU", ketQua);
        setResult(RESULT_OK, data);

        Toast.makeText(
                this,
                hocLieuHienTai != null ? "Đã cập nhật học liệu" : "Đã thêm học liệu mới",
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }

    public void xoaHocLieuHienTai() {
        if (hocLieuHienTai == null || hocLieuHienTai.getId() == null) return;
        db.xoaHocLieu(hocLieuHienTai.getId());
        DongBoFirebase.xoaHocLieuTrenMay(this, hocLieuHienTai.getId());
        Toast.makeText(this, "Đã xóa học liệu", Toast.LENGTH_SHORT).show();
        finish();
    }
}
