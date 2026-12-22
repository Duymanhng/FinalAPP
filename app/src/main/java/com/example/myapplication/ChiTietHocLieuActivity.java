package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.DieuHuongManHinh;
import com.example.myapplication.util.HocLieuGanNhatHelper;
import com.example.myapplication.util.PomodoroDialog;
import com.example.myapplication.util.TtsHelper;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;
import java.util.Set;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import com.example.myapplication.util.LichOnTapManager;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import android.content.ActivityNotFoundException;
import android.provider.CalendarContract;

import com.example.myapplication.util.BaoCaoTienDoHelper;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private static final String PREFS_TIEN_DO_APP = "edutier_tien_do_hoc_lieu";

    private DatabaseHelper db;
    private String userId = "khach";
    private HocLieu hocLieu;
    private ImageButton btnQuayLai;
    private ImageButton btnYeuThich;
    private MaterialButton btnHoanThanh;
    private TextView tvTieuDe;
    private TextView tvNhanLoaiFile;
    private TextView tvThoiGianPomodoro;
    private TextView tvNhanPomodoro;
    private TextView tvNoiDungTomTatAi;
    private MaterialButton btnTomTatAi;
    private MaterialButton btnTracNghiemAi;
    private WebView webViewNoiDung;
    private View khungCho;
    private EditText edtGhiChu;

    private GeminiHelper geminiHelper;
    private TtsHelper ttsHelper;
    private PomodoroDialog pomodoroDialog;
    private boolean daHoiQuyenThongBaoPhienNay = false;
    private long thoiGianLichChoXinQuyenMillis = -1L;

    private final ActivityResultLauncher<String> xinQuyenThongBaoLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        long thoiGianCho = thoiGianLichChoXinQuyenMillis;
                        thoiGianLichChoXinQuyenMillis = -1L;

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        if (thoiGianCho > 0L) {
                            if (isGranted) {
                                thucHienLuuLichOnTap(thoiGianCho);
                            } else {
                                Toast.makeText(
                                        ChiTietHocLieuActivity.this,
                                        "Chưa thể đặt lịch ôn tập do thiếu quyền thông báo.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                            return;
                        }

                        if (!isGranted) {
                            Toast.makeText(
                                    ChiTietHocLieuActivity.this,
                                    "Bạn chưa cấp quyền thông báo. Pomodoro vẫn có thể sử dụng.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );
    private final java.util.List<GeminiHelper.CauHoiTracNghiem> danhSachCauHoiHienTai = new java.util.ArrayList<>();
    private final java.util.List<android.widget.RadioGroup> danhSachRadioGroupCauHoi = new java.util.ArrayList<>();
    private final java.util.List<TextView> danhSachPhanHoiCauHoi = new java.util.ArrayList<>();
    private android.widget.LinearLayout khungDanhSachCauHoiAi;
    private android.widget.LinearLayout khungTracNghiemAi;
    private MaterialButton btnChamDiemAi;
    private TextView tvKetQuaChamDiemAi;
    private boolean daChamDiemBaiLam = false;
    private boolean dangXuLyAi = false;
    private LichOnTapManager lichOnTapManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

        db = DatabaseHelper.getInstance(this);
        userId = DongBoFirebase.layUserIdHienTai(this);
        geminiHelper = new GeminiHelper();

        HocLieu extra = docHocLieuTuIntent();
        if (extra != null) {
            hocLieu = extra;
        } else {
            java.util.List<HocLieu> ds = db.layTatCaHocLieu();
            hocLieu = !ds.isEmpty() ? ds.get(0) : new HocLieu(
                    "HL01", "Học liệu", "CNTT", "Cơ bản", "PDF",
                    "", "", 0.0, false, "", ""
            );
        }

        anhXaView();
        hienThiThongTin();
        ghiNhanHocLieuDangDoc();
        khoiTaoPomodoroDialog();
        thietLapWebView();
        thietLapSuKien();
        khoiTaoTtsHelper();
        lichOnTapManager = new LichOnTapManager(this);
    }

    @SuppressWarnings("deprecation")
    private HocLieu docHocLieuTuIntent() {
        Intent intent = getIntent();
        if (intent == null) return null;

        Uri data = intent.getData();
        if (data != null) {
            String maTuUri = DieuHuongManHinh.parseMaHocLieuTuQr(data.toString());
            if (maTuUri != null && !maTuUri.isEmpty()) {
                HocLieu trongDb = db.layHocLieuTheoId(maTuUri);
                if (trongDb != null) {
                    return trongDb;
                } else {
                    return new HocLieu(maTuUri, "Học liệu " + maTuUri, "CNTT", "Cơ bản", "PDF", "", "", 0.0, false, "", "");
                }
            }
        }

        HocLieu result;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, HocLieu.class);
        } else {
            Object obj = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU);
            result = (obj instanceof HocLieu) ? (HocLieu) obj : null;
        }

        if (result != null) {
            if (result.getId() != null && !result.getId().trim().isEmpty()) {
                HocLieu trongDb = db.layHocLieuTheoId(result.getId());
                if (trongDb != null) {
                    return trongDb;
                }
            }
            return result;
        }

        String maHocLieu = intent.getStringExtra(DieuHuongManHinh.EXTRA_MA_HOC_LIEU);
        if (maHocLieu != null && !maHocLieu.trim().isEmpty()) {
            HocLieu trongDb = db.layHocLieuTheoId(maHocLieu.trim());
            if (trongDb != null) {
                return trongDb;
            } else {
                return new HocLieu(maHocLieu.trim(), "Học liệu " + maHocLieu.trim(), "CNTT", "Cơ bản", "PDF", "", "", 0.0, false, "", "");
            }
        }
        return null;
    }

    private void anhXaView() {
        btnQuayLai = findViewById(R.id.nutquaylai);
        btnYeuThich = findViewById(R.id.nutyeuthich);
        btnHoanThanh = findViewById(R.id.nuthoanthanh);
        tvTieuDe = findViewById(R.id.tieudehoclieu);
        tvNhanLoaiFile = findViewById(R.id.nhanloaifile);
        tvThoiGianPomodoro = findViewById(R.id.thoigianpomodoro);
        tvNhanPomodoro = findViewById(R.id.nhanpomodoro);
        tvNoiDungTomTatAi = findViewById(R.id.noidungtomtatai);
        btnTomTatAi = findViewById(R.id.nuttomtatai);
        btnTracNghiemAi = findViewById(R.id.nuttracnghiemai);
        webViewNoiDung = findViewById(R.id.trinhduyetnoidung);
        khungCho = findViewById(R.id.khungcho);
        edtGhiChu = findViewById(R.id.onhapghichu);

        int idKhungTracNghiem = getResources().getIdentifier("khungtracnghiemai", "id", getPackageName());
        if (idKhungTracNghiem != 0) {
            View v = findViewById(idKhungTracNghiem);
            if (v instanceof android.widget.LinearLayout) {
                khungTracNghiemAi = (android.widget.LinearLayout) v;
            }
        }
        int idDanhSachCauHoi = getResources().getIdentifier("danhsachcautracnghiem", "id", getPackageName());
        if (idDanhSachCauHoi != 0) {
            View v = findViewById(idDanhSachCauHoi);
            if (v instanceof android.widget.LinearLayout) {
                khungDanhSachCauHoiAi = (android.widget.LinearLayout) v;
            }
        }
        if (khungDanhSachCauHoiAi == null) {
            khungDanhSachCauHoiAi = khungTracNghiemAi;
        }
        int idBtnChamDiem = getResources().getIdentifier("nutchamdiemai", "id", getPackageName());
        if (idBtnChamDiem != 0) {
            View v = findViewById(idBtnChamDiem);
            if (v instanceof MaterialButton) {
                btnChamDiemAi = (MaterialButton) v;
            }
        }
        int idTvKetQua = getResources().getIdentifier("ketquachamdiemai", "id", getPackageName());
        if (idTvKetQua != 0) {
            View v = findViewById(idTvKetQua);
            if (v instanceof TextView) {
                tvKetQuaChamDiemAi = (TextView) v;
            }
        }
        if (khungDanhSachCauHoiAi == null && tvNoiDungTomTatAi != null && tvNoiDungTomTatAi.getParent() instanceof android.widget.LinearLayout) {
            android.widget.LinearLayout parent = (android.widget.LinearLayout) tvNoiDungTomTatAi.getParent();
            int idx = parent.indexOfChild(tvNoiDungTomTatAi);
            if (btnChamDiemAi == null) {
                btnChamDiemAi = new MaterialButton(this);
                btnChamDiemAi.setText("Chấm điểm trắc nghiệm");
                btnChamDiemAi.setVisibility(View.GONE);
                btnChamDiemAi.setEnabled(false);
                parent.addView(btnChamDiemAi, Math.min(idx + 1, parent.getChildCount()));
            }
            if (tvKetQuaChamDiemAi == null) {
                tvKetQuaChamDiemAi = new TextView(this);
                tvKetQuaChamDiemAi.setVisibility(View.GONE);
                tvKetQuaChamDiemAi.setPadding(0, 12, 0, 12);
                parent.addView(tvKetQuaChamDiemAi, Math.min(idx + 2, parent.getChildCount()));
            }
            khungDanhSachCauHoiAi = new android.widget.LinearLayout(this);
            khungDanhSachCauHoiAi.setOrientation(android.widget.LinearLayout.VERTICAL);
            khungDanhSachCauHoiAi.setVisibility(View.GONE);
            parent.addView(khungDanhSachCauHoiAi, Math.min(idx + 3, parent.getChildCount()));
        }
        if (btnChamDiemAi != null) {
            btnChamDiemAi.setEnabled(false);
        }
    }

    private void khoiTaoPomodoroDialog() {
        String maHocLieu = (hocLieu != null && hocLieu.getId() != null && !hocLieu.getId().trim().isEmpty())
                ? hocLieu.getId().trim()
                : "default";
        String tieuDe = nonNull(hocLieu != null ? hocLieu.getTieuDe() : null, "Học liệu");

        pomodoroDialog = new PomodoroDialog(this, maHocLieu, tieuDe, new PomodoroDialog.Listener() {
            @Override
            public void onStateChanged(long conLaiMs, long thoiLuongMs, String trangThai) {
                if (isFinishing() || isDestroyed()) return;
                capNhatGiaoDienPomodoro(conLaiMs, thoiLuongMs, trangThai);
            }

            @Override
            public void onFinished(long thoiLuongMs) {
                if (isFinishing() || isDestroyed()) return;
                capNhatGiaoDienPomodoro(0L, thoiLuongMs, PomodoroDialog.STATE_FINISHED);
            }
        });

        capNhatGiaoDienPomodoro(
                pomodoroDialog.getConLaiMs(),
                pomodoroDialog.getThoiLuongMs(),
                pomodoroDialog.getTrangThai()
        );
    }

    private void capNhatGiaoDienPomodoro(long conLaiMs, long thoiLuongMs, String trangThai) {
        if (tvThoiGianPomodoro != null) {
            tvThoiGianPomodoro.setText(PomodoroDialog.formatTime(conLaiMs));
        }
        if (tvNhanPomodoro != null) {
            long soPhut = Math.max(1L, thoiLuongMs / 60_000L);
            String nhanTrangThai;
            if (PomodoroDialog.STATE_RUNNING.equals(trangThai)) {
                nhanTrangThai = "Đang chạy";
            } else if (PomodoroDialog.STATE_PAUSED.equals(trangThai)) {
                nhanTrangThai = "Tạm dừng";
            } else if (PomodoroDialog.STATE_FINISHED.equals(trangThai)) {
                nhanTrangThai = "Hoàn thành";
            } else {
                nhanTrangThai = "Sẵn sàng";
            }
            tvNhanPomodoro.setText("Pomodoro " + soPhut + " phút · " + nhanTrangThai);
        }
    }
    private void batDauHoacChuyenTrangThaiPomodoro() {
        if (pomodoroDialog == null) return;

        boolean sapBatDau =
                !PomodoroDialog.STATE_RUNNING.equals(
                        pomodoroDialog.getTrangThai()
                );

        if (sapBatDau
                && !daHoiQuyenThongBaoPhienNay
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            boolean daCapQuyen = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;

            if (!daCapQuyen) {
                daHoiQuyenThongBaoPhienNay = true;

                xinQuyenThongBaoLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS
                );
            } else {
                daHoiQuyenThongBaoPhienNay = true;
            }
        }

        pomodoroDialog.toggle(this);
    }

    private void hienThiThongTin() {
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Chi tiết học liệu");
        String theLoai = nonNull(hocLieu.getTheLoai(), "PDF");

        tvTieuDe.setText(tieuDe);
        if (tvNhanLoaiFile != null) {
            tvNhanLoaiFile.setText(theLoai + " · WebView");
            tvNhanLoaiFile.setVisibility(View.GONE);
        }
        if (tvNoiDungTomTatAi != null) {
            tvNoiDungTomTatAi.setText("");
            tvNoiDungTomTatAi.setVisibility(View.GONE);
        }

        TienDoCaNhan td = db.layTienDo(userId, hocLieu.getId());
        if (td != null) {
            hocLieu.setYeuThich(td.isYeuThich());
            if (edtGhiChu != null && td.getGhiChu() != null && !td.getGhiChu().isEmpty()) {
                edtGhiChu.setText(td.getGhiChu());
            }
        } else {
            hocLieu.setYeuThich(false);
        }

        capNhatTrangThaiYeuThich();
        capNhatNhanNutHoanThanh();
    }

    private void ghiNhanHocLieuDangDoc() {
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            return;
        }
        String ma = hocLieu.getId().trim();
        HocLieuGanNhatHelper.luuHocLieuGanNhat(this, ma);

        TienDoCaNhan td = db.layTienDo(userId, ma);
        int phanTramHienTai = (td != null) ? td.getPhanTramDoc() : 0;
        if (phanTramHienTai <= 0) {
            luuTienDoCaNhan(hocLieu.isYeuThich(), 20);
        } else {
            // Cập nhật lại mốc capNhatLuc để đồng bộ thứ tự đọc gần nhất
            luuTienDoCaNhan(hocLieu.isYeuThich(), phanTramHienTai);
        }
    }

    private boolean laHocLieuDaHoanThanh() {
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            return false;
        }
        String currentUserId = DongBoFirebase.layUserIdHienTai(this);
        Set<String> dsMaHoanThanh = BaoCaoTienDoHelper.layTapMaHoanThanhTheoUser(this, currentUserId);
        return dsMaHoanThanh.contains(hocLieu.getId().trim());
    }

    private void capNhatNhanNutHoanThanh() {
        if (btnHoanThanh == null) return;
        if (laHocLieuDaHoanThanh()) {
            btnHoanThanh.setText("Đã hoàn thành (Bỏ đánh dấu)");
        } else {
            btnHoanThanh.setText("Đánh dấu hoàn thành");
        }
    }

    private void thietLapWebView() {
        WebSettings settings = webViewNoiDung.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);

        webViewNoiDung.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                khungCho.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                khungCho.setVisibility(View.GONE);
            }
        });

        String duongDan = hocLieu.getDuongDan();
        if (duongDan != null && (duongDan.startsWith("http://") || duongDan.startsWith("https://"))) {
            webViewNoiDung.loadUrl(duongDan);
        } else if (duongDan != null && (duongDan.startsWith("content://") || duongDan.startsWith("file://"))) {
            khungCho.setVisibility(View.GONE);
            String html = "<html><body style='font-family:sans-serif;padding:16px;color:#334155;'>"
                    + "<h3>Tài liệu đính kèm từ thiết bị</h3>"
                    + "<p><b>Tên:</b> " + nonNull(hocLieu.getTieuDe(), "Học liệu") + "</p>"
                    + "<p><b>Đường dẫn file:</b> " + duongDan + "</p>"
                    + "<p>Bấm nút <b>Trình duyệt</b> bên dưới để mở bằng ứng dụng đọc file trên máy.</p>"
                    + "</body></html>";
            webViewNoiDung.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        } else {
            khungCho.setVisibility(View.GONE);
            String html = "<html><body style='font-family:sans-serif;padding:16px;color:#334155;'>"
                    + "<h3>" + nonNull(hocLieu.getTieuDe(), "Học liệu") + "</h3>"
                    + "<p>" + nonNull(hocLieu.getMoTa(), "Chưa có đường dẫn xem trước.") + "</p>"
                    + "</body></html>";
            webViewNoiDung.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
        }
    }

    private void thietLapSuKien() {
        btnQuayLai.setOnClickListener(v -> finish());

        btnYeuThich.setOnClickListener(v -> {
            hocLieu.setYeuThich(!hocLieu.isYeuThich());
            luuTienDoCaNhan(hocLieu.isYeuThich(), laHocLieuDaHoanThanh() ? 100 : 50);
            capNhatTrangThaiYeuThich();
            Toast.makeText(
                    this,
                    hocLieu.isYeuThich() ? "Đã thêm vào yêu thích" : "Đã bỏ khỏi yêu thích",
                    Toast.LENGTH_SHORT
            ).show();
        });

        if (btnHoanThanh != null) {
            btnHoanThanh.setOnClickListener(v -> chuyenTrangThaiHoanThanhCuaHocLieuHienTai());
        }

        View nutPomodoro = findViewById(R.id.nutpomodoro);
        if (nutPomodoro != null) {
            nutPomodoro.setOnClickListener(v -> batDauHoacChuyenTrangThaiPomodoro());
        }
        View nutMenuPomodoro = findViewById(R.id.nutmenupomodoro);
        if (nutMenuPomodoro != null) {
            nutMenuPomodoro.setOnClickListener(v -> {
                if (pomodoroDialog != null) {
                    pomodoroDialog.hienThiMenuDieuKhien(ChiTietHocLieuActivity.this);
                }
            });
        }

        findViewById(R.id.nutdocto).setOnClickListener(v -> docToNoiDung());

        findViewById(R.id.nuttrinhduyet).setOnClickListener(v -> moTrinhDuyetNgoai());

        findViewById(R.id.nutemail).setOnClickListener(v -> guiEmailChiaSe());

        findViewById(R.id.nutlichon).setOnClickListener(v -> moHopThoaiDatLichOnTap());

        findViewById(R.id.nutmaqr).setOnClickListener(v -> hienThiMaQrHocLieu());

        btnTomTatAi.setOnClickListener(v -> goiTomTatGemini());

        btnTracNghiemAi.setOnClickListener(v -> goiTaoTracNghiemGemini());
        if (btnChamDiemAi != null) {
            btnChamDiemAi.setOnClickListener(v -> chamDiemBaiTracNghiem());
        }
    }

    private void hienThiMaQrHocLieu() {
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            Toast.makeText(this, "Không xác định được mã học liệu để tạo QR", Toast.LENGTH_SHORT).show();
            return;
        }

        String maId = hocLieu.getId().trim();
        String payload = "edutier://hoclieu/" + maId;
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");

        android.graphics.Bitmap qrBitmap = null;
        try {
            com.journeyapps.barcodescanner.BarcodeEncoder barcodeEncoder = new com.journeyapps.barcodescanner.BarcodeEncoder();
            qrBitmap = barcodeEncoder.encodeBitmap(payload, com.google.zxing.BarcodeFormat.QR_CODE, 500, 500);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (qrBitmap == null) {
            Toast.makeText(this, "Không thể tạo mã QR", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_qr_hoc_lieu, null);
        TextView tvSubTitle = dialogView.findViewById(R.id.tvQrDialogSubTitle);
        ImageView ivQr = dialogView.findViewById(R.id.ivQrCode);
        TextView tvPayload = dialogView.findViewById(R.id.tvQrDialogPayload);
        MaterialButton btnSaoChep = dialogView.findViewById(R.id.btnSaoChepQr);
        MaterialButton btnDong = dialogView.findViewById(R.id.btnDongQr);

        if (tvSubTitle != null) tvSubTitle.setText(tieuDe);
        if (ivQr != null) ivQr.setImageBitmap(qrBitmap);
        if (tvPayload != null) tvPayload.setText(payload);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        if (btnSaoChep != null) {
            btnSaoChep.setOnClickListener(v -> {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                if (clipboard != null) {
                    android.content.ClipData clip = android.content.ClipData.newPlainText("Mã QR Học Liệu", payload);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(this, "Đã sao chép mã/link QR vào bộ nhớ tạm", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnDong != null) {
            btnDong.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    public void chuyenTrangThaiHoanThanhCuaHocLieuHienTai() {
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            Toast.makeText(this, "Không xác định được mã học liệu", Toast.LENGTH_SHORT).show();
            return;
        }

        userId = DongBoFirebase.layUserIdHienTai(this);
        String linhVuc = nonNull(hocLieu.getLinhVuc(), "CNTT").trim();
        String mucDo = nonNull(hocLieu.getMucDo(), "Trung bình").trim();

        int[] macDinh = layMacDinhMucDo(linhVuc, mucDo);
        SharedPreferences prefs = BaoCaoTienDoHelper.layPrefsHoanThanhTheoUser(this, userId);
        String prefix = (linhVuc + "_" + mucDo).toLowerCase(Locale.ROOT).replace(" ", "_");

        int tongSoBai = prefs.getInt(prefix + "_tong", macDinh[1]);
        int soBaiDaHoanThanh = Math.min(
                prefs.getInt(prefix + "_hoan_thanh", macDinh[0]),
                tongSoBai
        );

        Set<String> dsMaHoanThanh = BaoCaoTienDoHelper.layTapMaHoanThanhTheoUser(this, userId);
        boolean daHoanThanh = dsMaHoanThanh.contains(hocLieu.getId().trim());

        DanhSachHocLieuActivity.chuyenTrangThaiHoanThanhHocLieu(
                this,
                hocLieu,
                tongSoBai,
                soBaiDaHoanThanh
        );

        capNhatNhanNutHoanThanh();
        luuTienDoCaNhan(hocLieu.isYeuThich(), laHocLieuDaHoanThanh() ? 100 : 50);

        if (!daHoanThanh && soBaiDaHoanThanh >= tongSoBai && tongSoBai > 0) {
            Toast.makeText(this, "Mức độ này đã hoàn thành tối đa (" + tongSoBai + "/" + tongSoBai + ")", Toast.LENGTH_SHORT).show();
        }
    }

    private int[] layMacDinhMucDo(String linhVuc, String mucDo) {
        if ("Toán ứng dụng".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{14, 15};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{5, 15};
            return new int[]{0, 10};
        }
        if ("Ngoại ngữ".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{18, 18};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{14, 18};
            return new int[]{3, 12};
        }
        if ("Kinh tế".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{15, 15};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{9, 16};
            return new int[]{0, 12};
        }
        if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{18, 18};
        if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{14, 20};
        return new int[]{0, 10};
    }

    private void goiTomTatGemini() {
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");
        if (dangXuLyAi) {
            Toast.makeText(this, "Đang xử lý yêu cầu AI, vui lòng đợi.", Toast.LENGTH_SHORT).show();
            return;
        }

        String noiDung = layNoiDungGuiAi();
        if (noiDung.isEmpty()) {
            String thongBaoThieu = "Học liệu chưa có nội dung văn bản hoặc ghi chú hợp lệ để tóm tắt.";
            tvNoiDungTomTatAi.setText(thongBaoThieu);
            Toast.makeText(this, thongBaoThieu, Toast.LENGTH_LONG).show();
            return;
        }

        datTrangThaiDangXuLyAi(true, "Đang tóm tắt nội dung học liệu bằng Gemini...");
        geminiHelper.tomTatHocLieu(tieuDe, noiDung, new GeminiHelper.AiCallback() {
            @Override
            public void onSuccess(String resultText) {
                if (isFinishing() || isDestroyed()) return;
                datTrangThaiDangXuLyAi(false, null);
                if (tvNoiDungTomTatAi != null) {
                    tvNoiDungTomTatAi.setText(dinhDangVanBanAi(resultText));
                    tvNoiDungTomTatAi.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                datTrangThaiDangXuLyAi(false, null);
                String thongBao = dinhDangVanBanAi(errorMessage);
                if (tvNoiDungTomTatAi != null) {
                    tvNoiDungTomTatAi.setText(thongBao);
                    tvNoiDungTomTatAi.setVisibility(View.VISIBLE);
                }

                Toast.makeText(ChiTietHocLieuActivity.this, thongBao, Toast.LENGTH_LONG).show();
            }
        });
    }
    private void xoaDuLieuDeCu() {
        danhSachCauHoiHienTai.clear();
        danhSachRadioGroupCauHoi.clear();
        danhSachPhanHoiCauHoi.clear();
        daChamDiemBaiLam = false;
        if (khungDanhSachCauHoiAi != null) {
            khungDanhSachCauHoiAi.removeAllViews();
        }
        if (khungTracNghiemAi != null) {
            khungTracNghiemAi.setVisibility(View.GONE);
        }
        if (tvKetQuaChamDiemAi != null) {
            tvKetQuaChamDiemAi.setText("");
            tvKetQuaChamDiemAi.setVisibility(View.GONE);
        }
        if (btnChamDiemAi != null) {
            btnChamDiemAi.setEnabled(false);
            btnChamDiemAi.setVisibility(View.GONE);
        }
    }

    private void goiTaoTracNghiemGemini() {
        if (dangXuLyAi) {
            Toast.makeText(this, "Đang xử lý yêu cầu AI, vui lòng đợi.", Toast.LENGTH_SHORT).show();
            return;
        }

        String noiDung = layNoiDungGuiAi();
        if (noiDung.isEmpty()) {
            Toast.makeText(
                    this,
                    "Học liệu chưa có nội dung văn bản hoặc ghi chú hợp lệ để tạo trắc nghiệm.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");
        xoaDuLieuDeCu();
        datTrangThaiDangXuLyAi(true, "Đang tạo 5 câu trắc nghiệm bằng Gemini...");

        geminiHelper.tao5CauTracNghiem(tieuDe, noiDung, new GeminiHelper.TracNghiemCallback() {
            @Override
            public void onSuccess(java.util.List<GeminiHelper.CauHoiTracNghiem> dsCauHoi) {
                if (isFinishing() || isDestroyed()) return;
                if (dsCauHoi == null || dsCauHoi.size() != GeminiHelper.SO_CAU_TRAC_NGHIEM) {
                    xoaDuLieuDeCu();
                    datTrangThaiDangXuLyAi(false, null);
                    Toast.makeText(
                            ChiTietHocLieuActivity.this,
                            "Dữ liệu trắc nghiệm trả về chưa đủ 5 câu hỏi hợp lệ.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }
                danhSachCauHoiHienTai.addAll(dsCauHoi);
                hienThiDanhSachCauHoiTracNghiem(danhSachCauHoiHienTai);
                datTrangThaiDangXuLyAi(false, null);
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                xoaDuLieuDeCu();
                datTrangThaiDangXuLyAi(false, null);
                Toast.makeText(
                        ChiTietHocLieuActivity.this,
                        dinhDangVanBanAi(errorMessage),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }

    private void hienThiDanhSachCauHoiTracNghiem(java.util.List<GeminiHelper.CauHoiTracNghiem> dsCauHoi) {
        danhSachRadioGroupCauHoi.clear();
        danhSachPhanHoiCauHoi.clear();

        if (khungDanhSachCauHoiAi == null) {
            return;
        }

        khungDanhSachCauHoiAi.removeAllViews();
        String[] keys = {"A", "B", "C", "D"};

        for (int i = 0; i < dsCauHoi.size(); i++) {
            GeminiHelper.CauHoiTracNghiem q = dsCauHoi.get(i);

            android.widget.LinearLayout itemLayout = new android.widget.LinearLayout(this);
            itemLayout.setOrientation(android.widget.LinearLayout.VERTICAL);
            itemLayout.setPadding(0, 12, 0, 12);

            TextView tvCau = new TextView(this);
            tvCau.setText("Câu " + (i + 1) + ": " + nonNull(q.getCauHoi(), ""));
            tvCau.setPadding(0, 0, 0, 6);
            itemLayout.addView(tvCau);

            android.widget.RadioGroup rg = new android.widget.RadioGroup(this);
            rg.setOrientation(android.widget.RadioGroup.VERTICAL);

            for (String key : keys) {
                android.widget.RadioButton rb = new android.widget.RadioButton(this);
                rb.setText(key + ". " + nonNull(q.layNoiDungLuaChon(key), ""));
                rb.setTag(key);
                rg.addView(rb);
            }

            itemLayout.addView(rg);
            danhSachRadioGroupCauHoi.add(rg);

            TextView tvPhanHoi = new TextView(this);
            tvPhanHoi.setVisibility(View.GONE);
            tvPhanHoi.setPadding(0, 6, 0, 0);
            itemLayout.addView(tvPhanHoi);
            danhSachPhanHoiCauHoi.add(tvPhanHoi);

            khungDanhSachCauHoiAi.addView(itemLayout);
        }

        khungDanhSachCauHoiAi.setVisibility(View.VISIBLE);
        if (khungTracNghiemAi != null) {
            khungTracNghiemAi.setVisibility(View.VISIBLE);
        }
        if (btnChamDiemAi != null) {
            btnChamDiemAi.setVisibility(View.VISIBLE);
            btnChamDiemAi.setEnabled(!dangXuLyAi && !daChamDiemBaiLam);
        }
    }

    public void chamDiemBaiTracNghiem() {
        if (daChamDiemBaiLam) {
            Toast.makeText(this, "Bài làm đã được chấm điểm.", Toast.LENGTH_SHORT).show();
            return;
        }

        int soCau = danhSachCauHoiHienTai.size();
        if (soCau == 0
                || danhSachRadioGroupCauHoi.size() != soCau
                || danhSachPhanHoiCauHoi.size() != soCau) {
            Toast.makeText(this, "Chưa có đề trắc nghiệm hợp lệ để chấm điểm.", Toast.LENGTH_SHORT).show();
            return;
        }

        java.util.List<String> dapAnNguoiDung = new java.util.ArrayList<>(soCau);
        java.util.List<Integer> cauChuaTraLoi = new java.util.ArrayList<>();

        for (int i = 0; i < soCau; i++) {
            android.widget.RadioGroup rg = danhSachRadioGroupCauHoi.get(i);
            if (rg == null) {
                cauChuaTraLoi.add(i + 1);
                dapAnNguoiDung.add("");
                continue;
            }
            int checkedId = rg.getCheckedRadioButtonId();
            if (checkedId == -1) {
                cauChuaTraLoi.add(i + 1);
                dapAnNguoiDung.add("");
                continue;
            }
            View selectedView = rg.findViewById(checkedId);
            Object tag = selectedView != null ? selectedView.getTag() : null;
            String luaChon = tag != null ? tag.toString().trim().toUpperCase(Locale.ROOT) : "";
            if (!"A".equals(luaChon) && !"B".equals(luaChon) && !"C".equals(luaChon) && !"D".equals(luaChon)) {
                cauChuaTraLoi.add(i + 1);
                dapAnNguoiDung.add("");
            } else {
                dapAnNguoiDung.add(luaChon);
            }
        }

        if (!cauChuaTraLoi.isEmpty()) {
            StringBuilder dsCau = new StringBuilder();
            for (int idx = 0; idx < cauChuaTraLoi.size(); idx++) {
                if (idx > 0) dsCau.append(", ");
                dsCau.append(cauChuaTraLoi.get(idx));
            }
            Toast.makeText(
                    this,
                    "Vui lòng trả lời đủ các câu. Còn thiếu: câu " + dsCau,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int soCauDung = 0;
        for (int i = 0; i < soCau; i++) {
            GeminiHelper.CauHoiTracNghiem q = danhSachCauHoiHienTai.get(i);
            String chon = dapAnNguoiDung.get(i);
            String dung = q.getDapAnDung() != null ? q.getDapAnDung().trim().toUpperCase(Locale.ROOT) : "";
            boolean isDung = !dung.isEmpty() && chon.equals(dung);
            if (isDung) {
                soCauDung++;
            }

            TextView tvPhanHoi = danhSachPhanHoiCauHoi.get(i);
            if (tvPhanHoi != null) {
                StringBuilder sb = new StringBuilder();
                sb.append(isDung ? "Đúng" : "Sai")
                        .append(" · Đáp án đúng: ").append(dung);
                String ndDung = q.layNoiDungLuaChon(dung);
                if (!ndDung.isEmpty()) {
                    sb.append(" (").append(ndDung).append(")");
                }
                if (q.getGiaiThich() != null && !q.getGiaiThich().trim().isEmpty()) {
                    sb.append("\nGiải thích: ").append(q.getGiaiThich().trim());
                }
                tvPhanHoi.setText(sb.toString());
                tvPhanHoi.setVisibility(View.VISIBLE);
            }

            android.widget.RadioGroup rg = danhSachRadioGroupCauHoi.get(i);
            for (int j = 0; j < rg.getChildCount(); j++) {
                rg.getChildAt(j).setEnabled(false);
            }
            rg.setEnabled(false);
        }

        double diem = Math.min(10.0, (soCauDung * 10.0) / 5.0);
        daChamDiemBaiLam = true;
        if (btnChamDiemAi != null) {
            btnChamDiemAi.setEnabled(false);
        }
        if (tvKetQuaChamDiemAi != null) {
            tvKetQuaChamDiemAi.setText(
                    String.format(Locale.ROOT, "Kết quả: %d/%d câu đúng · Điểm: %.1f/10", soCauDung, soCau, diem)
            );
            tvKetQuaChamDiemAi.setVisibility(View.VISIBLE);
        }
    }



    private void hienThiHopThoaiTracNghiem(String noiDungCauHoi) {
        new AlertDialog.Builder(this)
                .setTitle("5 câu trắc nghiệm từ Gemini")
                .setMessage(noiDungCauHoi)
                .setPositiveButton("Đưa vào khung AI", (dialog, which) -> {
                    if (tvNoiDungTomTatAi != null) {
                        tvNoiDungTomTatAi.setText(noiDungCauHoi);
                        tvNoiDungTomTatAi.setVisibility(View.VISIBLE);
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private String dinhDangVanBanAi(String raw) {
        if (raw == null) {
            return "";
        }

        String formatted = raw.replace("👉", "").replace("`", "");
        formatted = formatted.replaceAll("\\*\\*(.+?)\\*\\*", "\"$1\"");
        formatted = formatted.replaceAll("(?m)^\"((?:Ý chính|Tóm tắt|Câu\\s*\\d+)[^\"\\n]*)\"(:?)", "$1$2");
        formatted = formatted.replaceAll("(?m)^([ \\t]*(?:[-*][ \\t]+)?)\"([^\"\\n:]+:)\"", "$1$2");
        formatted = formatted.replaceAll("(?im)\"?(Đáp án đúng\\s*:)\"?", "$1");
        formatted = formatted.replaceAll("(?im)(Đáp án đúng:\\s*)\"([^\"]+)\"", "$1$2");
        formatted = formatted.replaceAll("(?<=\\p{Lu})\"(?=\\s|[.,!?;:]|$)", "");
        formatted = formatted.replaceAll("(?m)(?<!\\*)\\*(?!\\*)", "");
        formatted = formatted.replaceAll("(?m)^([ \\t]*)\\*[ \\t]+", "$1- ");
        formatted = formatted.replaceAll("(?m)^[ \\t]*-{3,}[ \\t]*$", "");
        formatted = formatted.replace("---", "\n\n");
        formatted = formatted.replaceAll("\\r\\n?", "\n");
        formatted = formatted.replaceAll("\\n{3,}", "\n\n");
        return formatted.trim();
    }

    private boolean laChiCoDuongDanKhongCoNoiDung(String text) {
        if (text == null) return true;
        String s = text.trim();
        if (s.isEmpty()) return true;
        String lower = s.toLowerCase(Locale.ROOT);
        return (lower.startsWith("http://") || lower.startsWith("https://")) && !s.contains(" ");
    }

    private String layNoiDungGuiAi() {
        String moTa = hocLieu != null && hocLieu.getMoTa() != null ? hocLieu.getMoTa().trim() : "";
        String ghiChu = (edtGhiChu != null && edtGhiChu.getText() != null)
                ? edtGhiChu.getText().toString().trim()
                : "";

        boolean moTaHopLe = !moTa.isEmpty() && !laChiCoDuongDanKhongCoNoiDung(moTa);
        boolean ghiChuHopLe = !ghiChu.isEmpty() && !laChiCoDuongDanKhongCoNoiDung(ghiChu);

        if (moTaHopLe && ghiChuHopLe) {
            return moTa + "\nGhi chú thêm: " + ghiChu;
        }
        if (moTaHopLe) {
            return moTa;
        }
        if (ghiChuHopLe) {
            return ghiChu;
        }
        return "";
    }

    private void datTrangThaiDangXuLyAi(boolean dangChay, String thongBaoTam) {
        dangXuLyAi = dangChay;
        btnTomTatAi.setEnabled(!dangChay);
        btnTracNghiemAi.setEnabled(!dangChay);
        if (btnChamDiemAi != null) {
            boolean coDeHopLe = !dangChay
                    && !daChamDiemBaiLam
                    && danhSachCauHoiHienTai.size() == GeminiHelper.SO_CAU_TRAC_NGHIEM
                    && danhSachRadioGroupCauHoi.size() == GeminiHelper.SO_CAU_TRAC_NGHIEM;
            btnChamDiemAi.setEnabled(coDeHopLe);
        }
        if (dangChay && thongBaoTam != null && tvNoiDungTomTatAi != null) {
            tvNoiDungTomTatAi.setText(thongBaoTam);
            tvNoiDungTomTatAi.setVisibility(View.VISIBLE);
        }
    }

    private void luuTienDoCaNhan(boolean yeuThich, int phanTram) {
        if (hocLieu == null || hocLieu.getId() == null) return;
        String ghiChu = (edtGhiChu != null && edtGhiChu.getText() != null)
                ? edtGhiChu.getText().toString().trim()
                : "";
        TienDoCaNhan td = db.layTienDo(userId, hocLieu.getId());
        if (td == null) {
            td = new TienDoCaNhan(userId, hocLieu.getId(), yeuThich, phanTram, ghiChu);
        } else {
            td.setYeuThich(yeuThich);
            td.setPhanTramDoc(phanTram);
            td.setGhiChu(ghiChu);
        }
        db.luuTienDo(td);
        DongBoFirebase.dayTienDoLenMay(this, td);
    }

    public void capNhatDanhGia(double diemMoi) {
        if (hocLieu == null || hocLieu.getId() == null) return;
        hocLieu.setDiemDanhGia(diemMoi);
        db.capNhatDiemDanhGia(hocLieu.getId(), diemMoi);
        DongBoFirebase.dayHocLieuLenMay(this, hocLieu);
    }

    private void capNhatTrangThaiYeuThich() {
        if (hocLieu.isYeuThich()) {
            btnYeuThich.setImageResource(R.drawable.ic_heart_filled);
            ImageViewCompat.setImageTintList(
                    btnYeuThich,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.rose))
            );
        } else {
            btnYeuThich.setImageResource(R.drawable.ic_heart_outline);
            ImageViewCompat.setImageTintList(
                    btnYeuThich,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.text_secondary))
            );
        }
    }

    private void khoiTaoTtsHelper() {
        View nutDocTo = findViewById(R.id.nutdocto);
        if (nutDocTo != null) {
            nutDocTo.setEnabled(false);
        }

        ttsHelper = new TtsHelper(this, new TtsHelper.Listener() {
            @Override
            public void onReadyChanged(boolean ready) {
                if (nutDocTo != null) {
                    nutDocTo.setEnabled(ready);
                }
            }

            @Override
            public void onSpeakingChanged(boolean speaking) {
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                Toast.makeText(ChiTietHocLieuActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void docToNoiDung() {
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");
        String tomTat = tvNoiDungTomTatAi != null ? tvNoiDungTomTatAi.getText().toString().trim() : "";
        String moTa = nonNull(hocLieu.getMoTa(), "");
        String ghiChu = (edtGhiChu != null && edtGhiChu.getText() != null)
                ? edtGhiChu.getText().toString().trim() : "";

        StringBuilder sb = new StringBuilder(tieuDe);
        if (!moTa.isEmpty() && !tomTat.contains(moTa)) {
            sb.append(". ").append(moTa);
        }
        if (!tomTat.isEmpty()) {
            sb.append(". ").append(tomTat);
        }
        if (!ghiChu.isEmpty()) {
            sb.append(". Ghi chú: ").append(ghiChu);
        }

        String noiDung = sb.toString();
        if (ttsHelper != null && ttsHelper.isReady()) {
            if (ttsHelper.isSpeaking()) {
                ttsHelper.stop();
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, "Đã dừng đọc: " + tieuDe, Toast.LENGTH_SHORT).show();
                }
            } else {
                ttsHelper.speak(noiDung);
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, "Đang đọc: " + tieuDe, Toast.LENGTH_SHORT).show();
                }
            }
        } else if (!isFinishing() && !isDestroyed()) {
            Toast.makeText(this, "Bộ đọc tiếng Việt chưa sẵn sàng", Toast.LENGTH_SHORT).show();
        }
    }

    private void moTrinhDuyetNgoai() {
        String url = hocLieu.getDuongDan();
        if (url == null || url.trim().isEmpty()) {
            Toast.makeText(this, "Học liệu chưa có đường dẫn", Toast.LENGTH_SHORT).show();
            return;
        }
        String urlChuan = url.trim();
        Uri uri = Uri.parse(urlChuan);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (urlChuan.startsWith("content://") || urlChuan.startsWith("file://")) {
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            String mimeType = getContentResolver().getType(uri);
            if (mimeType != null && !mimeType.trim().isEmpty()) {
                intent.setDataAndType(uri, mimeType);
            }
        }
        try {
            if (urlChuan.startsWith("content://") || urlChuan.startsWith("file://")) {
                startActivity(Intent.createChooser(intent, "Mở học liệu"));
            } else if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "Không tìm thấy ứng dụng phù hợp", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở tài liệu bằng ứng dụng ngoài", Toast.LENGTH_SHORT).show();
        }
    }

    private void guiEmailChiaSe() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Chia sẻ học liệu EduTier: " + nonNull(hocLieu.getTieuDe(), ""));
        intent.putExtra(Intent.EXTRA_TEXT, nonNull(hocLieu.getMoTa(), "") + "\n" + nonNull(hocLieu.getDuongDan(), ""));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Không tìm thấy ứng dụng email", Toast.LENGTH_SHORT).show();
        }
    }
    private void moHopThoaiDatLichOnTap() {
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            Toast.makeText(this, "Không xác định được mã học liệu để đặt lịch.", Toast.LENGTH_SHORT).show();
            return;
        }

        Calendar lichHienTai = Calendar.getInstance();
        lichHienTai.add(Calendar.MINUTE, 5);

        int namMacDinh = lichHienTai.get(Calendar.YEAR);
        int thangMacDinh = lichHienTai.get(Calendar.MONTH);
        int ngayMacDinh = lichHienTai.get(Calendar.DAY_OF_MONTH);
        int gioMacDinh = lichHienTai.get(Calendar.HOUR_OF_DAY);
        int phutMacDinh = lichHienTai.get(Calendar.MINUTE);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    TimePickerDialog timePickerDialog = new TimePickerDialog(
                            ChiTietHocLieuActivity.this,
                            (timeView, hourOfDay, minute) -> {
                                Calendar thoiGianChon = Calendar.getInstance();
                                thoiGianChon.set(Calendar.YEAR, year);
                                thoiGianChon.set(Calendar.MONTH, month);
                                thoiGianChon.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                                thoiGianChon.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                thoiGianChon.set(Calendar.MINUTE, minute);
                                thoiGianChon.set(Calendar.SECOND, 0);
                                thoiGianChon.set(Calendar.MILLISECOND, 0);

                                long thoiGianChonMillis = thoiGianChon.getTimeInMillis();
                                if (thoiGianChonMillis <= System.currentTimeMillis()) {
                                    Toast.makeText(
                                            ChiTietHocLieuActivity.this,
                                            "Vui lòng chọn ngày và giờ ôn tập ở tương lai.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                    return;
                                }

                                xacNhanVaDatLichOnTap(thoiGianChonMillis);
                            },
                            gioMacDinh,
                            phutMacDinh,
                            true
                    );
                    timePickerDialog.show();
                },
                namMacDinh,
                thangMacDinh,
                ngayMacDinh
        );
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000L);
        datePickerDialog.show();
    }

    private void xacNhanVaDatLichOnTap(long thoiGianOnTapMillis) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean daCapQuyen = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;

            if (!daCapQuyen) {
                thoiGianLichChoXinQuyenMillis = thoiGianOnTapMillis;
                daHoiQuyenThongBaoPhienNay = true;
                xinQuyenThongBaoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
        }

        thucHienLuuLichOnTap(thoiGianOnTapMillis);
    }

    private void thucHienLuuLichOnTap(long thoiGianOnTapMillis) {
        if (lichOnTapManager == null) {
            lichOnTapManager = new LichOnTapManager(this);
        }
        if (hocLieu == null || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            Toast.makeText(this, "Không tìm thấy thông tin học liệu.", Toast.LENGTH_SHORT).show();
            return;
        }

        String maHocLieu = hocLieu.getId().trim();
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");
        String moTa = hocLieu.getMoTa() != null ? hocLieu.getMoTa().trim() : "";

        int trangThai = lichOnTapManager.taoLichOnTapKemTrangThai(
                maHocLieu,
                tieuDe,
                moTa,
                thoiGianOnTapMillis
        );

        String thoiGianDinhDang = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date(thoiGianOnTapMillis));

        if (trangThai == LichOnTapManager.LOAI_BAO_THUC_CHINH_XAC
                || trangThai == LichOnTapManager.LOAI_BAO_THUC_KHONG_CHINH_XAC) {
            String ghiChuCheDo = (trangThai == LichOnTapManager.LOAI_BAO_THUC_KHONG_CHINH_XAC)
                    ? "\n(Lưu ý: chế độ báo thức linh hoạt)"
                    : "";
            new AlertDialog.Builder(this)
                    .setTitle("Đã đặt lịch ôn tập")
                    .setMessage("Đã hẹn nhắc ôn tập \"" + tieuDe + "\" lúc " + thoiGianDinhDang + "." + ghiChuCheDo)
                    .setPositiveButton("Thêm vào Google Calendar", (dialog, which) ->
                            themLichOnTapVaoCalendar(tieuDe, moTa, thoiGianOnTapMillis))
                    .setNegativeButton("Đóng", null)
                    .show();
        } else {
            Toast.makeText(
                    this,
                    "Không thể đặt lịch ôn tập. Vui lòng kiểm tra lại thời gian.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void themLichOnTapVaoCalendar(String tieuDe, String moTa, long batDauMillis) {
        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, "Ôn tập: " + tieuDe)
                .putExtra(CalendarContract.Events.DESCRIPTION, moTa.isEmpty() ? "Lịch ôn tập học liệu EduTier" : moTa)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, batDauMillis)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, batDauMillis + 30 * 60 * 1000L);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Không tìm thấy ứng dụng Lịch", Toast.LENGTH_SHORT).show();
        }
    }

    private static String nonNull(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (hocLieu != null && hocLieu.getId() != null && edtGhiChu != null) {
            String ghiChu = edtGhiChu.getText() != null ? edtGhiChu.getText().toString().trim() : "";
            TienDoCaNhan cu = db.layTienDo(userId, hocLieu.getId());
            if (cu != null && !ghiChu.equals(cu.getGhiChu())) {
                luuTienDoCaNhan(cu.isYeuThich(), cu.getPhanTramDoc());
            }
        }
        if (pomodoroDialog != null) {
            pomodoroDialog.luuTrangThai();
        }
        if (ttsHelper != null && !isChangingConfigurations()) {
            ttsHelper.stop();
        }
    }

    @Override
    protected void onDestroy() {
        if (pomodoroDialog != null) {
            pomodoroDialog.release();
            pomodoroDialog = null;
        }
        if (ttsHelper != null) {
            ttsHelper.release();
            ttsHelper = null;
        }
        super.onDestroy();
    }
}