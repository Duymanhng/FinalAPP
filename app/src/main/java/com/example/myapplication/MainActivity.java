package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        String vaitro = getIntent().getStringExtra("VAI_TRO");
        String email = getIntent().getStringExtra("EMAIL");
        String hoTen = getIntent().getStringExtra("HO_TEN");

        ImageButton btnQr = findViewById(R.id.btnqr);

        btnQr.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QrScannerActivity.class);
            qrScannerLauncher.launch(intent);
        });
    }

    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String qrContent = result.getData().getStringExtra("QR_RESULT");
                    if (qrContent != null && !qrContent.isEmpty()) {

                        //1.mở màn hình chi tiết học liệu trên app
                        Intent detailIntent = new Intent(MainActivity.this, ChiTietHocLieuActivity.class);
                        detailIntent.putExtra("MA_HOC_LIEU", qrContent);
                        startActivity(detailIntent);

                        //2.nhập code QR vào ô tìm kiếm
                        EditText edtTimKiem = findViewById(R.id.edttimkiem);
                        edtTimKiem.setText(qrContent);
                    }
                }
            }
    );
}

