package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.XuLyAnhDaiDien;

import java.util.Locale;

public class ChinhSuaTrangCaNhanActivity extends AppCompatActivity {

    private EditText edtHoTen;
    private EditText edtEmail;
    private EditText edtSoDienThoai;
    private EditText edtMaSinhVien;
    private EditText edtKhoaHoc;
    private TextView tvAvatarChuCai;
    private ImageView imgAvatarCaNhan;
    private TextView tvChuyenNganhChon;
    private TextView tvGiaTriMucTieu;
    private SeekBar seekBarMucTieu;
    private TextView[] chipMucTieus;
    private TextView tvGiaTriGioNhac;
    private SeekBar seekBarGioNhac;
    private SwitchCompat swNhacHoc;
    private TextView[] chipGioNhacs;
    private String anhDaiDienBase64 = "";
    private float mucTieuTuanGio = 7.0f;
    private int gioNhacHoc = 20;
    private boolean nhacHocBatTat = true;

    private final ActivityResultLauncher<String> chonAnhLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                String base64 = XuLyAnhDaiDien.chuyenUriSangBase64(this, uri);
                if (!base64.isEmpty()) {
                    anhDaiDienBase64 = base64;
                    XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDienBase64);
                } else {
                    Toast.makeText(this, "Không thể đọc ảnh đã chọn", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chinh_sua_trang_ca_nhan);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtEmail = findViewById(R.id.edtEmail);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtMaSinhVien = findViewById(R.id.edtMaSinhVien);
        edtKhoaHoc = findViewById(R.id.edtKhoaHoc);
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        imgAvatarCaNhan = findViewById(R.id.imgAvatarCaNhan);
        tvChuyenNganhChon = findViewById(R.id.tvChuyenNganhChon);
        tvGiaTriMucTieu = findViewById(R.id.tvGiaTriMucTieu);
        seekBarMucTieu = findViewById(R.id.seekBarMucTieu);
        tvGiaTriGioNhac = findViewById(R.id.tvGiaTriGioNhac);
        seekBarGioNhac = findViewById(R.id.seekBarGioNhac);
        swNhacHoc = findViewById(R.id.swNhacHoc);

        chipMucTieus = new TextView[]{
                findViewById(R.id.chipMucTieu3h),
                findViewById(R.id.chipMucTieu5h),
                findViewById(R.id.chipMucTieu7h),
                findViewById(R.id.chipMucTieu10h)
        };

        chipGioNhacs = new TextView[]{
                findViewById(R.id.chipGioNhac07h),
                findViewById(R.id.chipGioNhac12h),
                findViewById(R.id.chipGioNhac18h),
                findViewById(R.id.chipGioNhac20h)
        };

        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String hoTen = nonEmpty(getIntent().getStringExtra("HO_TEN"), prefs.getString("HO_TEN", ""));
        String email = nonEmpty(getIntent().getStringExtra("EMAIL"), prefs.getString("EMAIL", ""));
        String soDienThoai = nonEmpty(getIntent().getStringExtra("SO_DIEN_THOAI"), prefs.getString("SO_DIEN_THOAI", ""));
        String maSinhVien = nonEmpty(getIntent().getStringExtra("MA_SINH_VIEN"), prefs.getString("MA_SINH_VIEN", ""));
        String khoaHoc = nonEmpty(getIntent().getStringExtra("KHOA_HOC"), prefs.getString("KHOA_HOC", ""));
        String chuyenNganh = nonEmpty(getIntent().getStringExtra("CHUYEN_NGANH"), prefs.getString("CHUYEN_NGANH", ""));

        edtHoTen.setText(hoTen);
        edtEmail.setText(email);
        edtEmail.setEnabled(false);
        edtSoDienThoai.setText(soDienThoai);
        edtMaSinhVien.setText(maSinhVien);
        edtKhoaHoc.setText(khoaHoc);
        tvChuyenNganhChon.setText(chuyenNganh);
        tvAvatarChuCai.setText(!hoTen.isEmpty() ? hoTen.substring(0, 1).toUpperCase(Locale.ROOT) : "M");

        TaiKhoan tkHienTai = DatabaseHelper.getInstance(this).layTaiKhoanTheoId(DongBoFirebase.chuanHoaUserId(email));
        if (tkHienTai != null && tkHienTai.getAnhDaiDien() != null && !tkHienTai.getAnhDaiDien().isEmpty()) {
            anhDaiDienBase64 = tkHienTai.getAnhDaiDien();
        }
        XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDienBase64);

        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());
        findViewById(R.id.btnHuy).setOnClickListener(v -> finish());

        View.OnClickListener moBoChonAnh = v -> chonAnhLauncher.launch("image/*");
        findViewById(R.id.btnDoiAnhDaiDien).setOnClickListener(moBoChonAnh);
        View khungDoiAvatar = findViewById(R.id.khungDoiAvatar);
        if (khungDoiAvatar != null) {
            khungDoiAvatar.setOnClickListener(moBoChonAnh);
        }

        findViewById(R.id.btnChonChuyenNganh).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] dsNganh = {"Công nghệ thông tin", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
            for (String nganh : dsNganh) {
                menu.getMenu().add(nganh);
            }
            menu.setOnMenuItemClickListener(item -> {
                tvChuyenNganhChon.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        findViewById(R.id.chipMucTieu3h).setOnClickListener(v -> capNhatMucTieuTuDo(3.0f, true));
        findViewById(R.id.chipMucTieu5h).setOnClickListener(v -> capNhatMucTieuTuDo(5.0f, true));
        findViewById(R.id.chipMucTieu7h).setOnClickListener(v -> capNhatMucTieuTuDo(7.0f, true));
        findViewById(R.id.chipMucTieu10h).setOnClickListener(v -> capNhatMucTieuTuDo(10.0f, true));

        findViewById(R.id.chipGioNhac07h).setOnClickListener(v -> capNhatGioNhacTuDo(7, true));
        findViewById(R.id.chipGioNhac12h).setOnClickListener(v -> capNhatGioNhacTuDo(12, true));
        findViewById(R.id.chipGioNhac18h).setOnClickListener(v -> capNhatGioNhacTuDo(18, true));
        findViewById(R.id.chipGioNhac20h).setOnClickListener(v -> capNhatGioNhacTuDo(20, true));

        if (seekBarGioNhac != null) {
            seekBarGioNhac.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        int gio = progress + 1;
                        capNhatGioNhacTuDo(gio, false);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        if (seekBarMucTieu != null) {
            seekBarMucTieu.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float gio = 1.0f + progress * 0.5f;
                        capNhatMucTieuTuDo(gio, false);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        try {
            mucTieuTuanGio = prefs.getFloat("MUC_TIEU_TUAN_GIO", 7.0f);
        } catch (ClassCastException e) {
            mucTieuTuanGio = (float) prefs.getInt("MUC_TIEU_TUAN_GIO", 7);
        }
        capNhatMucTieuTuDo(mucTieuTuanGio, true);

        gioNhacHoc = prefs.getInt("GIO_NHAC_HOC", 20);
        nhacHocBatTat = prefs.getBoolean("NHAC_HOC_BAT_TAT", true);
        capNhatGioNhacTuDo(gioNhacHoc, true);
        if (swNhacHoc != null) {
            swNhacHoc.setChecked(nhacHocBatTat);
        }

        if (getIntent().getBooleanExtra("SCROLL_TO_MUC_TIEU", false)) {
            android.widget.ScrollView scrollView = findViewById(R.id.scrollChinhSua);
            View targetView = findViewById(R.id.khungMucTieuHocTap);
            if (scrollView != null && targetView != null) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, targetView.getTop()));
            }
        }

        if (getIntent().getBooleanExtra("SCROLL_TO_NHAC_HOC", false)) {
            android.widget.ScrollView scrollView = findViewById(R.id.scrollChinhSua);
            View targetView = findViewById(R.id.khungThongBaoNhacHoc);
            if (scrollView != null && targetView != null) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, targetView.getTop()));
            }
        }

        findViewById(R.id.btnLuuThayDoi).setOnClickListener(v -> {
            String tenMoi = edtHoTen.getText().toString().trim();
            String emailMoi = edtEmail.getText().toString().trim();
            String sdtMoi = edtSoDienThoai.getText().toString().trim();
            String msvMoi = edtMaSinhVien.getText().toString().trim();
            String khoaHocMoi = edtKhoaHoc.getText().toString().trim();
            String chuyenNganhMoi = tvChuyenNganhChon.getText().toString().trim();

            if (tenMoi.isEmpty()) {
                edtHoTen.setError("Vui lòng nhập họ và tên");
                edtHoTen.requestFocus();
                return;
            }
            if (emailMoi.isEmpty()) {
                edtEmail.setError("Vui lòng nhập email");
                edtEmail.requestFocus();
                return;
            }

            String userId = DongBoFirebase.chuanHoaUserId(emailMoi);

            DatabaseHelper db = DatabaseHelper.getInstance(this);
            TaiKhoan tk = db.layTaiKhoanTheoId(userId);
            if (tk == null) {
                tk = new TaiKhoan(userId, tenMoi, emailMoi, "", prefs.getString("VAI_TRO", "SINH_VIEN"), khoaHocMoi, chuyenNganhMoi);
            } else {
                tk.setHoTen(tenMoi);
                tk.setEmail(emailMoi);
                tk.setLop(khoaHocMoi);
                tk.setTruong(chuyenNganhMoi);
            }
            if (!anhDaiDienBase64.isEmpty()) {
                tk.setAnhDaiDien(anhDaiDienBase64);
            }
            db.luuTaiKhoan(tk);
            DongBoFirebase.dayTaiKhoanLenMay(this, tk);

            nhacHocBatTat = swNhacHoc != null && swNhacHoc.isChecked();

            prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("HO_TEN", tenMoi)
                    .putString("EMAIL", emailMoi)
                    .putString("MA_SINH_VIEN", msvMoi)
                    .putString("SO_DIEN_THOAI", sdtMoi)
                    .putString("KHOA_HOC", khoaHocMoi)
                    .putString("CHUYEN_NGANH", chuyenNganhMoi)
                    .putFloat("MUC_TIEU_TUAN_GIO", mucTieuTuanGio)
                    .putInt("GIO_NHAC_HOC", gioNhacHoc)
                    .putBoolean("NHAC_HOC_BAT_TAT", nhacHocBatTat)
                    .putBoolean("DA_CHINH_MUC_TIEU_TUAN", true)
                    .apply();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("HO_TEN", tenMoi);
            resultIntent.putExtra("EMAIL", emailMoi);
            resultIntent.putExtra("MA_SINH_VIEN", msvMoi);
            resultIntent.putExtra("SO_DIEN_THOAI", sdtMoi);
            resultIntent.putExtra("KHOA_HOC", khoaHocMoi);
            resultIntent.putExtra("CHUYEN_NGANH", chuyenNganhMoi);
            setResult(RESULT_OK, resultIntent);

            Toast.makeText(this, "Đã lưu thay đổi hồ sơ", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void capNhatMucTieuTuDo(float gio, boolean updateSeekBar) {
        if (gio < 1.0f) gio = 1.0f;
        if (gio > 20.0f) gio = 20.0f;
        mucTieuTuanGio = gio;
        if (tvGiaTriMucTieu != null) {
            String text = String.format(Locale.ROOT, "%.1f giờ", gio).replace(".0", "");
            tvGiaTriMucTieu.setText(text);
        }
        if (updateSeekBar && seekBarMucTieu != null) {
            int progress = Math.round((gio - 1.0f) / 0.5f);
            seekBarMucTieu.setProgress(progress);
        }

        TextView matchingChip = null;
        if (gio == 3.0f) matchingChip = findViewById(R.id.chipMucTieu3h);
        else if (gio == 5.0f) matchingChip = findViewById(R.id.chipMucTieu5h);
        else if (gio == 7.0f) matchingChip = findViewById(R.id.chipMucTieu7h);
        else if (gio == 10.0f) matchingChip = findViewById(R.id.chipMucTieu10h);

        for (TextView chip : chipMucTieus) {
            boolean dangChon = chip == matchingChip;
            chip.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
            chip.setTextColor(ContextCompat.getColor(
                    this,
                    dangChon ? R.color.primary : R.color.text_body
            ));
        }
    }

    private void capNhatGioNhacTuDo(int gio, boolean updateSeekBar) {
        if (gio < 1) gio = 1;
        if (gio > 24) gio = 24;
        gioNhacHoc = gio;
        if (tvGiaTriGioNhac != null) {
            tvGiaTriGioNhac.setText(String.format(Locale.ROOT, "%02d:00", gio));
        }
        if (updateSeekBar && seekBarGioNhac != null) {
            seekBarGioNhac.setProgress(gio - 1);
        }

        TextView matchingChip = null;
        if (gio == 7) matchingChip = findViewById(R.id.chipGioNhac07h);
        else if (gio == 12) matchingChip = findViewById(R.id.chipGioNhac12h);
        else if (gio == 18) matchingChip = findViewById(R.id.chipGioNhac18h);
        else if (gio == 20) matchingChip = findViewById(R.id.chipGioNhac20h);

        if (chipGioNhacs != null) {
            for (TextView chip : chipGioNhacs) {
                if (chip == null) continue;
                boolean dangChon = chip == matchingChip;
                chip.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
                chip.setTextColor(ContextCompat.getColor(
                        this,
                        dangChon ? R.color.primary : R.color.text_body
                ));
            }
        }
    }

    private static String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}
