package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.myapplication.models.HocLieu;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private ImageButton nutQuayLai, nutYeuThich;
    private TextView tieuDeHocLieu, nhanLoaiFile, thoiGianPomodoro, chuDocTo, noiDungTomTatAi;
    private WebView trinhDuyetNoiDung;
    private ConstraintLayout khungCho, nutPomodoro, nutDocTo, nutTrinhDuyet, nutEmail, nutLichOn, nutMaQr;
    private MaterialButton nutTomTatAi, nutTracNghiemAi;
    private EditText oNhapGhiChu;

    private HocLieu hocLieuHienTai;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

        session = new SessionManager(this);

        if (getIntent() != null && getIntent().hasExtra("HOC_LIEU")) {
            hocLieuHienTai = (HocLieu) getIntent().getSerializableExtra("HOC_LIEU");
        }

        anhXaView();
        hienThiDuLieuHocLieu();
        thietLapSuKien();
    }

    private void anhXaView() {
        nutQuayLai = findViewById(R.id.nutquaylai);
        nutYeuThich = findViewById(R.id.nutyeuthich);
        tieuDeHocLieu = findViewById(R.id.tieudehoclieu);
        nhanLoaiFile = findViewById(R.id.nhanloaifile);
        trinhDuyetNoiDung = findViewById(R.id.trinhduyetnoidung);
        khungCho = findViewById(R.id.khungcho);

        nutPomodoro = findViewById(R.id.nutpomodoro);
        thoiGianPomodoro = findViewById(R.id.thoigianpomodoro);
        nutDocTo = findViewById(R.id.nutdocto);
        chuDocTo = findViewById(R.id.chudocto);

        nutTrinhDuyet = findViewById(R.id.nuttrinhduyet);
        nutEmail = findViewById(R.id.nutemail);
        nutLichOn = findViewById(R.id.nutlichon);
        nutMaQr = findViewById(R.id.nutmaqr);

        noiDungTomTatAi = findViewById(R.id.noidungtomtatai);
        nutTomTatAi = findViewById(R.id.nuttomtatai);
        nutTracNghiemAi = findViewById(R.id.nuttracnghiemai);
        oNhapGhiChu = findViewById(R.id.onhapghichu);
    }

    private void hienThiDuLieuHocLieu() {
        if (hocLieuHienTai == null) return;

        tieuDeHocLieu.setText(hocLieuHienTai.getTen());
        nhanLoaiFile.setText(hocLieuHienTai.getTheLoai() + " · WebView");

        if (session.isGuest()) {
            oNhapGhiChu.setEnabled(false);
            oNhapGhiChu.setHint("Đăng nhập để lưu ghi chú cá nhân...");
        }

        WebSettings webSettings = trinhDuyetNoiDung.getSettings();
        webSettings.setJavaScriptEnabled(true);
        trinhDuyetNoiDung.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                khungCho.setVisibility(View.GONE);
            }
        });

        String url = hocLieuHienTai.getDuongDan();
        if (url != null && !url.isEmpty()) {
            trinhDuyetNoiDung.loadUrl(url);
        }
    }

    private void thietLapSuKien() {
        nutQuayLai.setOnClickListener(v -> finish());

        // [TV3] 1. Mở tài liệu ngoài qua trình duyệt (Intent.ACTION_VIEW)
        nutTrinhDuyet.setOnClickListener(v -> {
            String url = (hocLieuHienTai != null) ? hocLieuHienTai.getDuongDan() : "";
            moTaiLieuQuaTrinhDuyet(url);
        });

        // [TV3] 2. Liên hệ / Gửi phản hồi giảng viên (Intent.ACTION_SENDTO / Intent.ACTION_DIAL)
        nutEmail.setOnClickListener(v -> {
            String tenBai = (hocLieuHienTai != null) ? hocLieuHienTai.getTen() : "Học liệu EduTier";
            String[] luaChonLienHe = {"Gửi Email phản hồi giảng viên", "Gọi điện thoại văn phòng khoa"};
            new AlertDialog.Builder(this)
                    .setTitle("Liên hệ giảng viên")
                    .setItems(luaChonLienHe, (dialog, which) -> {
                        if (which == 0) {
                            guiEmailPhanHoiGiangVien("giangvien.cntt@edutier.edu.vn", tenBai);
                        } else {
                            goiDienGiangVien("02438686868");
                        }
                    })
                    .show();
        });
    }

    private void moTaiLieuQuaTrinhDuyet(String url) {
        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "Tài liệu chưa có đường dẫn!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Không tìm thấy trình duyệt trên thiết bị!", Toast.LENGTH_SHORT).show();
        }
    }

    private void guiEmailPhanHoiGiangVien(String emailGv, String tenHocLieu) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailGv});
        intent.putExtra(Intent.EXTRA_SUBJECT, "[EduTier] Phản hồi học liệu: " + tenHocLieu);
        intent.putExtra(Intent.EXTRA_TEXT, "Kính gửi Thầy/Cô,\n\nEm xin góp ý về tài liệu \"" + tenHocLieu + "\":\n");

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Không tìm thấy ứng dụng gửi Email!", Toast.LENGTH_SHORT).show();
        }
    }

    private void goiDienGiangVien(String soDienThoai) {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + soDienThoai));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Thiết bị không hỗ trợ gọi điện!", Toast.LENGTH_SHORT).show();
        }
    }
}
