package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.myapplication.models.HocLieu;
import com.example.myapplication.utils.KhoDuLieu;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class ChiTietHocLieuActivity extends AppCompatActivity {

    private ImageButton nutQuayLai, nutYeuThich;
    private TextView tieuDeHocLieu, nhanLoaiFile, thoiGianPomodoro, chuDocTo, noiDungTomTatAi;
    private WebView trinhDuyetNoiDung;
    private ConstraintLayout khungCho, nutPomodoro, nutDocTo, nutTrinhDuyet, nutEmail, nutLichOn, nutMaQr;
    private MaterialButton nutTomTatAi, nutTracNghiemAi;
    private EditText oNhapGhiChu;

    private HocLieu hocLieuHienTai;
    private SessionManager session;
    private EditText edtDuongDanDangMo;

    private final ActivityResultLauncher<String[]> boChonFileLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    if (edtDuongDanDangMo != null) edtDuongDanDangMo.setText(uri.toString());
                    Toast.makeText(this, "Đã chọn file từ thiết bị!", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chi_tiet_hoc_lieu);

        session = new SessionManager(this);

        if (getIntent() != null && getIntent().hasExtra("HOC_LIEU_ID")) {
            String id = getIntent().getStringExtra("HOC_LIEU_ID");
            hocLieuHienTai = KhoDuLieu.timTheoId(id);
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
        nhanLoaiFile.setText(hocLieuHienTai.getTheLoai() + " · " + hocLieuHienTai.getThoiLuong() + " (Chạm tiêu đề để Sửa/Xóa)");
        nutYeuThich.setAlpha(hocLieuHienTai.isYeuThich() ? 1.0f : 0.35f);

        WebSettings webSettings = trinhDuyetNoiDung.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setAllowFileAccess(true);
        trinhDuyetNoiDung.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                khungCho.setVisibility(View.GONE);
            }
        });

        String url = hocLieuHienTai.getDuongDan();
        if (url != null && !url.isEmpty()) {
            if (url.startsWith("http://") || url.startsWith("https://")) {
                trinhDuyetNoiDung.loadUrl(url);
            } else {
                khungCho.setVisibility(View.GONE);
                String html = "<html><body style='font-family:sans-serif;padding:24px;'>"
                        + "<h3>Tài liệu đính kèm từ thiết bị</h3>"
                        + "<p><b>Tên:</b> " + hocLieuHienTai.getTen() + "</p>"
                        + "<p><b>Đường dẫn file:</b> " + url + "</p>"
                        + "<p>Bấm nút <b>Trình duyệt</b> bên dưới để mở bằng ứng dụng đọc file trên máy.</p>"
                        + "</body></html>";
                trinhDuyetNoiDung.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
            }
        }
    }

    private void thietLapSuKien() {
        nutQuayLai.setOnClickListener(v -> finish());

        nutYeuThich.setOnClickListener(v -> {
            if (hocLieuHienTai != null) {
                hocLieuHienTai.setYeuThich(!hocLieuHienTai.isYeuThich());
                nutYeuThich.setAlpha(hocLieuHienTai.isYeuThich() ? 1.0f : 0.35f);
            }
        });

        // Cả User và Admin đều được Thêm / Sửa / Xóa trực tiếp tại Trang 4
        tieuDeHocLieu.setOnClickListener(v -> {
            if (hocLieuHienTai == null) return;
            String[] menu = {
                    "Sửa chi tiết học liệu này (hoặc đổi file)",
                    "Thêm học liệu mới",
                    "Xóa học liệu này"
            };
            new AlertDialog.Builder(this)
                    .setTitle("Thao tác học liệu")
                    .setItems(menu, (dialog, which) -> {
                        if (which == 0) {
                            hienThiDialogThemSua(hocLieuHienTai);
                        } else if (which == 1) {
                            hienThiDialogThemSua(null);
                        } else {
                            new AlertDialog.Builder(this)
                                    .setTitle("Xác nhận xóa")
                                    .setMessage("Xóa học liệu \"" + hocLieuHienTai.getTen() + "\"?")
                                    .setPositiveButton("Xóa", (d, w) -> {
                                        KhoDuLieu.xoaHocLieuTheoId(hocLieuHienTai.getId());
                                        Toast.makeText(this, "Đã xóa học liệu!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .setNegativeButton("Hủy", null)
                                    .show();
                        }
                    })
                    .show();
        });

        nutTrinhDuyet.setOnClickListener(v -> {
            String url = (hocLieuHienTai != null) ? hocLieuHienTai.getDuongDan() : "";
            moTaiLieuBenNgoai(url);
        });

        nutEmail.setOnClickListener(v -> {
            String tenBai = (hocLieuHienTai != null) ? hocLieuHienTai.getTen() : "Học liệu EduTier";
            String[] luaChonLienHe = {"Gửi Email phản hồi giảng viên", "Gọi điện thoại văn phòng khoa"};
            new AlertDialog.Builder(this)
                    .setTitle("Liên hệ giảng viên")
                    .setItems(luaChonLienHe, (dialog, which) -> {
                        if (which == 0) guiEmailPhanHoiGiangVien("giangvien.cntt@edutier.edu.vn", tenBai);
                        else goiDienGiangVien("02438686868");
                    })
                    .show();
        });
    }

    private void hienThiDialogThemSua(HocLieu canSua) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(canSua == null ? "Thêm học liệu mới" : "Sửa chi tiết học liệu");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        final EditText edtTen = new EditText(this);
        edtTen.setHint("Tên học liệu");
        layout.addView(edtTen);

        final Spinner spnTheLoai = new Spinner(this);
        String[] dsLoai = {"PDF", "Video", "Slide"};
        spnTheLoai.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dsLoai));
        layout.addView(spnTheLoai);

        final EditText edtThoiLuong = new EditText(this);
        edtThoiLuong.setHint("Thời lượng / Số trang");
        layout.addView(edtThoiLuong);

        final EditText edtDuongDan = new EditText(this);
        edtDuongDan.setHint("Đường dẫn URL hoặc file");
        layout.addView(edtDuongDan);

        Button btnChonFile = new Button(this);
        btnChonFile.setText("📁 Chọn file từ thiết bị");
        btnChonFile.setOnClickListener(v -> {
            edtDuongDanDangMo = edtDuongDan;
            boChonFileLauncher.launch(new String[]{"*/*"});
        });
        layout.addView(btnChonFile);

        if (canSua != null) {
            edtTen.setText(canSua.getTen());
            edtThoiLuong.setText(canSua.getThoiLuong());
            edtDuongDan.setText(canSua.getDuongDan());
            for (int i = 0; i < dsLoai.length; i++) {
                if (dsLoai[i].equals(canSua.getTheLoai())) {
                    spnTheLoai.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(layout);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String ten = edtTen.getText().toString().trim();
            String loai = spnTheLoai.getSelectedItem().toString();
            String thoiLuong = edtThoiLuong.getText().toString().trim();
            String link = edtDuongDan.getText().toString().trim();

            if (ten.isEmpty()) return;

            if (canSua == null) {
                String ngayHomNay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                HocLieu moi = new HocLieu(
                        UUID.randomUUID().toString(), ten,
                        hocLieuHienTai != null ? hocLieuHienTai.getLinhVuc() : "CNTT",
                        hocLieuHienTai != null ? hocLieuHienTai.getMucDo() : "Cơ bản",
                        loai, ngayHomNay, thoiLuong.isEmpty() ? "10 trang" : thoiLuong,
                        5.0, link, false, session.getUserId()
                );
                KhoDuLieu.dsHocLieu.add(0, moi);
                hocLieuHienTai = moi;
                Toast.makeText(this, "Đã thêm học liệu mới!", Toast.LENGTH_SHORT).show();
            } else {
                canSua.setTen(ten);
                canSua.setTheLoai(loai);
                canSua.setThoiLuong(thoiLuong);
                canSua.setDuongDan(link);
                Toast.makeText(this, "Đã cập nhật chi tiết học liệu!", Toast.LENGTH_SHORT).show();
            }
            hienThiDuLieuHocLieu();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void moTaiLieuBenNgoai(String url) {
        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "Tài liệu chưa có đường dẫn!", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = Uri.parse(url);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, "Không tìm thấy ứng dụng mở tài liệu này!", Toast.LENGTH_SHORT).show();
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
