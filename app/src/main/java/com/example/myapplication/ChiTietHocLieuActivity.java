package com.example.myapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private HocLieu hocLieuHienTai;
    private ImageButton btnYeuThich;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

        hocLieuHienTai = docHocLieuTuIntent();
        anhXaVaHienThi();
        thietLapSuKien();
    }

    @SuppressWarnings("deprecation")
    private HocLieu docHocLieuTuIntent() {
        Intent intent = getIntent();
        if (intent == null) return null;

        HocLieu hocLieu;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hocLieu = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, HocLieu.class);
        } else {
            Object obj = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU);
            hocLieu = (obj instanceof HocLieu) ? (HocLieu) obj : null;
        }

        if (hocLieu != null) {
            return hocLieu;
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

    private void anhXaVaHienThi() {
        TextView tvTieuDe = findViewById(R.id.tieudehoclieu);
        TextView tvNhanLoaiFile = findViewById(R.id.nhanloaifile);
        TextView tvNoiDungTomTatAi = findViewById(R.id.noidungtomtatai);
        btnYeuThich = findViewById(R.id.nutyeuthich);

        WebView webView = findViewById(R.id.trinhduyetnoidung);
        View khungCho = findViewById(R.id.khungcho);

        if (hocLieuHienTai == null) {
            if (tvTieuDe != null) tvTieuDe.setText("Không tìm thấy thông tin học liệu");
            return;
        }

        if (tvTieuDe != null && hocLieuHienTai.getTieuDe() != null) {
            tvTieuDe.setText(hocLieuHienTai.getTieuDe());
        }
        if (tvNhanLoaiFile != null) {
            String loai = hocLieuHienTai.getTheLoai() != null ? hocLieuHienTai.getTheLoai() : "Tài liệu";
            tvNhanLoaiFile.setText(loai + " · WebView");
        }
        if (tvNoiDungTomTatAi != null && hocLieuHienTai.getMoTa() != null && !hocLieuHienTai.getMoTa().isEmpty()) {
            tvNoiDungTomTatAi.setText(hocLieuHienTai.getMoTa());
        }

        capNhatIconYeuThich();

        if (webView != null) {
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    if (khungCho != null) {
                        khungCho.setVisibility(View.GONE);
                    }
                }
            });
            String url = hocLieuHienTai.getDuongDan();
            if (url != null && !url.trim().isEmpty()) {
                webView.loadUrl(url.trim());
            }
        }
    }

    private void thietLapSuKien() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        if (btnYeuThich != null) {
            btnYeuThich.setOnClickListener(v -> {
                if (hocLieuHienTai == null) return;
                hocLieuHienTai.setYeuThich(!hocLieuHienTai.isYeuThich());
                capNhatIconYeuThich();
            });
        }

        View btnTrinhDuyet = findViewById(R.id.nuttrinhduyet);
        if (btnTrinhDuyet != null) {
            btnTrinhDuyet.setOnClickListener(v -> moTrinhDuyetNgoai());
        }

        View btnLichOn = findViewById(R.id.nutlichon);
        if (btnLichOn != null) {
            btnLichOn.setOnClickListener(v -> DieuHuongManHinh.moLichDoc(ChiTietHocLieuActivity.this));
        }
    }

    private void capNhatIconYeuThich() {
        if (btnYeuThich == null || hocLieuHienTai == null) return;
        boolean yeuThich = hocLieuHienTai.isYeuThich();
        btnYeuThich.setImageResource(yeuThich ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        int colorRes = yeuThich ? R.color.rose : R.color.text_secondary;
        ImageViewCompat.setImageTintList(
                btnYeuThich, ColorStateList.valueOf(ContextCompat.getColor(this, colorRes))
        );
    }

    private void moTrinhDuyetNgoai() {
        if (hocLieuHienTai == null || hocLieuHienTai.getDuongDan() == null
                || hocLieuHienTai.getDuongDan().trim().isEmpty()) {
            Toast.makeText(this, "Học liệu chưa có đường dẫn", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(hocLieuHienTai.getDuongDan().trim()));
        startActivity(browserIntent);
    }
}