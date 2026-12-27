package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

public class SloganActivity extends Activity {

    private boolean isNavigating = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        boolean onboardingCompleted = prefs.getBoolean("onboarding_completed", false);
        String email = prefs.getString("EMAIL", "").trim();
        String vaiTro = prefs.getString("VAI_TRO", "SINH_VIEN").trim();
        String hoTen = prefs.getString("HO_TEN", "").trim();

        boolean isLoggedIn = !email.isEmpty();

        if (onboardingCompleted) {
            Intent intent;
            if (isLoggedIn) {
                intent = new Intent(SloganActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
            } else {
                intent = new Intent(SloganActivity.this, ChonDangNhapActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.slogan);

        // Đồng bộ màu thanh trạng thái và điều hướng theo tông nền
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            int statusBarColor = Color.parseColor("#1E63E9");
            int navigationBarColor = Color.parseColor("#1240B8");
            getWindow().setStatusBarColor(statusBarColor);
            getWindow().setNavigationBarColor(navigationBarColor);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                getWindow().setNavigationBarContrastEnforced(false);
            }
        }

        navigateRunnable = new Runnable() {
            @Override
            public void run() {
                navigateToNext();
            }
        };

        View rootLayout = findViewById(R.id.rootLayout);
        if (rootLayout != null) {
            rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToNext();
                }
            });
        }

        handler.postDelayed(navigateRunnable, 2000);
    }

    private void navigateToNext() {
        if (!isNavigating) {
            isNavigating = true;
            if (navigateRunnable != null) {
                handler.removeCallbacks(navigateRunnable);
            }
            Intent intent = new Intent(SloganActivity.this, GioiThieu2Activity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        isNavigating = false;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (navigateRunnable != null) {
            handler.removeCallbacks(navigateRunnable);
        }
    }
}



