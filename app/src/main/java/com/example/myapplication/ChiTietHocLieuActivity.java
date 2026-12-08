package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.android.material.button.MaterialButton;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private static final long POMODORO_DEFAULT_DURATION_MS = 5 * 60 * 1000L;
    private static final String PREFS_TIEN_DO_APP = "edutier_tien_do_hoc_lieu";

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
    private CountDownTimer pomodoroTimer;
    private long thoiLuongPhienPomodoroMs = POMODORO_DEFAULT_DURATION_MS;
    private long thoiGianConLaiMs = POMODORO_DEFAULT_DURATION_MS;
    private boolean dangChayPomodoro = false;
    private TextToSpeech textToSpeech;
    private boolean ttsSanSang = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

        geminiHelper = new GeminiHelper();

        HocLieu extra = docHocLieuTuIntent();
        hocLieu = extra != null ? extra : new HocLieu(
                "0",
                "Lập trình hướng đối tượng với Java",
                "CNTT",
                "Trung bình",
                "PDF",
                "12/11/2026",
                "42 trang",
                4.9,
                false,
                "https://example.com",
                "Tài liệu học tập EduTier."
        );

        anhXaView();
        hienThiThongTin();
        thietLapWebView();
        thietLapSuKien();
        khoiTaoTextToSpeech();
    }

    @SuppressWarnings("deprecation")
    private HocLieu docHocLieuTuIntent() {
        Intent intent = getIntent();
        if (intent == null) return null;

        HocLieu result;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            result = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, HocLieu.class);
        } else {
            Object obj = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU);
            result = (obj instanceof HocLieu) ? (HocLieu) obj : null;
        }

        if (result != null) {
            return result;
        }

        String maHocLieu = intent.getStringExtra(DieuHuongManHinh.EXTRA_MA_HOC_LIEU);
        if (maHocLieu != null && !maHocLieu.trim().isEmpty()) {
            return timHocLieuTheoMaTam(maHocLieu.trim());
        }
        return null;
    }

    private HocLieu timHocLieuTheoMaTam(String ma) {
        if ("1".equals(ma)) {
            return new HocLieu("1", "Lập trình hướng đối tượng với Java", "CNTT", "Trung bình",
                    "PDF", "12/11/2026", "42 trang", 4.9, true,
                    "https://example.com/java-oop.pdf",
                    "Lớp là khuôn mẫu mô tả thuộc tính và hành vi; đối tượng là thể hiện cụ thể của lớp.");
        }
        return new HocLieu(ma, "Học liệu mã " + ma, "CNTT", "Cơ bản",
                "PDF", "--/--/----", "", 4.5, false, "", "Nội dung học liệu theo mã QR: " + ma);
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

    private void hienThiThongTin() {
        String tieuDe = nonNull(hocLieu.getTieuDe(), "Chi tiết học liệu");
        String theLoai = nonNull(hocLieu.getTheLoai(), "PDF");
        String moTa = nonNull(hocLieu.getMoTa(), "Nội dung học liệu đang được chuẩn bị.");

        tvTieuDe.setText(tieuDe);
        tvNhanLoaiFile.setText(theLoai + " · WebView");
        tvNoiDungTomTatAi.setText(moTa);
        capNhatTrangThaiYeuThich();
        capNhatNhanNutHoanThanh();
        capNhatHienThiPomodoro();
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
        nutPomodoro.setOnClickListener(v -> togglePomodoro());
        nutPomodoro.setOnLongClickListener(v -> {
            hienThiHopThoaiChonPomodoro();
            return true;
        });

        findViewById(R.id.nutdocto).setOnClickListener(v -> docToNoiDung());

        findViewById(R.id.nuttrinhduyet).setOnClickListener(v -> moTrinhDuyetNgoai());

        findViewById(R.id.nutemail).setOnClickListener(v -> guiEmailChiaSe());

        findViewById(R.id.nutlichon).setOnClickListener(v ->
                DieuHuongManHinh.moLichDoc(ChiTietHocLieuActivity.this)
        );

        findViewById(R.id.nutmaqr).setOnClickListener(v ->
                Toast.makeText(this, "Mã QR học liệu: " + nonNull(hocLieu.getId(), "0"), Toast.LENGTH_SHORT).show()
        );

        btnTomTatAi.setOnClickListener(v -> goiTomTatGemini());

        btnTracNghiemAi.setOnClickListener(v -> goiTaoTracNghiemGemini());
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
                tvNoiDungTomTatAi.setText(dinhDangVanBanAi(resultText));
            }

            @Override
            public void onError(String errorMessage) {
                if (isFinishing() || isDestroyed()) return;
                datTrangThaiDangXuLyAi(false, null);
                String thongBao = dinhDangVanBanAi(errorMessage);
                tvNoiDungTomTatAi.setText(thongBao);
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
                .setPositiveButton("Đưa vào khung AI", (dialog, which) -> tvNoiDungTomTatAi.setText(noiDungCauHoi))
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
        if (dangChay && thongBaoTam != null) {
            tvNoiDungTomTatAi.setText(thongBaoTam);
        }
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

    private void hienThiHopThoaiChonPomodoro() {
        final String[] luaChon = {
                "5 phút",
                "10 phút",
                "15 phút",
                "25 phút",
                "Tự nhập số phút..."
        };

        new AlertDialog.Builder(this)
                .setTitle("Chọn thời gian Pomodoro")
                .setItems(luaChon, (dialog, which) -> {
                    int[] phutMau = {5, 10, 15, 25};
                    if (which < phutMau.length) {
                        datThoiLuongPomodoroPhut(phutMau[which]);
                    } else {
                        hienThiHopThoaiNhapSoPhut();
                    }
                })
                .show();
    }

    private void hienThiHopThoaiNhapSoPhut() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Nhập số phút (1 - 180)");
        input.setText(String.valueOf(Math.max(1, (int) (thoiLuongPhienPomodoroMs / 60_000L))));

        new AlertDialog.Builder(this)
                .setTitle("Tự chọn thời gian Pomodoro")
                .setView(input)
                .setPositiveButton("Áp dụng", (dialog, which) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    if (raw.isEmpty()) {
                        Toast.makeText(this, "Vui lòng nhập số phút", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int phut = Integer.parseInt(raw);
                        if (phut < 1 || phut > 180) {
                            Toast.makeText(this, "Chỉ hỗ trợ từ 1 đến 180 phút", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        datThoiLuongPomodoroPhut(phut);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Số phút không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void datThoiLuongPomodoroPhut(int soPhut) {
        if (pomodoroTimer != null) {
            pomodoroTimer.cancel();
        }
        dangChayPomodoro = false;
        thoiLuongPhienPomodoroMs = soPhut * 60 * 1000L;
        thoiGianConLaiMs = thoiLuongPhienPomodoroMs;
        capNhatHienThiPomodoro();
        Toast.makeText(this, "Đã đặt Pomodoro " + soPhut + " phút", Toast.LENGTH_SHORT).show();
    }

    private void togglePomodoro() {
        if (dangChayPomodoro) {
            if (pomodoroTimer != null) {
                pomodoroTimer.cancel();
            }
            dangChayPomodoro = false;
            Toast.makeText(this, "Đã tạm dừng Pomodoro", Toast.LENGTH_SHORT).show();
        } else {
            dangChayPomodoro = true;
            pomodoroTimer = new CountDownTimer(thoiGianConLaiMs, 1000L) {
                @Override
                public void onTick(long millisUntilFinished) {
                    thoiGianConLaiMs = millisUntilFinished;
                    capNhatHienThiPomodoro();
                }

                @Override
                public void onFinish() {
                    dangChayPomodoro = false;
                    thoiGianConLaiMs = thoiLuongPhienPomodoroMs;
                    capNhatHienThiPomodoro();
                    Toast.makeText(ChiTietHocLieuActivity.this, "Hoàn thành phiên Pomodoro!", Toast.LENGTH_SHORT).show();
                }
            }.start();
            long phutHienTai = Math.max(1, (thoiGianConLaiMs + 59_999L) / 60_000L);
            Toast.makeText(this, "Bắt đầu phiên Pomodoro " + phutHienTai + " phút", Toast.LENGTH_SHORT).show();
        }
    }

    private void capNhatHienThiPomodoro() {
        long tongGiay = Math.max(0L, thoiGianConLaiMs / 1000L);
        long phut = tongGiay / 60L;
        long giay = tongGiay % 60L;
        tvThoiGianPomodoro.setText(String.format(Locale.US, "%02d:%02d", phut, giay));

        if (tvNhanPomodoro != null) {
            long soPhutPhien = Math.max(1L, thoiLuongPhienPomodoroMs / 60_000L);
            tvNhanPomodoro.setText("Pomodoro " + soPhutPhien + " phút");
        }
    }

    private void khoiTaoTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = textToSpeech.setLanguage(new Locale("vi", "VN"));
                ttsSanSang = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
    }

    private void docToNoiDung() {
        String noiDung = nonNull(hocLieu.getTieuDe(), "") + ". " + tvNoiDungTomTatAi.getText().toString();
        if (ttsSanSang && textToSpeech != null) {
            textToSpeech.speak(noiDung, TextToSpeech.QUEUE_FLUSH, null, "edutier_tts");
        } else {
            Toast.makeText(this, "Đang đọc: " + nonNull(hocLieu.getTieuDe(), "Học liệu"), Toast.LENGTH_SHORT).show();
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
    protected void onDestroy() {
        if (pomodoroTimer != null) {
            pomodoroTimer.cancel();
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}