package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TaiKhoan;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ThemSuaHocLieuActivity extends AppCompatActivity {

    public static final String PREFS_HOC_LIEU_CA_NHAN = "EDUTIER_USER_CREATED_MATERIALS";
    public static final String KEY_PREFIX_OWNED = "OWNED_IDS_";

    private static final String[] DS_LINH_VUC = {"CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
    private static final String[] DS_MUC_DO = {"Cơ bản", "Trung bình", "Nâng cao"};

    private DatabaseHelper db;
    private HocLieu hocLieuHienTai;
    private String theLoaiDangChon = "PDF";

    private TextView tvTieuDePhuVaiTro;
    private TextView tvTieuDeBieuMau;
    private EditText edtTenHocLieu;
    private Spinner spLinhVuc;
    private Spinner spMucDo;
    private TextView btnLoaiPdf;
    private TextView btnLoaiVideo;
    private TextView btnLoaiBaiGiang;
    private TextView btnCongKhai;
    private TextView btnRiengTu;
    private TextView tvGhiChuQuyen;
    private int congKhaiDangChon = 1;
    private EditText edtDuongDan;
    private EditText edtMoTa;

    private final ActivityResultLauncher<String[]> boChonFileLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                try {
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (Exception ignored) {
                }
                if (edtDuongDan != null) {
                    edtDuongDan.setText(uri.toString());
                }
                if (edtTenHocLieu != null && edtTenHocLieu.getText().toString().trim().isEmpty()) {
                    String tenFile = layTenFileTuUri(uri);
                    if (!tenFile.isEmpty()) {
                        edtTenHocLieu.setText(tenFile);
                    }
                }
                Toast.makeText(this, "Đã chọn file từ thiết bị!", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qtv_them_sua_xoa_hoc_lieu);
        db = DatabaseHelper.getInstance(this);

        @SuppressWarnings("deprecation")
        HocLieu extra = (HocLieu) getIntent().getSerializableExtra("HOC_LIEU");
        hocLieuHienTai = extra;

        anhXaView();
        capNhatNhanVaiTro();
        thietLapSpinner();
        dienDuLieuNeuSua();
        thietLapSuKien();
    }

    private void anhXaView() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        tvTieuDePhuVaiTro = findViewById(R.id.tieudephuquantri);
        tvTieuDeBieuMau = findViewById(R.id.tieudebieumau);
        edtTenHocLieu = findViewById(R.id.onhaptenhoclieu);
        spLinhVuc = findViewById(R.id.chonlinhvuc);
        spMucDo = findViewById(R.id.chonmucdo);
        btnLoaiPdf = findViewById(R.id.nutloaipdf);
        btnLoaiVideo = findViewById(R.id.nutloaivideo);
        btnLoaiBaiGiang = findViewById(R.id.nutloaibaigiang);
        btnCongKhai = findViewById(R.id.nutcongkhai);
        btnRiengTu = findViewById(R.id.nutriengtu);
        tvGhiChuQuyen = findViewById(R.id.tvGhiChuQuyen);
        edtDuongDan = findViewById(R.id.onhapduongdan);
        edtMoTa = findViewById(R.id.onhapmota);
    }

    private void capNhatNhanVaiTro() {
        if (tvTieuDePhuVaiTro == null) return;
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String vaiTro = getIntent().getStringExtra("VAI_TRO");
        if (vaiTro == null || vaiTro.trim().isEmpty()) {
            vaiTro = prefs.getString("VAI_TRO", "");
        }
        if (vaiTro == null || vaiTro.trim().isEmpty()) {
            String userId = DongBoFirebase.layUserIdHienTai(this);
            TaiKhoan tk = db.layTaiKhoanTheoId(userId);
            if (tk != null && tk.getVaiTro() != null) {
                vaiTro = tk.getVaiTro();
            }
        }
        if (vaiTro != null && "QUAN_TRI".equalsIgnoreCase(vaiTro.trim())) {
            tvTieuDePhuVaiTro.setText(R.string.admin_role);
        } else {
            tvTieuDePhuVaiTro.setText(R.string.role_student);
        }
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
            capNhatQuyenHienThi(1);
            return;
        }

        tvTieuDeBieuMau.setText("Chỉnh sửa học liệu");
        edtTenHocLieu.setText(hocLieuHienTai.getTieuDe());
        edtDuongDan.setText(hocLieuHienTai.getDuongDan());
        edtMoTa.setText(hocLieuHienTai.getMoTa());
        capNhatQuyenHienThi(hocLieuHienTai.getCongKhai());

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
        if (btnCongKhai != null) {
            btnCongKhai.setOnClickListener(v -> capNhatQuyenHienThi(1));
        }
        if (btnRiengTu != null) {
            btnRiengTu.setOnClickListener(v -> capNhatQuyenHienThi(0));
        }

        MaterialButton btnChonFile = findViewById(R.id.nutchonfile);
        if (btnChonFile != null) {
            btnChonFile.setOnClickListener(v -> boChonFileLauncher.launch(new String[]{"*/*"}));
        }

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

    private void capNhatQuyenHienThi(int congKhai) {
        congKhaiDangChon = congKhai == 0 ? 0 : 1;
        if (btnCongKhai != null) {
            datTrangThaiTab(btnCongKhai, congKhaiDangChon == 1);
        }
        if (btnRiengTu != null) {
            datTrangThaiTab(btnRiengTu, congKhaiDangChon == 0);
        }
        if (tvGhiChuQuyen != null) {
            tvGhiChuQuyen.setText(congKhaiDangChon == 1
                    ? "Mọi người dùng đều có thể xem và tìm kiếm học liệu này."
                    : "Chỉ bạn và Quản trị viên mới nhìn thấy học liệu riêng tư này.");
        }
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

        String userId = DongBoFirebase.layUserIdHienTai(this);
        String ngayHomNay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        HocLieu ketQua;
        if (hocLieuHienTai != null) {
            hocLieuHienTai.setTieuDe(ten);
            hocLieuHienTai.setLinhVuc(linhVuc);
            hocLieuHienTai.setMucDo(mucDo);
            hocLieuHienTai.setTheLoai(theLoaiDangChon);
            hocLieuHienTai.setDuongDan(duongDan);
            hocLieuHienTai.setMoTa(moTa);
            hocLieuHienTai.setCongKhai(congKhaiDangChon);
            if (hocLieuHienTai.getNguoiTaoId() == null || hocLieuHienTai.getNguoiTaoId().trim().isEmpty()) {
                hocLieuHienTai.setNguoiTaoId(userId);
            }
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
            ketQua.setCongKhai(congKhaiDangChon);
            ketQua.setNguoiTaoId(userId);
            db.themHocLieu(ketQua);
            luuQuyenSoHuuHocLieu(idMoi);
        }
        DongBoFirebase.dayHocLieuLenMay(this, ketQua);

        Intent data = new Intent();
        data.putExtra("HOC_LIEU", ketQua);
        setResult(RESULT_OK, data);

        Toast.makeText(
                this,
                hocLieuHienTai != null ? "Đã cập nhật học liệu" : "Đã thêm học liệu mới (" + (congKhaiDangChon == 1 ? "Công khai" : "Riêng tư") + ")",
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

    private String layTenFileTuUri(Uri uri) {
        String result = "";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    result = cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
        }
        if (result == null || result.trim().isEmpty()) {
            String path = uri.getLastPathSegment();
            result = path != null ? path : "";
        }
        int dotIdx = result.lastIndexOf('.');
        if (dotIdx > 0) {
            result = result.substring(0, dotIdx);
        }
        return result.trim();
    }

    private void luuQuyenSoHuuHocLieu(String hocLieuId) {
        if (hocLieuId == null || hocLieuId.trim().isEmpty()) return;
        String userId = DongBoFirebase.layUserIdHienTai(this);
        SharedPreferences prefs = getSharedPreferences(PREFS_HOC_LIEU_CA_NHAN, MODE_PRIVATE);
        Set<String> ids = new HashSet<>(prefs.getStringSet(KEY_PREFIX_OWNED + userId, new HashSet<>()));
        ids.add(hocLieuId.trim());
        prefs.edit().putStringSet(KEY_PREFIX_OWNED + userId, ids).apply();
    }

    public static Set<String> layDanhSachIdCuaToi(android.content.Context context, String userId) {
        if (context == null || userId == null) return new HashSet<>();
        SharedPreferences prefs = context.getSharedPreferences(PREFS_HOC_LIEU_CA_NHAN, MODE_PRIVATE);
        return new HashSet<>(prefs.getStringSet(KEY_PREFIX_OWNED + userId, new HashSet<>()));
    }
}
