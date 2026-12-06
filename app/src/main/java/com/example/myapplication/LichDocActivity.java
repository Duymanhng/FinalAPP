package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LichDocActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lich_hoc);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        findViewById(R.id.nutdatlichdoc).setOnClickListener(v ->
                Toast.makeText(this, "Đã lưu lịch hẹn đọc mới", Toast.LENGTH_SHORT).show()
        );
    }
}
