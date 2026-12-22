package com.example.myapplication;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

public class QrScannerActivity extends AppCompatActivity {

    private DecoratedBarcodeView barcodeView;
    private boolean daXuLyKetQua = false;

    private final ActivityResultLauncher<String> requestCameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    batDauQuet();
                } else {
                    Toast.makeText(this, "Cần cấp quyền Camera để quét mã QR, hoặc nhập mã bên dưới", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qr_scanner_activity);
        apDungWindowInsets();

        barcodeView = findViewById(R.id.barcodeView);
        ImageButton btnBack1 = findViewById(R.id.btnBack1);
        EditText edtMaqr = findViewById(R.id.edtMaqr);
        Button btnXacnhan = findViewById(R.id.btnXacnhan);

        if (btnBack1 != null) {
            btnBack1.setOnClickListener(v -> finish());
        }

        if (btnXacnhan != null && edtMaqr != null) {
            btnXacnhan.setOnClickListener(v -> {
                String code = edtMaqr.getText().toString().trim();
                if (code.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập hoặc quét mã QR", Toast.LENGTH_SHORT).show();
                    return;
                }
                moHocLieuTuMaQr(code);
            });
        }

        kiemTraQuyenVaQuet();
    }

    private void apDungWindowInsets() {
        View root = findViewById(R.id.qrRoot);
        if (root == null) return;
        final int pLeft = root.getPaddingLeft();
        final int pTop = root.getPaddingTop();
        final int pRight = root.getPaddingRight();
        final int pBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(pLeft + bars.left, pTop + bars.top, pRight + bars.right, pBottom + Math.max(bars.bottom, ime.bottom));
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void kiemTraQuyenVaQuet() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            batDauQuet();
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void batDauQuet() {
        if (barcodeView == null) return;

        barcodeView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                if (daXuLyKetQua || result.getText() == null || result.getText().isEmpty()) {
                    return;
                }
                moHocLieuTuMaQr(result.getText());
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume();
        }
    }

    private void moHocLieuTuMaQr(String rawInput) {
        if (daXuLyKetQua) return;
        if (rawInput == null || rawInput.trim().isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập hoặc quét mã QR hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        String maHocLieu = DieuHuongManHinh.trichXuatMaHocLieu(rawInput);
        if (maHocLieu == null || maHocLieu.isEmpty()) {
            Toast.makeText(this, "Không thể trích xuất mã học liệu từ: " + rawInput, Toast.LENGTH_SHORT).show();
            return;
        }

        daXuLyKetQua = true;
        if (barcodeView != null) {
            barcodeView.pause();
        }

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        HocLieu hocLieu = db.layHocLieuTheoId(maHocLieu);

        if (hocLieu != null) {
            DieuHuongManHinh.moChiTietHocLieu(this, hocLieu);
            finish();
        } else {
            // Chưa có local, thử đồng bộ/kiểm tra nguồn dữ liệu hiện có
            db.chenDuLieuMauNeuRong();
            hocLieu = db.layHocLieuTheoId(maHocLieu);
            if (hocLieu != null) {
                DieuHuongManHinh.moChiTietHocLieu(this, hocLieu);
                finish();
            } else {
                DongBoFirebase.dongBoDuLieuVeMay(this, () -> {
                    runOnUiThread(() -> {
                        HocLieu sauDongBo = db.layHocLieuTheoId(maHocLieu);
                        if (sauDongBo != null) {
                            DieuHuongManHinh.moChiTietHocLieu(this, sauDongBo);
                            finish();
                        } else {
                            Toast.makeText(this, "Không tìm thấy học liệu: " + maHocLieu, Toast.LENGTH_LONG).show();
                            daXuLyKetQua = false;
                            if (barcodeView != null && ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                barcodeView.resume();
                            }
                        }
                    });
                });
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null && !daXuLyKetQua
                && ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (barcodeView != null) {
            barcodeView.pause();
        }
    }
}