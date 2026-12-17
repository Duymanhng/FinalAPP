package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.database.DongBoFirebase;

import java.util.Calendar;

/**
 * Quản lý chuỗi ngày đăng nhập liên tiếp (Chuỗi học) theo từng tài khoản.
 * Nếu bỏ lỡ một ngày không đăng nhập, chuỗi học tự động đặt lại về 0.
 */
public class ChuoiHocHelper {

    private static final String PREF_NAME = "EDUTIER_LOGIN_STREAK";
    private static final String PREFIX_COUNT = "streak_count_";
    private static final String PREFIX_LAST_DAY = "last_login_day_";
    private static final double MS_PER_DAY = 86_400_000.0;

    private ChuoiHocHelper() {
    }

    /**
     * Ghi nhận sự kiện đăng nhập hợp lệ trong ngày hôm nay.
     */
    public static int ghiNhanDangNhap(Context context) {
        if (context == null) return 0;
        String userId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        long todayMs = startOfTodayMs();
        long lastDayMs = prefs.getLong(PREFIX_LAST_DAY + userId, 0L);
        int currentStreak = prefs.getInt(PREFIX_COUNT + userId, 0);

        int newStreak;
        if (lastDayMs <= 0L) {
            newStreak = 1;
        } else {
            long diffDays = Math.round((todayMs - lastDayMs) / MS_PER_DAY);
            if (diffDays == 0L) {
                newStreak = Math.max(1, currentStreak);
            } else if (diffDays == 1L) {
                newStreak = Math.max(1, currentStreak) + 1;
            } else {
                // Bỏ lỡ ít nhất 1 ngày không đăng nhập -> reset chuỗi về 1 cho lần đăng nhập hôm nay
                newStreak = 1;
            }
        }

        prefs.edit()
                .putInt(PREFIX_COUNT + userId, newStreak)
                .putLong(PREFIX_LAST_DAY + userId, todayMs)
                .apply();
        return newStreak;
    }

    /**
     * Lấy chuỗi học hiện tại; nếu đã qua ngày mới mà bỏ lỡ không đăng nhập (>= 2 ngày từ lần cuối),
     * tự động reset về 0.
     */
    public static int layChuoiHocHienTai(Context context) {
        if (context == null) return 0;
        String userId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        long lastDayMs = prefs.getLong(PREFIX_LAST_DAY + userId, 0L);
        int currentStreak = prefs.getInt(PREFIX_COUNT + userId, 0);
        if (lastDayMs <= 0L || currentStreak <= 0) {
            return 0;
        }

        long todayMs = startOfTodayMs();
        long diffDays = Math.round((todayMs - lastDayMs) / MS_PER_DAY);
        if (diffDays > 1L || diffDays < 0L) {
            prefs.edit().putInt(PREFIX_COUNT + userId, 0).apply();
            return 0;
        }
        return currentStreak;
    }

    private static long startOfTodayMs() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }
}
