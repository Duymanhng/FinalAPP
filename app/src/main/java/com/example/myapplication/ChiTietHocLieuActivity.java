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

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;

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

    private final ActivityResultLauncher<String> xinQuyenThongBaoLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (!isGranted && !isFinishing() && !isDestroyed()) {
                            Toast.makeText(
                                    ChiTietHocLieuActivity.this,
                                    "Bạn chưa cấp quyền thông báo. Pomodoro vẫn có thể sử dụng.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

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
        SharedPreferences prefs = getSharedPreferences(PREFS_TIEN_DO_APP, MODE_PRIVATE);
        Set<String> dsMaHoanThanh = prefs.getStringSet(DanhSachHocLieuActivity.KEY_DS_HOAN_THANH, null);
        return dsMaHoanThanh != null && dsMaHoanThanh.contains(hocLieu.getId().trim());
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
            nutPomodoro.setOnLongClickListener(v -> {
                if (pomodoroDialog != null) {
                    pomodoroDialog.hienThiMenuDieuKhien(ChiTietHocLieuActivity.this);
                }
                return true;
            });
        }

        findViewById(R.id.nutdocto).setOnClickListener(v -> docToNoiDung());

        findViewById(R.id.nuttrinhduyet).setOnClickListener(v -> moTrinhDuyetNgoai());

        findViewById(R.id.nutemail).setOnClickListener(v -> guiEmailChiaSe());

        findViewById(R.id.nutlichon).setOnClickListener(v ->
                DieuHuongManHinh.moLichDoc(ChiTietHocLieuActivity.this)
        );

        findViewById(R.id.nutmaqr).setOnClickListener(v -> hienThiMaQrHocLieu());

        btnTomTatAi.setOnClickListener(v -> goiTomTatGemini());

        btnTracNghiemAi.setOnClickListener(v -> goiTaoTracNghiemGemini());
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

        String linhVuc = nonNull(hocLieu.getLinhVuc(), "CNTT").trim();
        String mucDo = nonNull(hocLieu.getMucDo(), "Trung bình").trim();

        int[] macDinh = layMacDinhMucDo(linhVuc, mucDo);
        SharedPreferences prefs = getSharedPreferences(PREFS_TIEN_DO_APP, MODE_PRIVATE);
        String prefix = (linhVuc + "_" + mucDo).toLowerCase(Locale.ROOT).replace(" ", "_");

        int tongSoBai = prefs.getInt(prefix + "_tong", macDinh[1]);
        int soBaiDaHoanThanh = Math.min(
                prefs.getInt(prefix + "_hoan_thanh", macDinh[0]),
                tongSoBai
        );

        Set<String> dsMaHoanThanh = new HashSet<>(
                prefs.getStringSet(DanhSachHocLieuActivity.KEY_DS_HOAN_THANH, new HashSet<>())
        );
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
        String noiDung = layNoiDungGuiAi();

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

    private void goiTaoTracNghiemGemini() {
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Học liệu");
        String noiDung = layNoiDungGuiAi();

        datTrangThaiDangXuLyAi(true, "Đang tạo 5 câu trắc nghiệm bằng Gemini...");
        geminiHelper.tao5CauTracNghiem(tieuDe, noiDung, new GeminiHelper.AiCallback() {
            @Override
            public void onSuccess(String resultText) {
                if (isFinishing() || isDestroyed()) return;
                datTrangThaiDangXuLyAi(false, null);
                hienThiHopThoaiTracNghiem(dinhDangVanBanAi(resultText));
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                datTrangThaiDangXuLyAi(false, null);
                String thongBao = dinhDangVanBanAi(errorMessage);
                Toast.makeText(ChiTietHocLieuActivity.this, thongBao, Toast.LENGTH_LONG).show();
            }
        });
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

    private String layNoiDungGuiAi() {
        String moTa = hocLieu.getMoTa();
        if (moTa != null && !moTa.trim().isEmpty()) {
            return moTa.trim();
        }
        String ghiChu = edtGhiChu != null && edtGhiChu.getText() != null
                ? edtGhiChu.getText().toString().trim()
                : "";
        if (!ghiChu.isEmpty()) {
            return ghiChu;
        }
        return nonNull(hocLieu.getDuongDan(), "Tài liệu học tập EduTier.");
    }

    private void datTrangThaiDangXuLyAi(boolean dangChay, String thongBaoTam) {
        btnTomTatAi.setEnabled(!dangChay);
        btnTracNghiemAi.setEnabled(!dangChay);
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
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Không tìm thấy trình duyệt phù hợp", Toast.LENGTH_SHORT).show();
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