package com.example.myapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.tts.TextToSpeech;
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

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private static final long POMODORO_DURATION_MS = 25 * 60 * 1000L;

    private HocLieu hocLieu;
    private ImageButton btnQuayLai;
    private ImageButton btnYeuThich;
    private TextView tvTieuDe;
    private TextView tvNhanLoaiFile;
    private TextView tvThoiGianPomodoro;
    private TextView tvNoiDungTomTatAi;
    private WebView webViewNoiDung;
    private View khungCho;
    private EditText edtGhiChu;

    private CountDownTimer pomodoroTimer;
    private long thoiGianConLaiMs = POMODORO_DURATION_MS;
    private boolean dangChayPomodoro = false;
    private TextToSpeech textToSpeech;
    private boolean ttsSanSang = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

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

        // Trường hợp mở từ QR hoặc thẻ Tiếp tục học theo MA_HOC_LIEU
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
        tvTieuDe = findViewById(R.id.tieudehoclieu);
        tvNhanLoaiFile = findViewById(R.id.nhanloaifile);
        tvThoiGianPomodoro = findViewById(R.id.thoigianpomodoro);
        tvNoiDungTomTatAi = findViewById(R.id.noidungtomtatai);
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
        capNhatHienThiPomodoro();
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

        findViewById(R.id.nutpomodoro).setOnClickListener(v -> togglePomodoro());

        findViewById(R.id.nutdocto).setOnClickListener(v -> docToNoiDung());

        findViewById(R.id.nuttrinhduyet).setOnClickListener(v -> moTrinhDuyetNgoai());

        findViewById(R.id.nutemail).setOnClickListener(v -> guiEmailChiaSe());

        findViewById(R.id.nutlichon).setOnClickListener(v ->
                DieuHuongManHinh.moLichDoc(ChiTietHocLieuActivity.this)
        );

        findViewById(R.id.nutmaqr).setOnClickListener(v ->
                Toast.makeText(this, "Mã QR học liệu: " + nonNull(hocLieu.getId(), "0"), Toast.LENGTH_SHORT).show()
        );

        MaterialButton btnTomTatAi = findViewById(R.id.nuttomtatai);
        btnTomTatAi.setOnClickListener(v ->
                tvNoiDungTomTatAi.setText("Tóm tắt: " + nonNull(hocLieu.getTieuDe(), "") + " — "
                        + nonNull(hocLieu.getMoTa(), "Tài liệu trọng tâm giúp ôn tập nhanh."))
        );

        MaterialButton btnTracNghiemAi = findViewById(R.id.nuttracnghiemai);
        btnTracNghiemAi.setOnClickListener(v ->
                tvNoiDungTomTatAi.setText("Gợi ý 5 câu trắc nghiệm ôn tập cho chủ đề \""
                        + nonNull(hocLieu.getTieuDe(), "Học liệu")
                        + "\": 1) Khái niệm cốt lõi  2) Ưu/nhược điểm  3) Ví dụ áp dụng  4) Lỗi thường gặp  5) Tối ưu hóa.")
        );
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
                    thoiGianConLaiMs = POMODORO_DURATION_MS;
                    capNhatHienThiPomodoro();
                    Toast.makeText(ChiTietHocLieuActivity.this, "Hoàn thành phiên Pomodoro!", Toast.LENGTH_SHORT).show();
                }
            }.start();
            Toast.makeText(this, "Bắt đầu phiên Pomodoro 25 phút", Toast.LENGTH_SHORT).show();
        }
    }

    private void capNhatHienThiPomodoro() {
        long tongGiay = thoiGianConLaiMs / 1000L;
        long phut = tongGiay / 60L;
        long giay = tongGiay % 60L;
        tvThoiGianPomodoro.setText(String.format(Locale.US, "%02d:%02d", phut, giay));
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
