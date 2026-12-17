package com.example.myapplication;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.myapplication.util.ThongKeThoiGianHelper;

/**
 * Theo dõi thời gian người dùng hoạt động thực tế trong ứng dụng (foreground)
 * và tự động lưu vào ThongKeThoiGianHelper theo từng ngày.
 */
public class EduTierApp extends Application implements Application.ActivityLifecycleCallbacks {

    private int activeActivities = 0;
    private long sessionStartElapsedMs = 0L;

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
    }

    /**
     * Lưu phần thời gian từ lúc bắt đầu phiên (hoặc lần flush trước) đến hiện tại
     * và đặt lại mốc đếm mới nếu app vẫn đang ở foreground.
     */
    public synchronized void flushSessionTime() {
        if (sessionStartElapsedMs > 0L) {
            long now = SystemClock.elapsedRealtime();
            long delta = now - sessionStartElapsedMs;
            if (delta > 0L) {
                ThongKeThoiGianHelper.congThoiGian(this, delta);
            }
            sessionStartElapsedMs = activeActivities > 0 ? now : 0L;
        }
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
        if (activeActivities == 0) {
            sessionStartElapsedMs = SystemClock.elapsedRealtime();
        }
        activeActivities++;
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
        activeActivities = Math.max(0, activeActivities - 1);
        if (activeActivities == 0) {
            flushSessionTime();
        }
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
