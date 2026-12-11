package com.example.myapplication.util;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class PomodoroReceiver extends BroadcastReceiver {

    public static final String EXTRA_HOC_LIEU_ID = "extra_hoc_lieu_id";
    public static final String EXTRA_TIEU_DE = "extra_tieu_de";
    public static final String EXTRA_THOI_LUONG_MS = "extra_thoi_luong_ms";
    public static final String EXTRA_SESSION_ID = "extra_session_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;

        String hocLieuId = intent.getStringExtra(EXTRA_HOC_LIEU_ID);
        String tieuDe = intent.getStringExtra(EXTRA_TIEU_DE);
        String sessionId = intent.getStringExtra(EXTRA_SESSION_ID);
        long thoiLuongMs = intent.getLongExtra(EXTRA_THOI_LUONG_MS, 25 * 60 * 1000L);

        if (hocLieuId == null || hocLieuId.trim().isEmpty()) {
            hocLieuId = "default";
        }

        PomodoroDialog.xuLyHoanThanhTuNen(
                context.getApplicationContext(),
                hocLieuId.trim(),
                tieuDe,
                thoiLuongMs,
                sessionId
        );
    }
}