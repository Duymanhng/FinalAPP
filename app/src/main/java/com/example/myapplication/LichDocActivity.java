package com.example.myapplication;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class LichDocActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lich_hoc);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());
    }
}
