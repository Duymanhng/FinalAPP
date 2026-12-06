package com.example.myapplication;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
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
        setContentView(R.layout.dang_ky);
    }
}

