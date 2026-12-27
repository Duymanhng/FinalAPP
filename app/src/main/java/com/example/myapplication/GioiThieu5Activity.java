package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

public class GioiThieu5Activity extends Activity {

    private ImageView btnNextArrow;
    private boolean isNavigating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.gioi_thieu_5);

        btnNextArrow = findViewById(R.id.btnNextArrow);

        if (btnNextArrow != null) {
            btnNextArrow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isNavigating) {
                        isNavigating = true;
                        navigateToNext();
                    }
                }
            });
        }

        View rootLayout = findViewById(R.id.rootLayout);
        if (rootLayout != null) {
            rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!isNavigating) {
                        isNavigating = true;
                        navigateToNext();
                    }
                }
            });
        }
    }

    private void navigateToNext() {
        getSharedPreferences("USER_PREFS", MODE_PRIVATE)
                .edit()
                .putBoolean("onboarding_completed", true)
                .apply();
        Intent intent = new Intent(GioiThieu5Activity.this, ChonDangNhapActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigating = false;
    }
}