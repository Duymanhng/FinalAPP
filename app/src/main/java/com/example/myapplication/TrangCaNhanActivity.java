package com.example.myapplication;

import android.app.Application;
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
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.ChuoiHocHelper;
import com.example.myapplication.util.DieuHuongManHinh;
import com.example.myapplication.util.HocLieuGanNhatHelper;
import com.example.myapplication.util.ThongKeThoiGianHelper;
import com.example.myapplication.util.XuLyAnhDaiDien;
import com.facebook.login.LoginManager;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TrangCaNhanActivity extends AppCompatActivity {

    private TextView tvAvatarChuCai;
    private ImageView imgAvatarCaNhan;
    private TextView tvHoTenCaNhan;
    private TextView tvEmailCaNhan;
    private TextView tvChuoiHoc;
    private TextView tvGioTuanNay;
    private TextView tvTongHocLieuDaDoc;
    private TextView tvSoTaiLieuDaLuu;
    private TextView tvPhanTramMucTieu;
    private TextView tvChiTietMucTieu;
    private ProgressBar progressMucTieu;
    private TextView tvMaSinhVien;
    private TextView tvChuyenNganh;
    private TextView tvKhoaHoc;
    private TextView tvSoDienThoai;
    private TextView tvSubtitleNhacHoc;

    private String hoTen = "";
    private String email = "";
    private String vaiTro = "";
    private String maSinhVien = "";
    private String chuyenNganh = "";
    private String khoaHoc = "";
    private String soDienThoai = "";

    private final ActivityResultLauncher<Intent> chinhSuaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        hoTen = nonEmpty(data.getStringExtra("HO_TEN"), hoTen);
                        email = nonEmpty(data.getStringExtra("EMAIL"), email);
                        if (data.hasExtra("MA_SINH_VIEN")) {
                            maSinhVien = nonEmpty(data.getStringExtra("MA_SINH_VIEN"), "");
                        }
                        if (data.hasExtra("SO_DIEN_THOAI")) {
                            soDienThoai = nonEmpty(data.getStringExtra("SO_DIEN_THOAI"), "");
                        }
                        if (data.hasExtra("CHUYEN_NGANH")) {
                            chuyenNganh = nonEmpty(data.getStringExtra("CHUYEN_NGANH"), "");
                        }
                        if (data.hasExtra("KHOA_HOC")) {
                            khoaHoc = nonEmpty(data.getStringExtra("KHOA_HOC"), "");
                        }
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
        View cardMucTieuTuan = findViewById(R.id.cardMucTieuTuan);
        if (cardMucTieuTuan != null) {
            cardMucTieuTuan.setOnClickListener(v -> {
                Intent intent = new Intent(TrangCaNhanActivity.this, ChinhSuaTrangCaNhanActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("EMAIL", email);
                intent.putExtra("MA_SINH_VIEN", maSinhVien);
                intent.putExtra("CHUYEN_NGANH", chuyenNganh);
                intent.putExtra("KHOA_HOC", khoaHoc);
                intent.putExtra("SO_DIEN_THOAI", soDienThoai);
                intent.putExtra("SCROLL_TO_MUC_TIEU", true);
                chinhSuaLauncher.launch(intent);
            });
        }

        findViewById(R.id.rowThongBaoCaNhan).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, ChinhSuaTrangCaNhanActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("HO_TEN", hoTen);
            intent.putExtra("EMAIL", email);
            intent.putExtra("MA_SINH_VIEN", maSinhVien);
            intent.putExtra("CHUYEN_NGANH", chuyenNganh);
            intent.putExtra("KHOA_HOC", khoaHoc);
            intent.putExtra("SO_DIEN_THOAI", soDienThoai);
            intent.putExtra("SCROLL_TO_NHAC_HOC", true);
            chinhSuaLauncher.launch(intent);
        });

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

        findViewById(R.id.rowDoiMatKhau).setOnClickListener(v -> {
            Intent intent = new Intent(TrangCaNhanActivity.this, QuenMatKhauActivity.class);
            intent.putExtra("EMAIL", email);
            intent.putExtra("CHE_DO_DOI_MAT_KHAU", true);
            startActivity(intent);
        });

        findViewById(R.id.btnDangXuat).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            LoginManager.getInstance().logOut();
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit()
                    .remove("VAI_TRO")
                    .remove("EMAIL")
                    .remove("HO_TEN")
                    .remove("USER_ID")
                    .remove("KHOA_HOC")
                    .remove("CHUYEN_NGANH")
                    .remove(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN)
                    .apply();
            Intent intent = new Intent(TrangCaNhanActivity.this, ChonDangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        hienThiThongTin();
    }

    private void anhXaViews() {
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        imgAvatarCaNhan = findViewById(R.id.imgAvatarCaNhan);
        tvHoTenCaNhan = findViewById(R.id.tvHoTenCaNhan);
        tvEmailCaNhan = findViewById(R.id.tvEmailCaNhan);

        tvChuoiHoc = findViewById(R.id.tvChuoiHoc);
        tvGioTuanNay = findViewById(R.id.tvGioTuanNay);
        tvTongHocLieuDaDoc = findViewById(R.id.tvTongHocLieuDaDoc);
        tvSoTaiLieuDaLuu = findViewById(R.id.tvSoTaiLieuDaLuu);

        tvPhanTramMucTieu = findViewById(R.id.tvPhanTramMucTieu);
        tvChiTietMucTieu = findViewById(R.id.tvChiTietMucTieu);
        progressMucTieu = findViewById(R.id.progressMucTieu);

        tvMaSinhVien = findViewById(R.id.tvMaSinhVien);
        tvChuyenNganh = findViewById(R.id.tvChuyenNganh);
        tvKhoaHoc = findViewById(R.id.tvKhoaHoc);
        tvSoDienThoai = findViewById(R.id.tvSoDienThoai);
        tvSubtitleNhacHoc = findViewById(R.id.tvSubtitleNhacHoc);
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

        maSinhVien = nonEmpty(prefs.getString("MA_SINH_VIEN", ""), "");
        chuyenNganh = nonEmpty(prefs.getString("CHUYEN_NGANH", ""), "");
        khoaHoc = nonEmpty(prefs.getString("KHOA_HOC", ""), "");
        soDienThoai = nonEmpty(prefs.getString("SO_DIEN_THOAI", ""), "");

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        String userId = DongBoFirebase.chuanHoaUserId(email);
        TaiKhoan tk = db.layTaiKhoanTheoId(userId);
        String anhDaiDien = "";
        if (tk != null) {
            if (tk.getHoTen() != null && !tk.getHoTen().isEmpty()) hoTen = tk.getHoTen();
            if (tk.getEmail() != null && !tk.getEmail().isEmpty()) email = tk.getEmail();
            if (khoaHoc.isEmpty() && tk.getLop() != null && !tk.getLop().isEmpty()) khoaHoc = tk.getLop();
            if (chuyenNganh.isEmpty() && tk.getTruong() != null && !tk.getTruong().isEmpty()) chuyenNganh = tk.getTruong();
            if (tk.getAnhDaiDien() != null && !tk.getAnhDaiDien().isEmpty()) {
                anhDaiDien = tk.getAnhDaiDien();
            }
        }
        if (anhDaiDien.isEmpty()) {
            anhDaiDien = prefs.getString(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN, "");
        }

        String avatarChar = !hoTen.isEmpty() ? hoTen.substring(0, 1).toUpperCase(Locale.ROOT) : "M";
        tvAvatarChuCai.setText(avatarChar);
        XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDien);
        tvHoTenCaNhan.setText(hoTen);
        tvEmailCaNhan.setText(email);

        Application app = getApplication();
        if (app instanceof EduTierApp) {
            ((EduTierApp) app).flushSessionTime();
        }
        int chuoiHoc = ChuoiHocHelper.layChuoiHocHienTai(this);
        long tongGiayTuan = ThongKeThoiGianHelper.layTongThoiGianTuanNayGiay(this);
        int tongHocLieuDaHoc = HocLieuGanNhatHelper.layTongHocLieuDaHoc(this);

        List<HocLieu> dsHocLieu = db.layTatCaHocLieu();
        List<TienDoCaNhan> dsTienDo = db.layTienDoTheoUser(userId);
        Map<String, TienDoCaNhan> mapTienDo = new HashMap<>();
        for (TienDoCaNhan td : dsTienDo) {
            if (td.getHocLieuId() != null) {
                mapTienDo.put(td.getHocLieuId(), td);
            }
        }
        int soLuongDaLuu = 0;
        for (HocLieu hl : dsHocLieu) {
            TienDoCaNhan td = mapTienDo.get(hl.getId());
            boolean daLuu = td != null && td.isYeuThich();
            if (daLuu) {
                soLuongDaLuu++;
            }
        }

        tvChuoiHoc.setText(chuoiHoc + " ngày");
        tvGioTuanNay.setText(ThongKeThoiGianHelper.dinhDangGioTuanNgan(tongGiayTuan));
        tvTongHocLieuDaDoc.setText(String.valueOf(tongHocLieuDaHoc));
        if (tvSoTaiLieuDaLuu != null) {
            tvSoTaiLieuDaLuu.setText(soLuongDaLuu + " tài liệu đã đánh dấu");
        }

        int mucTieuGio = 7;
        try {
            mucTieuGio = Math.round(prefs.getFloat("MUC_TIEU_TUAN_GIO", 7f));
        } catch (ClassCastException e) {
            mucTieuGio = prefs.getInt("MUC_TIEU_TUAN_GIO", 7);
        }

        boolean nhacHocBatTat = prefs.getBoolean("NHAC_HOC_BAT_TAT", true);
        int gioNhacHoc = prefs.getInt("GIO_NHAC_HOC", 20);
        if (tvSubtitleNhacHoc != null) {
            if (nhacHocBatTat) {
                tvSubtitleNhacHoc.setVisibility(View.VISIBLE);
                tvSubtitleNhacHoc.setText(String.format(Locale.ROOT, "Nhắc lịch đọc lúc %02d:00 mỗi ngày", gioNhacHoc));
            } else {
                tvSubtitleNhacHoc.setVisibility(View.GONE);
            }
        }
        long mucTieuTuanGiay = mucTieuGio * 3600L;
        int phanTramMucTieu = (int) Math.min(100, Math.max(0, Math.round((tongGiayTuan * 100f) / mucTieuTuanGiay)));
        String daHocStr = ThongKeThoiGianHelper.dinhDangTongThoiGian(tongGiayTuan);
        if (tongGiayTuan <= 0) {
            daHocStr = "0 phút";
        }

        tvPhanTramMucTieu.setText(phanTramMucTieu + "%");
        tvChiTietMucTieu.setText("Đã học " + daHocStr + " / " + mucTieuGio + " giờ");
        if (progressMucTieu != null) {
            progressMucTieu.setProgress(phanTramMucTieu);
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
