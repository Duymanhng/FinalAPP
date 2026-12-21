package com.example.myapplication;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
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
import com.example.myapplication.util.HocLieuGanNhatHelper;
import com.example.myapplication.util.ThongKeThoiGianHelper;
import com.example.myapplication.util.XuLyAnhDaiDien;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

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
    private Spinner spnDinhDang;
    private CardView pillTongQuan, pillHocLieu, pillLichDoc, pillDaLuu;
    private ImageView iconTongQuan, iconHocLieu, iconLichDoc, iconDaLuu;
    private TextView chuTongQuan, chuHocLieu, chuLichDoc, chuDaLuu;
    private TextView tvTiepTucHoc, tvPhanTram, tvTongHlCntt, tvCountMath, tvTongHlNgoaiNgu, tvTongHlKinhTe;
    private ProgressBar pbTienDo;
    private ProgressBar pbCntt, pbToan, pbNgoaiNgu, pbKinhTe;
    private TextView tvBadgeThongBao, tvTongThongKe;
    private View[] barTuan;
    private TextView[] lblTuan;
    private ImageView imgAvatar;
    private DatabaseHelper db;
    private String maHocLieuTiepTuc = "";
    private final Handler handlerThongKe = new Handler(Looper.getMainLooper());
    private final Runnable runnableCapNhatThongKe = new Runnable() {
        @Override
        public void run() {
            if (!isFinishing() && !isDestroyed()) {
                capNhatThongKeTuan();
                handlerThongKe.postDelayed(this, 5000L);
            }
        }
    };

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

        boolean xemNhuHocVien = getIntent().getBooleanExtra("CHE_DO_XEM_USER", false)
                || getIntent().getBooleanExtra("MO_TU_ADMIN", false)
                || getIntent().getBooleanExtra("XEM_NHU_SINH_VIEN", false);
        if ("QUAN_TRI".equalsIgnoreCase(vaiTro) && !xemNhuHocVien) {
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
        View mucQuayLaiAdmin = findViewById(R.id.nav_quay_lai_admin);
        if (mucQuayLaiAdmin != null) {
            boolean isQuanTri = "QUAN_TRI".equalsIgnoreCase(vaiTro);
            mucQuayLaiAdmin.setVisibility(isQuanTri ? View.VISIBLE : View.GONE);
        }
        capNhatDuLieuTrangChu();
        capNhatThongKeTuan();
        handlerThongKe.removeCallbacks(runnableCapNhatThongKe);
        handlerThongKe.postDelayed(runnableCapNhatThongKe, 5000L);
        if (spnDinhDang != null && spnDinhDang.getSelectedItemPosition() != 0) {
            spnDinhDang.setSelection(0, false);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handlerThongKe.removeCallbacks(runnableCapNhatThongKe);
        Application app = getApplication();
        if (app instanceof EduTierApp) {
            ((EduTierApp) app).flushSessionTime();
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
        pbTienDo = findViewById(R.id.tiendo);
        pbCntt = findViewById(R.id.tiendocntt);
        pbToan = findViewById(R.id.progressMath);
        pbNgoaiNgu = findViewById(R.id.progressLanguage);
        pbKinhTe = findViewById(R.id.progressEconomy);
        tvPhanTram = findViewById(R.id.tvphantram);
        tvTongHlCntt = findViewById(R.id.tvtonghlcntt);
        tvCountMath = findViewById(R.id.tvCountMath);
        tvTongHlNgoaiNgu = findViewById(R.id.tvtonghlngoaingu);
        tvTongHlKinhTe = findViewById(R.id.tvtonghlkinhte);
        tvBadgeThongBao = findViewById(R.id.tvBadgeThongBao);
        tvTongThongKe = findViewById(R.id.tvtongthongke);
        barTuan = new View[]{
                findViewById(R.id.barT2),
                findViewById(R.id.barT3),
                findViewById(R.id.barT4),
                findViewById(R.id.barT5),
                findViewById(R.id.barT6),
                findViewById(R.id.barT7),
                findViewById(R.id.barCN)
        };
        lblTuan = new TextView[]{
                findViewById(R.id.lblT2),
                findViewById(R.id.lblT3),
                findViewById(R.id.lblT4),
                findViewById(R.id.lblT5),
                findViewById(R.id.lblT6),
                findViewById(R.id.lblT7),
                findViewById(R.id.lblCN)
        };
        imgAvatar = findViewById(R.id.imgAvatar);
    }

    private void capNhatDuLieuTrangChu() {
        if (db == null) return;
        List<HocLieu> ds = db.layTatCaHocLieu();

        if (ds.isEmpty()) {
            maHocLieuTiepTuc = "";
            if (tvTiepTucHoc != null) tvTiepTucHoc.setText("Chưa có học liệu đang học\nHãy chọn một học liệu để bắt đầu");
            if (pbTienDo != null) pbTienDo.setProgress(0);
            if (pbCntt != null) pbCntt.setProgress(0);
            if (pbToan != null) pbToan.setProgress(0);
            if (pbNgoaiNgu != null) pbNgoaiNgu.setProgress(0);
            if (pbKinhTe != null) pbKinhTe.setProgress(0);
            if (tvPhanTram != null) tvPhanTram.setText("0%");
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

        int ptCntt = tinhPhanTramLinhVuc("CNTT");
        int ptToan = tinhPhanTramLinhVuc("Toán ứng dụng");
        int ptNgoaiNgu = tinhPhanTramLinhVuc("Ngoại ngữ");
        int ptKinhTe = tinhPhanTramLinhVuc("Kinh tế");

        if (pbCntt != null) pbCntt.setProgress(ptCntt);
        if (pbToan != null) pbToan.setProgress(ptToan);
        if (pbNgoaiNgu != null) pbNgoaiNgu.setProgress(ptNgoaiNgu);
        if (pbKinhTe != null) pbKinhTe.setProgress(ptKinhTe);

        String userId = DongBoFirebase.layUserIdHienTai(this);
        HocLieu tiepTuc = null;
        String maGanNhat = HocLieuGanNhatHelper.layHocLieuGanNhatId(this);
        if (!maGanNhat.isEmpty()) {
            tiepTuc = db.layHocLieuTheoId(maGanNhat);
        }

        List<TienDoCaNhan> dsTienDo = db.layTienDoTheoUser(userId);
        if (tiepTuc == null && !dsTienDo.isEmpty()) {
            for (TienDoCaNhan item : dsTienDo) {
                if (item.getPhanTramDoc() > 0) {
                    HocLieu tuTienDo = db.layHocLieuTheoId(item.getHocLieuId());
                    if (tuTienDo != null) {
                        tiepTuc = tuTienDo;
                        break;
                    }
                }
            }
        }

        if (tiepTuc != null && tiepTuc.getId() != null && !tiepTuc.getId().trim().isEmpty()) {
            maHocLieuTiepTuc = tiepTuc.getId().trim();
            if (tvTiepTucHoc != null && tiepTuc.getTieuDe() != null) {
                tvTiepTucHoc.setText(tiepTuc.getTieuDe());
            }
            TienDoCaNhan td = db.layTienDo(userId, maHocLieuTiepTuc);
            int phanTram = (td != null) ? Math.max(0, Math.min(100, td.getPhanTramDoc())) : 0;
            if (pbTienDo != null) pbTienDo.setProgress(phanTram);
            if (tvPhanTram != null) tvPhanTram.setText(phanTram + "%");
        } else {
            maHocLieuTiepTuc = "";
            if (tvTiepTucHoc != null) {
                tvTiepTucHoc.setText("Chưa có học liệu đang học\nHãy chọn một học liệu để bắt đầu");
            }
            if (pbTienDo != null) pbTienDo.setProgress(0);
            if (tvPhanTram != null) tvPhanTram.setText("0%");
        }

        capNhatBadgeThongBao();
        capNhatThongKeTuan();
    }

    private int tinhPhanTramLinhVuc(String tenLinhVuc) {
        if (db == null) return 0;
        SharedPreferences prefsTienDo = getSharedPreferences("edutier_tien_do_hoc_lieu", MODE_PRIVATE);
        SharedPreferences prefsDanhSach = getSharedPreferences(DanhSachHocLieuActivity.PREFS_TIEN_DO, MODE_PRIVATE);
        Set<String> dsHoanThanh = prefsDanhSach.getStringSet(DanhSachHocLieuActivity.KEY_DS_HOAN_THANH, new HashSet<>());

        List<HocLieu> dsCoBan = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Cơ bản");
        List<HocLieu> dsTrungBinh = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Trung bình");
        List<HocLieu> dsNangCao = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Nâng cao");

        int tongCoBan = dsCoBan.size();
        int hoanThanhCoBan = 0;
        for (HocLieu hl : dsCoBan) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhCoBan++;
            }
        }
        String keyCb = (tenLinhVuc + "_Cơ bản_hoan_thanh").toLowerCase(Locale.ROOT).replace(" ", "_");
        int savedCoBan = prefsTienDo.getInt(keyCb, -1);
        if (savedCoBan >= 0) {
            hoanThanhCoBan = Math.max(hoanThanhCoBan, Math.min(savedCoBan, tongCoBan));
        }

        int tongTrungBinh = dsTrungBinh.size();
        int hoanThanhTrungBinh = 0;
        for (HocLieu hl : dsTrungBinh) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhTrungBinh++;
            }
        }
        String keyTb = (tenLinhVuc + "_Trung bình_hoan_thanh").toLowerCase(Locale.ROOT).replace(" ", "_");
        int savedTrungBinh = prefsTienDo.getInt(keyTb, -1);
        if (savedTrungBinh >= 0) {
            hoanThanhTrungBinh = Math.max(hoanThanhTrungBinh, Math.min(savedTrungBinh, tongTrungBinh));
        }

        int tongNangCao = dsNangCao.size();
        int hoanThanhNangCao = 0;
        for (HocLieu hl : dsNangCao) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhNangCao++;
            }
        }
        String keyNc = (tenLinhVuc + "_Nâng cao_hoan_thanh").toLowerCase(Locale.ROOT).replace(" ", "_");
        int savedNangCao = prefsTienDo.getInt(keyNc, -1);
        if (savedNangCao >= 0) {
            hoanThanhNangCao = Math.max(hoanThanhNangCao, Math.min(savedNangCao, tongNangCao));
        }

        int daHoanThanh = hoanThanhCoBan + hoanThanhTrungBinh + hoanThanhNangCao;
        int tongHocLieu = tongCoBan + tongTrungBinh + tongNangCao;
        if (tongHocLieu <= 0) {
            return 0;
        }
        return Math.round((daHoanThanh * 100f) / tongHocLieu);
    }

    private void capNhatThongKeTuan() {
        Application app = getApplication();
        if (app instanceof EduTierApp) {
            ((EduTierApp) app).flushSessionTime();
        }

        long[] giayTheoNgay = ThongKeThoiGianHelper.layThoiGianTuanNayGiay(this);
        long tongGiay = 0L;
        long maxGiay = 0L;
        for (long g : giayTheoNgay) {
            tongGiay += g;
            if (g > maxGiay) maxGiay = g;
        }

        if (tvTongThongKe != null) {
            tvTongThongKe.setText(ThongKeThoiGianHelper.dinhDangTongThoiGian(tongGiay));
        }

        if (barTuan == null || lblTuan == null) return;
        int homNay = ThongKeThoiGianHelper.layChiSoHomNay();
        long mocThamChieu = Math.max(maxGiay, 60L);

        for (int i = 0; i < ThongKeThoiGianHelper.SO_NGAY_TRONG_TUAN; i++) {
            View bar = barTuan[i];
            TextView lbl = lblTuan[i];
            long giay = giayTheoNgay[i];

            if (bar != null) {
                int chieuCaoDp;
                int mauBar;
                if (giay <= 0L) {
                    chieuCaoDp = 4;
                    mauBar = ContextCompat.getColor(this, R.color.chart_bar_inactive);
                } else {
                    chieuCaoDp = Math.max(8, Math.round(4f + (giay * 76f / mocThamChieu)));
                    mauBar = ContextCompat.getColor(this, i == homNay ? R.color.primary : R.color.primary_muted);
                }
                ViewGroup.LayoutParams lp = bar.getLayoutParams();
                int chieuCaoPx = dpToPx(chieuCaoDp);
                if (lp != null && lp.height != chieuCaoPx) {
                    lp.height = chieuCaoPx;
                    bar.setLayoutParams(lp);
                }
                bar.setBackgroundTintList(ColorStateList.valueOf(mauBar));
            }

            if (lbl != null) {
                boolean laHomNay = (i == homNay);
                lbl.setTextColor(ContextCompat.getColor(this, laHomNay ? R.color.primary : R.color.text_secondary));
                lbl.setTypeface(null, laHomNay ? Typeface.BOLD : Typeface.NORMAL);
            }
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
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
            cardTiepTucHoc.setOnClickListener(v -> {
                if (maHocLieuTiepTuc != null && !maHocLieuTiepTuc.trim().isEmpty()) {
                    DieuHuongManHinh.moChiTietTheoMa(MainActivity.this, maHocLieuTiepTuc);
                } else {
                    Toast.makeText(MainActivity.this, "Hãy chọn một học liệu để bắt đầu học", Toast.LENGTH_SHORT).show();
                    DieuHuongManHinh.moDanhSachTheoCheDo(MainActivity.this, DieuHuongManHinh.CHE_DO_TAT_CA, vaiTro);
                }
            });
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
        View mucCaNhan = findViewById(R.id.mucCaNhan);
        View btnAvatarBottom = findViewById(R.id.btnAvatarBottom);
        if (mucCaNhan != null) {
            mucCaNhan.setOnClickListener(v -> {
                DieuHuongManHinh.moTrangCaNhan(MainActivity.this, vaiTro, email, hoTen);
            });
        }
        if (btnAvatarBottom != null) {
            btnAvatarBottom.setOnClickListener(v -> {
                DieuHuongManHinh.moTrangCaNhan(MainActivity.this, vaiTro, email, hoTen);
            });
        }
        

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

        View mucQuayLaiAdmin = findViewById(R.id.nav_quay_lai_admin);
        if (mucQuayLaiAdmin != null) {
            boolean isQuanTri = "QUAN_TRI".equalsIgnoreCase(vaiTro);
            mucQuayLaiAdmin.setVisibility(isQuanTri ? View.VISIBLE : View.GONE);
            mucQuayLaiAdmin.setOnClickListener(v -> {
                DieuHuongManHinh.moQuanTriVien(MainActivity.this, vaiTro, email, hoTen);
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
        if ("QUAN_TRI".equalsIgnoreCase(vaiTro)) {
            menu.add(Menu.NONE, 9999, 0, "Quay lại Quản trị viên");
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == 9999) {
            Intent intent = new Intent(MainActivity.this, QuanTriVienActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            return true;
        }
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