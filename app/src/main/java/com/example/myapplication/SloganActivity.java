package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SloganActivity extends Activity {

    private boolean isNavigating = false;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navigateRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
                if (!isNavigating) {
                    isNavigating = true;
                    Intent intent = new Intent(SloganActivity.this, GioiThieu2Activity.class);
                    startActivity(intent);
                }
            }
        };

        handler.postDelayed(navigateRunnable, 2000);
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

