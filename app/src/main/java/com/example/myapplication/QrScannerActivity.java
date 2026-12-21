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

import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

public class QrScannerActivity extends AppCompatActivity {

    private DecoratedBarcodeView barcodeView;
    private boolean daQuetXong = false;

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
                traKetQuaVeMain(code);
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
                if (daQuetXong || result.getText() == null || result.getText().isEmpty()) {
                    return;
                }
                daQuetXong = true;
                barcodeView.pause();
                traKetQuaVeMain(result.getText());
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            barcodeView.resume();
        }
    }

    private void traKetQuaVeMain(String code) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("QR_RESULT", code);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null && !daQuetXong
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