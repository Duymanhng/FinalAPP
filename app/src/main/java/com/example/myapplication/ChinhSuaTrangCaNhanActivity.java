package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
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
    private TextView[] chipMucTieus;
    private String anhDaiDienBase64 = "";
    private int mucTieuTuanGio = 7;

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

        chipMucTieus = new TextView[]{
                findViewById(R.id.chipMucTieu3h),
                findViewById(R.id.chipMucTieu5h),
                findViewById(R.id.chipMucTieu7h),
                findViewById(R.id.chipMucTieu10h)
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

        for (TextView chip : chipMucTieus) {
            chip.setOnClickListener(v -> chonMucTieu(chip));
        }

        mucTieuTuanGio = prefs.getInt("MUC_TIEU_TUAN_GIO", 7);
        hienThiMucTieuChon(mucTieuTuanGio);

        if (getIntent().getBooleanExtra("SCROLL_TO_MUC_TIEU", false)) {
            android.widget.ScrollView scrollView = findViewById(R.id.scrollChinhSua);
            View targetView = findViewById(R.id.khungMucTieuHocTap);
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

            prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("HO_TEN", tenMoi)
                    .putString("EMAIL", emailMoi)
                    .putString("MA_SINH_VIEN", msvMoi)
                    .putString("SO_DIEN_THOAI", sdtMoi)
                    .putString("KHOA_HOC", khoaHocMoi)
                    .putString("CHUYEN_NGANH", chuyenNganhMoi)
                    .putInt("MUC_TIEU_TUAN_GIO", mucTieuTuanGio)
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

    private void chonMucTieu(TextView chipDuocChon) {
        if (chipDuocChon == findViewById(R.id.chipMucTieu3h)) mucTieuTuanGio = 3;
        else if (chipDuocChon == findViewById(R.id.chipMucTieu5h)) mucTieuTuanGio = 5;
        else if (chipDuocChon == findViewById(R.id.chipMucTieu7h)) mucTieuTuanGio = 7;
        else if (chipDuocChon == findViewById(R.id.chipMucTieu10h)) mucTieuTuanGio = 10;

        for (TextView chip : chipMucTieus) {
            boolean dangChon = chip == chipDuocChon;
            chip.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
            chip.setTextColor(ContextCompat.getColor(
                    this,
                    dangChon ? R.color.primary : R.color.text_body
            ));
        }
    }

    private void hienThiMucTieuChon(int gio) {
        TextView targetChip = findViewById(R.id.chipMucTieu7h);
        if (gio == 3) targetChip = findViewById(R.id.chipMucTieu3h);
        else if (gio == 5) targetChip = findViewById(R.id.chipMucTieu5h);
        else if (gio == 7) targetChip = findViewById(R.id.chipMucTieu7h);
        else if (gio == 10) targetChip = findViewById(R.id.chipMucTieu10h);
        chonMucTieu(targetChip);
    }

    private static String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}
