package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.DieuHuongManHinh;
import com.example.myapplication.util.XuLyAnhDaiDien;

import java.util.List;
import java.util.Locale;

import com.example.myapplication.util.PomodoroDialog;
import androidx.appcompat.app.AlertDialog;

import com.example.myapplication.util.BaoCaoTienDoHelper;

public class MainActivity extends AppCompatActivity {

    public static final String KEY_DINH_DANG_ALL = "ALL";
    public static final String KEY_DINH_DANG_PDF = "PDF";
    public static final String KEY_DINH_DANG_SLIDE = "SLIDE";
    public static final String KEY_DINH_DANG_EXAM = "EXAM";
    public static final String KEY_DINH_DANG_VIDEO = "VIDEO";
    public static final String KEY_DINH_DANG_SOURCE_CODE = "SOURCE_CODE";

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private ScrollView scrollHome;
    private EditText edtTimKiem;
    private Spinner spnBoLoc;
    private Spinner spnDinhDang;
    private CardView pillTongQuan, pillHocLieu, pillLichDoc, pillDaLuu;
    private ImageView iconTongQuan, iconHocLieu, iconLichDoc, iconDaLuu;
    private TextView chuTongQuan, chuHocLieu, chuLichDoc, chuDaLuu;
    private TextView tvTiepTucHoc, tvTongHlCntt, tvCountMath, tvTongHlNgoaiNgu, tvTongHlKinhTe;
    private TextView tvBadgeThongBao;
    private ImageView imgAvatar;
    private DatabaseHelper db;
    private String maHocLieuTiepTuc = "HL01";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTro = extraVaiTro.trim();
        } else {
            vaiTro = nonNull(prefs.getString("VAI_TRO", "SINH_VIEN"), "SINH_VIEN");
        }
        email = nonNull(getIntent().getStringExtra("EMAIL"), prefs.getString("EMAIL", ""));
        hoTen = nonNull(getIntent().getStringExtra("HO_TEN"), prefs.getString("HO_TEN", ""));

        if ("QUAN_TRI".equalsIgnoreCase(vaiTro)) {
            Intent adminIntent = new Intent(MainActivity.this, QuanTriVienActivity.class);
            adminIntent.putExtra("VAI_TRO", vaiTro);
            adminIntent.putExtra("EMAIL", email);
            adminIntent.putExtra("HO_TEN", hoTen);
            startActivity(adminIntent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        apDungWindowInsets();

        db = DatabaseHelper.getInstance(this);

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }

        nhanDuLieuDangNhap();
        anhXaView();
        hienThiThongTinNguoiDung();
        thietLapSuKienTrangChu();
        thietLapThanhDieuHuongDuoi();
        capNhatTrangThaiTab(0);
        thietLapSpinnerBoLoc();
        thietLapSpinnerDinhDang();
        capNhatDuLieuTrangChu();
        DongBoFirebase.dongBoDuLieuVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                capNhatDuLieuTrangChu();
            }
        }));
    }

    private void apDungWindowInsets() {
        View root = findViewById(R.id.mainRoot);
        if (root == null) return;
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String savedHoTen = prefs.getString("HO_TEN", "");
        String savedEmail = prefs.getString("EMAIL", "");
        if (!savedHoTen.trim().isEmpty()) {
            hoTen = savedHoTen.trim();
        }
        if (!savedEmail.trim().isEmpty()) {
            email = savedEmail.trim();
        }
        hienThiThongTinNguoiDung();
        capNhatTrangThaiTab(0);
        capNhatDuLieuTrangChu();
        if (spnBoLoc != null && spnBoLoc.getSelectedItemPosition() != 0) {
            spnBoLoc.setSelection(0, false);
        }
        if (spnDinhDang != null && spnDinhDang.getSelectedItemPosition() != 0) {
            spnDinhDang.setSelection(0, false);
        }
    }

    private static String nonNull(String value, String fallback) {
        return value == null ? fallback : value.trim();
    }

    private void nhanDuLieuDangNhap() {
        Intent intent = getIntent();
        if (intent == null) return;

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
    }

    private void anhXaView() {
        scrollHome = findViewById(R.id.scrollHome);
        edtTimKiem = findViewById(R.id.edttimkiem);

        pillTongQuan = findViewById(R.id.pillTongQuan);
        pillHocLieu = findViewById(R.id.pillHocLieu);
        pillLichDoc = findViewById(R.id.pillLichDoc);
        pillDaLuu = findViewById(R.id.pillDaLuu);

        iconTongQuan = findViewById(R.id.icontongquan);
        iconHocLieu = findViewById(R.id.iconhoclieu);
        iconLichDoc = findViewById(R.id.iconlichdoc);
        iconDaLuu = findViewById(R.id.icondaluu);

        chuTongQuan = findViewById(R.id.chutongquan);
        chuHocLieu = findViewById(R.id.chuhoclieu);
        chuLichDoc = findViewById(R.id.chulichdoc);
        chuDaLuu = findViewById(R.id.chudaluu);

        tvTiepTucHoc = findViewById(R.id.tvtieptuchoc);
        tvTongHlCntt = findViewById(R.id.tvtonghlcntt);
        tvCountMath = findViewById(R.id.tvCountMath);
        tvTongHlNgoaiNgu = findViewById(R.id.tvtonghlngoaingu);
        tvTongHlKinhTe = findViewById(R.id.tvtonghlkinhte);
        tvBadgeThongBao = findViewById(R.id.tvBadgeThongBao);
        imgAvatar = findViewById(R.id.imgAvatar);
    }

    private void capNhatDuLieuTrangChu() {
        if (db == null) return;
        List<HocLieu> ds = db.layTatCaHocLieu();

        if (ds.isEmpty()) {
            if (tvTiepTucHoc != null) tvTiepTucHoc.setText("Đang tải dữ liệu từ máy chủ...");
            if (tvTongHlCntt != null) tvTongHlCntt.setText("Đang tải...");
            if (tvCountMath != null) tvCountMath.setText("Đang tải...");
            if (tvTongHlNgoaiNgu != null) tvTongHlNgoaiNgu.setText("Đang tải...");
            if (tvTongHlKinhTe != null) tvTongHlKinhTe.setText("Đang tải...");
            return;
        }

        int soCntt = 0;
        int soToan = 0;
        int soNgoaiNgu = 0;
        int soKinhTe = 0;

        for (HocLieu hl : ds) {
            String lv = hl.getLinhVuc() != null ? hl.getLinhVuc().trim() : "";
            if ("CNTT".equalsIgnoreCase(lv)) {
                soCntt++;
            } else if ("Toán ứng dụng".equalsIgnoreCase(lv) || "Toán".equalsIgnoreCase(lv)) {
                soToan++;
            } else if ("Ngoại ngữ".equalsIgnoreCase(lv)) {
                soNgoaiNgu++;
            } else if ("Kinh tế".equalsIgnoreCase(lv)) {
                soKinhTe++;
            }
        }

        if (tvTongHlCntt != null) tvTongHlCntt.setText(soCntt + " học liệu");
        if (tvCountMath != null) tvCountMath.setText(soToan + " học liệu");
        if (tvTongHlNgoaiNgu != null) tvTongHlNgoaiNgu.setText(soNgoaiNgu + " học liệu");
        if (tvTongHlKinhTe != null) tvTongHlKinhTe.setText(soKinhTe + " học liệu");

        HocLieu tiepTuc = ds.get(0);
        String userId = DongBoFirebase.layUserIdHienTai(this);
        List<TienDoCaNhan> dsTienDo = db.layTienDoTheoUser(userId);
        if (!dsTienDo.isEmpty()) {
            HocLieu tuTienDo = db.layHocLieuTheoId(dsTienDo.get(0).getHocLieuId());
            if (tuTienDo != null) {
                tiepTuc = tuTienDo;
            }
        }
        if (tiepTuc.getId() != null && !tiepTuc.getId().trim().isEmpty()) {
            maHocLieuTiepTuc = tiepTuc.getId().trim();
        }
        if (tvTiepTucHoc != null && tiepTuc.getTieuDe() != null) {
            tvTiepTucHoc.setText(tiepTuc.getTieuDe());
        }

        capNhatBadgeThongBao();
    }

    private void capNhatBadgeThongBao() {
        if (tvBadgeThongBao == null || db == null) return;
        int soThongBao = db.layTatCaThongBao().size();
        if (soThongBao > 0) {
            tvBadgeThongBao.setText(soThongBao > 9 ? "9+" : String.valueOf(soThongBao));
            tvBadgeThongBao.setVisibility(View.VISIBLE);
        } else {
            tvBadgeThongBao.setVisibility(View.GONE);
        }
    }

    private void hienThiThongTinNguoiDung() {
        TextView tvLoiChao = findViewById(R.id.tvloichao);
        TextView tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);

        String tenHienThi = !hoTen.isEmpty() ? hoTen : (!email.isEmpty() ? email : "");
        if (tvLoiChao != null && !tenHienThi.isEmpty()) {
            tvLoiChao.setText("Xin chào, " + tenHienThi);
        }
        if (tvAvatarChuCai != null && !tenHienThi.isEmpty()) {
            tvAvatarChuCai.setText(tenHienThi.substring(0, 1).toUpperCase(Locale.ROOT));
        }
        String anhDaiDien = "";
        if (db != null) {
            TaiKhoan tk = db.layTaiKhoanTheoId(DongBoFirebase.chuanHoaUserId(email));
            if (tk != null && tk.getAnhDaiDien() != null) {
                anhDaiDien = tk.getAnhDaiDien();
            }
        }
        XuLyAnhDaiDien.hienThiAvatar(imgAvatar, tvAvatarChuCai, anhDaiDien);
    }

    private void thietLapSuKienTrangChu() {
        View btnAvatar = findViewById(R.id.btnAvatar);
        ImageButton btnThongBao = findViewById(R.id.btnthongbao);
        ImageButton btnQr = findViewById(R.id.btnqr);
        View cardTiepTucHoc = findViewById(R.id.thanhtiendo);

        ganSuKienLinhVuc(R.id.thecntt, "CNTT");
        ganSuKienLinhVuc(R.id.thetoan, "Toán ứng dụng");
        ganSuKienLinhVuc(R.id.thengoaingu, "Ngoại ngữ");
        ganSuKienLinhVuc(R.id.thekinhte, "Kinh tế");

        if (btnAvatar != null) {
            btnAvatar.setOnClickListener(v ->
                    DieuHuongManHinh.moTrangCaNhan(MainActivity.this, vaiTro, email, hoTen)
            );
        }

        if (btnThongBao != null) {
            btnThongBao.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, ThongBaoActivity.class))
            );
        }

        if (edtTimKiem != null) {
            edtTimKiem.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String tuKhoa = edtTimKiem.getText() != null
                            ? edtTimKiem.getText().toString().trim()
                            : "";
                    DieuHuongManHinh.moTimKiemHocLieu(MainActivity.this, tuKhoa, vaiTro);
                    return true;
                }
                return false;
            });
        }

        if (btnQr != null) {
            btnQr.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, QrScannerActivity.class);
                qrScannerLauncher.launch(intent);
            });
        }

        if (cardTiepTucHoc != null) {
            cardTiepTucHoc.setOnClickListener(v ->
                    DieuHuongManHinh.moChiTietTheoMa(MainActivity.this, maHocLieuTiepTuc)
            );
        }
    }

    private void ganSuKienLinhVuc(int viewId, String tenLinhVuc) {
        View card = findViewById(viewId);
        if (card != null) {
            card.setOnClickListener(v ->
                    DieuHuongManHinh.moChonMucDo(MainActivity.this, tenLinhVuc, vaiTro)
            );
        }
    }

    private void thietLapThanhDieuHuongDuoi() {
        View mucTongQuan = findViewById(R.id.muctongquan);
        View mucHocLieu = findViewById(R.id.muchoclieu);
        View mucLichDoc = findViewById(R.id.muclichdoc);
        View mucDaLuu = findViewById(R.id.mucdaluu);

        if (mucTongQuan != null) {
            mucTongQuan.setOnClickListener(v -> {
                capNhatTrangThaiTab(0);
                if (scrollHome != null) {
                    scrollHome.smoothScrollTo(0, 0);
                }
            });
        }
        if (mucHocLieu != null) {
            mucHocLieu.setOnClickListener(v -> {
                capNhatTrangThaiTab(1);
                DieuHuongManHinh.moDanhSachTheoCheDo(
                        MainActivity.this, DieuHuongManHinh.CHE_DO_TAT_CA, vaiTro
                );
            });
        }
        if (mucLichDoc != null) {
            mucLichDoc.setOnClickListener(v -> {
                capNhatTrangThaiTab(2);
                DieuHuongManHinh.moLichDoc(MainActivity.this);
            });
        }
        if (mucDaLuu != null) {
            mucDaLuu.setOnClickListener(v -> {
                capNhatTrangThaiTab(3);
                DieuHuongManHinh.moDanhSachTheoCheDo(
                        MainActivity.this, DieuHuongManHinh.CHE_DO_DA_LUU, vaiTro
                );
            });
        }
    }

    private void capNhatTrangThaiTab(int viTriTab) {
        capNhatMotTab(pillTongQuan, iconTongQuan, chuTongQuan, viTriTab == 0);
        capNhatMotTab(pillHocLieu, iconHocLieu, chuHocLieu, viTriTab == 1);
        capNhatMotTab(pillLichDoc, iconLichDoc, chuLichDoc, viTriTab == 2);
        capNhatMotTab(pillDaLuu, iconDaLuu, chuDaLuu, viTriTab == 3);
    }

    private void capNhatMotTab(CardView pill, ImageView icon, TextView text, boolean dangChon) {
        int activeColor = ContextCompat.getColor(this, R.color.primary);
        int activeSoftColor = ContextCompat.getColor(this, R.color.primary_soft);
        int inactiveColor = ContextCompat.getColor(this, R.color.text_secondary);
        int transparentColor = ContextCompat.getColor(this, android.R.color.transparent);

        if (pill != null) {
            pill.setCardBackgroundColor(dangChon ? activeSoftColor : transparentColor);
        }
        if (icon != null) {
            ImageViewCompat.setImageTintList(
                    icon, ColorStateList.valueOf(dangChon ? activeColor : inactiveColor)
            );
        }
        if (text != null) {
            text.setTextColor(dangChon ? activeColor : inactiveColor);
        }
    }

    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String qrContent = result.getData().getStringExtra("QR_RESULT");
                    if (qrContent != null && !qrContent.trim().isEmpty()) {
                        String maHocLieu = qrContent.trim();
                        if (edtTimKiem != null) {
                            edtTimKiem.setText(maHocLieu);
                        }
                        DieuHuongManHinh.moChiTietTheoMa(MainActivity.this, maHocLieu);
                    }
                }
            }
    );

    private ArrayAdapter<String> taoSpinnerAdapter(String[] items) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                items
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    private void thietLapSpinnerBoLoc() {
        spnBoLoc = findViewById(R.id.spnBoLoc);
        if (spnBoLoc == null) return;

        String[] dsBoLoc = new String[]{"Tất cả lĩnh vực", "CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
        spnBoLoc.setAdapter(taoSpinnerAdapter(dsBoLoc));

        spnBoLoc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) return;

                String linhVuc = dsBoLoc[position];
                spnBoLoc.setSelection(0, false);
                DieuHuongManHinh.moChonMucDo(MainActivity.this, linhVuc, vaiTro);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void thietLapSpinnerDinhDang() {
        spnDinhDang = findViewById(R.id.spnDinhDang);
        if (spnDinhDang == null) return;

        String[] dsDinhDang = new String[]{
                "Tất cả định dạng",
                "Giáo trình PDF",
                "Slide bài giảng",
                "Đề thi mẫu",
                "Video",
                "Source code"
        };

        spnDinhDang.setAdapter(taoSpinnerAdapter(dsDinhDang));

        spnDinhDang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) return;

                String dinhDangChon = dsDinhDang[position];
                String keyDinhDang = mapKeyDinhDang(dinhDangChon);
                spnDinhDang.setSelection(0, false);

                Intent intent = new Intent(MainActivity.this, DanhSachHocLieuActivity.class);
                intent.putExtra("DINH_DANG_KEY", keyDinhDang);
                intent.putExtra("DINH_DANG_TEN", dinhDangChon);
                intent.putExtra(DieuHuongManHinh.EXTRA_VAI_TRO, vaiTro);
                startActivity(intent);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_bao_cao_tien_do) {
            guiEmailBaoCaoTienDo();
            return true;
        } else if (id == R.id.menu_dong_ho_pomodoro) {
            moDongHoPomodoro();
            return true;
        } else if (id == R.id.menu_huong_dan_su_dung) {
            Toast.makeText(this, "Hướng dẫn sử dụng", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    private void moDongHoPomodoro() {
        String tieuDe = "Học liệu EduTier";
        if (db != null && maHocLieuTiepTuc != null && !maHocLieuTiepTuc.trim().isEmpty()) {
            HocLieu hl = db.layHocLieuTheoId(maHocLieuTiepTuc.trim());
            if (hl != null && hl.getTieuDe() != null && !hl.getTieuDe().trim().isEmpty()) {
                tieuDe = hl.getTieuDe().trim();
            }
        }
        PomodoroDialog dialog = new PomodoroDialog(this, maHocLieuTiepTuc, tieuDe, null);
        dialog.hienThiMenuDieuKhien(this);
    }

    private void guiEmailBaoCaoTienDo() {
        if (db == null) {
            Toast.makeText(this, "Chưa tải được dữ liệu tiến độ", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = DongBoFirebase.layUserIdHienTai(this);
        BaoCaoTienDoHelper.BaoCaoTienDo baoCao = BaoCaoTienDoHelper.tongHopBaoCao(
                this, db, userId, hoTen, email
        );

        new AlertDialog.Builder(this)
                .setTitle("Xem trước báo cáo tiến độ")
                .setMessage(baoCao.noiDung)
                .setPositiveButton("Gửi qua Email", (dialog, which) ->
                        BaoCaoTienDoHelper.moUngDungEmail(this, email, baoCao))
                .setNegativeButton("Đóng", null)
                .show();
    }
    public static String mapKeyDinhDang(String label) {
        if (label == null) return KEY_DINH_DANG_ALL;
        switch (label.trim()) {
            case "Giáo trình PDF":
                return KEY_DINH_DANG_PDF;
            case "Slide bài giảng":
                return KEY_DINH_DANG_SLIDE;
            case "Đề thi mẫu":
                return KEY_DINH_DANG_EXAM;
            case "Video":
                return KEY_DINH_DANG_VIDEO;
            case "Source code":
                return KEY_DINH_DANG_SOURCE_CODE;
            default:
                return KEY_DINH_DANG_ALL;
        }
    }
}