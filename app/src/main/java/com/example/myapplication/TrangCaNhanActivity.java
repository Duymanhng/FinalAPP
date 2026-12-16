package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.DieuHuongManHinh;
import com.example.myapplication.util.XuLyAnhDaiDien;

import java.util.Locale;

public class TrangCaNhanActivity extends AppCompatActivity {

    private TextView tvAvatarChuCai;
    private ImageView imgAvatarCaNhan;
    private TextView tvHoTenCaNhan;
    private TextView tvEmailCaNhan;
    private TextView tvChuoiHoc;
    private TextView tvGioTuanNay;
    private TextView tvTongHocLieuDaDoc;
    private TextView tvPhanTramMucTieu;
    private TextView tvChiTietMucTieu;
    private ProgressBar progressMucTieu;
    private TextView tvMaSinhVien;
    private TextView tvChuyenNganh;
    private TextView tvKhoaHoc;
    private TextView tvSoDienThoai;

    private String hoTen = "";
    private String email = "";
    private String vaiTro = "";
    private String maSinhVien = "74110189";
    private String chuyenNganh = "Công nghệ thông tin";
    private String khoaHoc = "K74 - Chính quy";
    private String soDienThoai = "0912 345 678";

    private final ActivityResultLauncher<Intent> chinhSuaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        hoTen = nonEmpty(data.getStringExtra("HO_TEN"), hoTen);
                        email = nonEmpty(data.getStringExtra("EMAIL"), email);
                        soDienThoai = nonEmpty(data.getStringExtra("SO_DIEN_THOAI"), soDienThoai);
                        chuyenNganh = nonEmpty(data.getStringExtra("CHUYEN_NGANH"), chuyenNganh);
                        khoaHoc = nonEmpty(data.getStringExtra("KHOA_HOC"), khoaHoc);
                    }
                    hienThiThongTin();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.trang_ca_nhan);

        View btnQuayLai = findViewById(R.id.btnQuayLai);
        btnQuayLai.setOnClickListener(v -> finish());

        anhXaViews();
        hienThiThongTin();

        View.OnClickListener listenerMoChinhSua = v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, ChinhSuaTrangCaNhanActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("HO_TEN", hoTen);
            intent.putExtra("EMAIL", email);
            intent.putExtra("MA_SINH_VIEN", maSinhVien);
            intent.putExtra("CHUYEN_NGANH", chuyenNganh);
            intent.putExtra("KHOA_HOC", khoaHoc);
            intent.putExtra("SO_DIEN_THOAI", soDienThoai);
            chinhSuaLauncher.launch(intent);
        };

        findViewById(R.id.btnChinhSua).setOnClickListener(listenerMoChinhSua);
        View khungAvatar = findViewById(R.id.khungAvatarCaNhan);
        if (khungAvatar != null) {
            khungAvatar.setOnClickListener(listenerMoChinhSua);
        }

        findViewById(R.id.rowThongBaoCaNhan).setOnClickListener(v ->
                Toast.makeText(this, "Đã bật nhắc học lúc 20:00 mỗi tối", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.rowTaiLieuDaLuu).setOnClickListener(v -> {
            DieuHuongManHinh.moDanhSachTheoCheDo(TrangCaNhanActivity.this, DieuHuongManHinh.CHE_DO_DA_LUU, vaiTro);
        });

        findViewById(R.id.rowLichDocCaNhan).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, LichDocActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.btnDangXuat).setOnClickListener(v -> {
            getSharedPreferences("USER_PREFS", MODE_PRIVATE).edit().clear().apply();
            Intent intent = new Intent(TrangCaNhanActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void anhXaViews() {
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        imgAvatarCaNhan = findViewById(R.id.imgAvatarCaNhan);
        tvHoTenCaNhan = findViewById(R.id.tvHoTenCaNhan);
        tvEmailCaNhan = findViewById(R.id.tvEmailCaNhan);

        tvChuoiHoc = findViewById(R.id.tvChuoiHoc);
        tvGioTuanNay = findViewById(R.id.tvGioTuanNay);
        tvTongHocLieuDaDoc = findViewById(R.id.tvTongHocLieuDaDoc);

        tvPhanTramMucTieu = findViewById(R.id.tvPhanTramMucTieu);
        tvChiTietMucTieu = findViewById(R.id.tvChiTietMucTieu);
        progressMucTieu = findViewById(R.id.progressMucTieu);

        tvMaSinhVien = findViewById(R.id.tvMaSinhVien);
        tvChuyenNganh = findViewById(R.id.tvChuyenNganh);
        tvKhoaHoc = findViewById(R.id.tvKhoaHoc);
        tvSoDienThoai = findViewById(R.id.tvSoDienThoai);
    }

    private void hienThiThongTin() {
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);

        vaiTro = nonEmpty(getIntent().getStringExtra("VAI_TRO"), prefs.getString("VAI_TRO", "SINH_VIEN"));

        if (hoTen.isEmpty()) {
            hoTen = nonEmpty(getIntent().getStringExtra("HO_TEN"), prefs.getString("HO_TEN", "Nguyễn Nhật Minh"));
        } else {
            hoTen = nonEmpty(prefs.getString("HO_TEN", hoTen), hoTen);
        }

        if (email.isEmpty()) {
            email = nonEmpty(getIntent().getStringExtra("EMAIL"), prefs.getString("EMAIL", "minh.nguyen@edutier.edu.vn"));
        } else {
            email = nonEmpty(prefs.getString("EMAIL", email), email);
        }

        maSinhVien = nonEmpty(prefs.getString("MA_SINH_VIEN", maSinhVien), "74110189");
        chuyenNganh = nonEmpty(prefs.getString("CHUYEN_NGANH", chuyenNganh), "Công nghệ thông tin");
        khoaHoc = nonEmpty(prefs.getString("KHOA_HOC", khoaHoc), "K74 - Chính quy");
        soDienThoai = nonEmpty(prefs.getString("SO_DIEN_THOAI", soDienThoai), "0912 345 678");

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        String userId = DongBoFirebase.chuanHoaUserId(email);
        TaiKhoan tk = db.layTaiKhoanTheoId(userId);
        String anhDaiDien = "";
        if (tk != null) {
            if (tk.getHoTen() != null && !tk.getHoTen().isEmpty()) hoTen = tk.getHoTen();
            if (tk.getEmail() != null && !tk.getEmail().isEmpty()) email = tk.getEmail();
            if (tk.getLop() != null && !tk.getLop().isEmpty()) khoaHoc = tk.getLop();
            if (tk.getTruong() != null && !tk.getTruong().isEmpty()) chuyenNganh = tk.getTruong();
            if (tk.getAnhDaiDien() != null) anhDaiDien = tk.getAnhDaiDien();
        }

        String avatarChar = !hoTen.isEmpty() ? hoTen.substring(0, 1).toUpperCase(Locale.ROOT) : "M";
        tvAvatarChuCai.setText(avatarChar);
        XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDien);
        tvHoTenCaNhan.setText(hoTen);
        tvEmailCaNhan.setText(email);

        tvChuoiHoc.setText("12 ngày");
        tvGioTuanNay.setText("5g 20p");
        tvTongHocLieuDaDoc.setText(String.valueOf(db.layTatCaHocLieu().size()));

        tvPhanTramMucTieu.setText("80%");
        tvChiTietMucTieu.setText("Đã học 5 giờ 20 phút / 6 giờ 40 phút");
        if (progressMucTieu != null) {
            progressMucTieu.setProgress(80);
        }

        tvMaSinhVien.setText(maSinhVien);
        tvChuyenNganh.setText(chuyenNganh);
        tvKhoaHoc.setText(khoaHoc);
        tvSoDienThoai.setText(soDienThoai);
    }

    private static String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}
