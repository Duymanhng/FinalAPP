package com.example.myapplication.util;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.CalendarContract;
import android.provider.Settings;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.example.myapplication.R;

import java.util.Locale;
import java.util.UUID;

public class PomodoroDialog {

    public static final String PREFS_POMODORO = "edutier_pomodoro";
    public static final String STATE_IDLE = "IDLE";
    public static final String STATE_RUNNING = "RUNNING";
    public static final String STATE_PAUSED = "PAUSED";
    public static final String STATE_FINISHED = "FINISHED";

    private static final String CHANNEL_ID = "edutier_pomodoro_channel";
    private static final int NOTIFICATION_ID = 1011;
    private static final int BASE_REQUEST_CODE = 2011;
    private static final long DEFAULT_DURATION_MS = 25 * 60 * 1000L;
    private static final long TICK_INTERVAL_MS = 1000L;
    private static final long UNKNOWN_BOOT_COUNT = -1L;
    private static final Object LOCK = new Object();

    private final Context appContext;
    private final String hocLieuId;
    private final String tieuDeHocLieu;
    private final String notificationTag;
    private final int alarmRequestCode;
    private final Listener listener;
    private final SharedPreferences prefs;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private long thoiLuongMs = DEFAULT_DURATION_MS;
    private long conLaiMs = DEFAULT_DURATION_MS;
    private long mocKetThucElapsedMs = 0L;
    private long bootSessionId = UNKNOWN_BOOT_COUNT;
    private String sessionId = "";
    private String lastFinishedSessionId = "";
    private String lastCallbackSessionId = "";
    private boolean daThongBaoHoanThanh = false;
    private String trangThai = STATE_IDLE;

    private final Runnable tickRunnable = new Runnable() {
        @Override
        public void run() {
            if (!STATE_RUNNING.equals(trangThai)) {
                return;
            }
            long nowElapsed = SystemClock.elapsedRealtime();
            long remaining = Math.max(0L, mocKetThucElapsedMs - nowElapsed);
            conLaiMs = remaining;
            thongBaoCapNhat();

            if (remaining <= 0L) {
                xuLyHoanThanhKhiDangMo();
            } else {
                uiHandler.postDelayed(this, TICK_INTERVAL_MS);
            }
        }
    };

    public interface Listener {
        void onStateChanged(long conLaiMs, long thoiLuongMs, String trangThai);
        void onFinished(long thoiLuongMs);
    }

    public PomodoroDialog(Context context, String hocLieuId, String tieuDeHocLieu, Listener listener) {
        this.appContext = context.getApplicationContext();
        this.hocLieuId = (hocLieuId == null || hocLieuId.trim().isEmpty()) ? "default" : hocLieuId.trim();
        this.tieuDeHocLieu = (tieuDeHocLieu == null || tieuDeHocLieu.trim().isEmpty()) ? "Học liệu" : tieuDeHocLieu.trim();
        this.notificationTag = "pomodoro_" + this.hocLieuId;
        this.alarmRequestCode = taoRequestCode(this.hocLieuId);
        this.listener = listener;
        this.prefs = this.appContext.getSharedPreferences(PREFS_POMODORO, Context.MODE_PRIVATE);
        taoNotificationChannel(this.appContext);
        khoiPhucTrangThai();
    }

    private static int taoHashOnDinh(String value) {
        int hash = 0x811c9dc5;
        for (int i = 0; i < value.length(); i++) {
            hash ^= value.charAt(i);
            hash *= 0x01000193;
        }
        return hash & 0x7fffffff;
    }

    private static int taoRequestCode(String hocLieuId) {
        return BASE_REQUEST_CODE + (taoHashOnDinh("alarm_" + hocLieuId) % 900_000);
    }

    private static String keyFor(String hocLieuId, String field) {
        return hocLieuId + "_" + field;
    }

    private String key(String field) {
        return keyFor(hocLieuId, field);
    }

    private static long docBootCountHienTai(Context ctx) {
        if (ctx == null) {
            return UNKNOWN_BOOT_COUNT;
        }
        try {
            int bootCount = Settings.Global.getInt(ctx.getContentResolver(), Settings.Global.BOOT_COUNT, -1);
            if (bootCount >= 0) {
                return bootCount;
            }
        } catch (Exception ignored) {
            // Không đọc được BOOT_COUNT -> trả về UNKNOWN_BOOT_COUNT
        }
        return UNKNOWN_BOOT_COUNT;
    }

    private static boolean laTrangThaiHoanThanhHopLe(
            String savedState, String savedSession, long savedEndElapsed
    ) {
        return STATE_FINISHED.equals(savedState)
                && (savedSession == null || savedSession.trim().isEmpty())
                && savedEndElapsed <= 0L;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public long getConLaiMs() {
        return conLaiMs;
    }

    public long getThoiLuongMs() {
        return thoiLuongMs;
    }

    public void khoiPhucTrangThai() {
        String pendingCallbackSession = null;
        long finishedDuration = DEFAULT_DURATION_MS;

        synchronized (LOCK) {
            dungCapNhatUi();

            long savedDuration = prefs.getLong(key("duration_ms"), DEFAULT_DURATION_MS);
            thoiLuongMs = savedDuration > 0L ? savedDuration : DEFAULT_DURATION_MS;
            finishedDuration = thoiLuongMs;

            String savedState = prefs.getString(key("state"), STATE_IDLE);
            long savedRemaining = prefs.getLong(key("remaining_ms"), thoiLuongMs);
            long savedEndElapsed = prefs.getLong(key("end_elapsed_ms"), 0L);
            long savedBootId = prefs.getLong(key("boot_id"), UNKNOWN_BOOT_COUNT);
            String savedSession = prefs.getString(key("session_id"), "");
            lastFinishedSessionId = prefs.getString(key("last_finished_session_id"), "");
            String savedCallbackSession = prefs.getString(key("last_callback_session_id"), "");
            if (lastCallbackSessionId.isEmpty() && !savedCallbackSession.isEmpty()) {
                lastCallbackSessionId = savedCallbackSession;
            }
            daThongBaoHoanThanh = prefs.getBoolean(key("notified_finished"), false);

            long currentBootId = docBootCountHienTai(appContext);

            if (STATE_RUNNING.equals(savedState)) {
                boolean validSession = savedSession != null && !savedSession.trim().isEmpty();
                boolean knownAndSameBoot = savedBootId != UNKNOWN_BOOT_COUNT
                        && currentBootId != UNKNOWN_BOOT_COUNT
                        && savedBootId == currentBootId;

                if (!knownAndSameBoot || savedEndElapsed <= 0L || !validSession) {
                    huyAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, savedSession, alarmRequestCode);
                    boolean coTheTiepTuc = savedRemaining > 0L && savedRemaining < thoiLuongMs;
                    trangThai = coTheTiepTuc ? STATE_PAUSED : STATE_IDLE;
                    conLaiMs = coTheTiepTuc ? savedRemaining : thoiLuongMs;
                    mocKetThucElapsedMs = 0L;
                    bootSessionId = UNKNOWN_BOOT_COUNT;
                    sessionId = "";
                    luuTrangThai();
                    thongBaoCapNhat();
                    return;
                }

                sessionId = savedSession.trim();
                bootSessionId = savedBootId;
                mocKetThucElapsedMs = savedEndElapsed;

                long nowElapsed = SystemClock.elapsedRealtime();
                if (savedEndElapsed > nowElapsed) {
                    conLaiMs = Math.min(savedEndElapsed - nowElapsed, thoiLuongMs);
                    trangThai = STATE_RUNNING;
                    datAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, sessionId, conLaiMs, alarmRequestCode);
                    luuTrangThai();
                    batDauCapNhatUi();
                    thongBaoCapNhat();
                    return;
                } else {
                    trangThai = STATE_RUNNING;
                    conLaiMs = 0L;
                    pendingCallbackSession = hoanTatPhienNoiBo(sessionId, true);
                }
            } else if (STATE_FINISHED.equals(savedState)) {
                trangThai = STATE_FINISHED;
                conLaiMs = 0L;
                mocKetThucElapsedMs = 0L;
                bootSessionId = UNKNOWN_BOOT_COUNT;
                sessionId = "";
                if (!daThongBaoHoanThanh && coQuyenThongBao(appContext)) {
                    String resolvedTitle = prefs.getString(key("title"), tieuDeHocLieu);
                    daThongBaoHoanThanh = guiThongBaoAnToan(appContext, hocLieuId, resolvedTitle, notificationTag, NOTIFICATION_ID);
                    prefs.edit().putBoolean(key("notified_finished"), daThongBaoHoanThanh).commit();
                }
                if (lastFinishedSessionId != null && !lastFinishedSessionId.isEmpty()
                        && !lastFinishedSessionId.equals(lastCallbackSessionId)) {
                    pendingCallbackSession = lastFinishedSessionId;
                }
                thongBaoCapNhat();
            } else if (STATE_PAUSED.equals(savedState)) {
                trangThai = STATE_PAUSED;
                conLaiMs = (savedRemaining > 0L && savedRemaining <= thoiLuongMs) ? savedRemaining : thoiLuongMs;
                mocKetThucElapsedMs = 0L;
                bootSessionId = UNKNOWN_BOOT_COUNT;
                sessionId = "";
                thongBaoCapNhat();
                return;
            } else {
                trangThai = STATE_IDLE;
                conLaiMs = thoiLuongMs;
                mocKetThucElapsedMs = 0L;
                bootSessionId = UNKNOWN_BOOT_COUNT;
                sessionId = "";
                thongBaoCapNhat();
                return;
            }
        }

        phatCallbackNeuCan(pendingCallbackSession, finishedDuration);
    }

    private void phatCallbackNeuCan(String pendingCallbackSession, long durationMs) {
        if (pendingCallbackSession == null || pendingCallbackSession.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            if (listener == null) {
                return;
            }
            if (pendingCallbackSession.equals(lastCallbackSessionId)
                    || pendingCallbackSession.equals(prefs.getString(key("last_callback_session_id"), ""))) {
                return;
            }
            lastCallbackSessionId = pendingCallbackSession;
        }
        listener.onFinished(durationMs);
        synchronized (LOCK) {
            prefs.edit().putString(key("last_callback_session_id"), lastCallbackSessionId).commit();
        }
    }

    public void luuTrangThai() {
        long remainingToSave = conLaiMs;
        if (STATE_RUNNING.equals(trangThai) && mocKetThucElapsedMs > 0L) {
            remainingToSave = Math.max(0L, mocKetThucElapsedMs - SystemClock.elapsedRealtime());
        } else if (STATE_FINISHED.equals(trangThai)) {
            remainingToSave = 0L;
        }

        prefs.edit()
                .putString(key("title"), tieuDeHocLieu)
                .putLong(key("duration_ms"), thoiLuongMs)
                .putLong(key("remaining_ms"), remainingToSave)
                .putLong(key("end_elapsed_ms"), STATE_RUNNING.equals(trangThai) ? mocKetThucElapsedMs : 0L)
                .putLong(key("boot_id"), STATE_RUNNING.equals(trangThai) ? bootSessionId : UNKNOWN_BOOT_COUNT)
                .putString(key("session_id"), STATE_RUNNING.equals(trangThai) ? sessionId : "")
                .putString(key("last_finished_session_id"), lastFinishedSessionId)
                .putString(key("last_callback_session_id"), lastCallbackSessionId)
                .putBoolean(key("notified_finished"), daThongBaoHoanThanh)
                .putString(key("state"), trangThai)
                .apply();
    }
    public void hienThiMenuDieuKhien(Context uiContext) {
        String[] actions = {
                "Đặt lại thời gian",
                "Đặt thời lượng (5 / 10 / 15 / 25 / Tùy chỉnh phút)",
                "Thêm lịch học vào Calendar",
                "Gửi báo cáo phiên qua Email"
        };

        new AlertDialog.Builder(uiContext)
                .setTitle("Pomodoro · " + formatTime(conLaiMs))
                .setItems(actions, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            reset(uiContext);
                            break;
                        case 1:
                            hienThiChonThoiLuong(uiContext);
                            break;
                        case 2:
                            themVaoCalendar(uiContext);
                            break;
                        case 3:
                            guiEmailPhienHoc(uiContext);
                            break;
                        default:
                            break;
                    }
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    public void hienThiChonThoiLuong(Context uiContext) {
        final String[] luaChon = {"5 phút", "10 phút", "15 phút", "25 phút", "Tự nhập số phút..."};
        new AlertDialog.Builder(uiContext)
                .setTitle("Chọn thời gian Pomodoro")
                .setItems(luaChon, (dialog, which) -> {
                    int[] phutMau = {5, 10, 15, 25};
                    if (which < phutMau.length) {
                        datThoiLuongPhut(uiContext, phutMau[which]);
                    } else {
                        hienThiNhapSoPhut(uiContext);
                    }
                })
                .show();
    }

    private void hienThiNhapSoPhut(Context uiContext) {
        final EditText input = new EditText(uiContext);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Nhập số phút (1 - 180)");
        input.setText(String.valueOf(Math.max(1, (int) (thoiLuongMs / 60_000L))));

        new AlertDialog.Builder(uiContext)
                .setTitle("Tự chọn thời gian Pomodoro")
                .setView(input)
                .setPositiveButton("Áp dụng", (dialog, which) -> {
                    String raw = input.getText() != null ? input.getText().toString().trim() : "";
                    if (raw.isEmpty()) {
                        Toast.makeText(uiContext, "Vui lòng nhập số phút", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int phut = Integer.parseInt(raw);
                        if (phut < 1 || phut > 180) {
                            Toast.makeText(uiContext, "Chỉ hỗ trợ từ 1 đến 180 phút", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        datThoiLuongPhut(uiContext, phut);
                    } catch (NumberFormatException e) {
                        Toast.makeText(uiContext, "Số phút không hợp lệ", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    public void datThoiLuongPhut(Context uiContext, int soPhut) {
        if (soPhut < 1 || soPhut > 180) {
            Toast.makeText(uiContext, "Chỉ hỗ trợ từ 1 đến 180 phút", Toast.LENGTH_SHORT).show();
            return;
        }
        synchronized (LOCK) {
            dungCapNhatUi();
            huyAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, sessionId, alarmRequestCode);
            trangThai = STATE_IDLE;
            thoiLuongMs = soPhut * 60 * 1000L;
            conLaiMs = thoiLuongMs;
            mocKetThucElapsedMs = 0L;
            bootSessionId = UNKNOWN_BOOT_COUNT;
            sessionId = "";
            daThongBaoHoanThanh = false;
            luuTrangThai();
            thongBaoCapNhat();
        }
        Toast.makeText(uiContext, "Đã đặt Pomodoro " + soPhut + " phút", Toast.LENGTH_SHORT).show();
    }

    public void toggle(Context uiContext) {
        boolean daHetGioKhiTamDung = false;
        synchronized (LOCK) {
            if (STATE_RUNNING.equals(trangThai)) {
                long nowElapsed = SystemClock.elapsedRealtime();
                if (mocKetThucElapsedMs > 0L) {
                    conLaiMs = Math.max(0L, mocKetThucElapsedMs - nowElapsed);
                }
                if (conLaiMs <= 0L || (mocKetThucElapsedMs > 0L && nowElapsed >= mocKetThucElapsedMs)) {
                    conLaiMs = 0L;
                    daHetGioKhiTamDung = true;
                } else {
                    dungCapNhatUi();
                    huyAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, sessionId, alarmRequestCode);
                    trangThai = STATE_PAUSED;
                    mocKetThucElapsedMs = 0L;
                    bootSessionId = UNKNOWN_BOOT_COUNT;
                    sessionId = "";
                    luuTrangThai();
                    thongBaoCapNhat();
                    Toast.makeText(uiContext, "Đã tạm dừng Pomodoro", Toast.LENGTH_SHORT).show();
                }
            } else {
                if (conLaiMs <= 0L || STATE_FINISHED.equals(trangThai)) {
                    conLaiMs = thoiLuongMs;
                }
                trangThai = STATE_RUNNING;
                sessionId = UUID.randomUUID().toString();
                bootSessionId = docBootCountHienTai(appContext);
                mocKetThucElapsedMs = SystemClock.elapsedRealtime() + conLaiMs;
                daThongBaoHoanThanh = false;
                datAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, sessionId, conLaiMs, alarmRequestCode);
                luuTrangThai();
                batDauCapNhatUi();
                thongBaoCapNhat();
                Toast.makeText(uiContext, "Bắt đầu Pomodoro (" + formatTime(conLaiMs) + ")", Toast.LENGTH_SHORT).show();
            }
        }
        if (daHetGioKhiTamDung) {
            xuLyHoanThanhKhiDangMo();
        }
    }

    private void xuLyHoanThanhKhiDangMo() {
        String pendingCallbackSession;
        synchronized (LOCK) {
            dungCapNhatUi();
            String activeSession = sessionId;
            huyAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, activeSession, alarmRequestCode);
            pendingCallbackSession = hoanTatPhienNoiBo(activeSession, true);
        }

        thongBaoCapNhat();
        phatCallbackNeuCan(pendingCallbackSession, thoiLuongMs);
    }

    private String hoanTatPhienNoiBo(String targetSessionId, boolean requireElapsedReached) {
        if (targetSessionId == null || targetSessionId.trim().isEmpty()) {
            return null;
        }
        String resolvedSession = targetSessionId.trim();

        String savedState = prefs.getString(key("state"), STATE_IDLE);
        String savedSession = prefs.getString(key("session_id"), "");
        long savedEndElapsed = prefs.getLong(key("end_elapsed_ms"), 0L);
        String savedLastFinished = prefs.getString(key("last_finished_session_id"), "");
        String savedCallbackSession = prefs.getString(key("last_callback_session_id"), "");
        boolean alreadyNotified = prefs.getBoolean(key("notified_finished"), daThongBaoHoanThanh);

        boolean alreadyCompletedInPrefs = resolvedSession.equals(savedLastFinished)
                && laTrangThaiHoanThanhHopLe(savedState, savedSession, savedEndElapsed);

        if (!alreadyCompletedInPrefs) {
            if (!STATE_RUNNING.equals(savedState)) {
                return null;
            }
            if (savedSession == null || savedSession.trim().isEmpty()) {
                return null;
            }
            if (!resolvedSession.equals(savedSession.trim())) {
                return null;
            }
            if (requireElapsedReached && (savedEndElapsed <= 0L || savedEndElapsed > SystemClock.elapsedRealtime())) {
                return null;
            }
        }

        trangThai = STATE_FINISHED;
        conLaiMs = 0L;
        mocKetThucElapsedMs = 0L;
        bootSessionId = UNKNOWN_BOOT_COUNT;
        sessionId = "";
        lastFinishedSessionId = resolvedSession;

        if (!alreadyCompletedInPrefs) {
            prefs.edit()
                    .putString(key("title"), tieuDeHocLieu)
                    .putLong(key("duration_ms"), thoiLuongMs)
                    .putLong(key("remaining_ms"), 0L)
                    .putLong(key("end_elapsed_ms"), 0L)
                    .putLong(key("boot_id"), UNKNOWN_BOOT_COUNT)
                    .putString(key("session_id"), "")
                    .putString(key("last_finished_session_id"), lastFinishedSessionId)
                    .putString(key("state"), STATE_FINISHED)
                    .commit();
        }

        if (!alreadyNotified && coQuyenThongBao(appContext)) {
            boolean sent = guiThongBaoAnToan(appContext, hocLieuId, tieuDeHocLieu, notificationTag, NOTIFICATION_ID);
            if (sent) {
                daThongBaoHoanThanh = true;
                prefs.edit().putBoolean(key("notified_finished"), true).commit();
            } else {
                daThongBaoHoanThanh = false;
            }
        } else {
            daThongBaoHoanThanh = alreadyNotified;
        }

        boolean callbackAlreadyFired = resolvedSession.equals(lastCallbackSessionId)
                || resolvedSession.equals(savedCallbackSession);
        return callbackAlreadyFired ? null : resolvedSession;
    }

    public static void xuLyHoanThanhTuNen(
            Context ctx, String hocLieuId, String tieuDe, long thoiLuongMs, String incomingSessionId
    ) {
        if (ctx == null) {
            return;
        }
        String cleanHocLieuId = (hocLieuId == null || hocLieuId.trim().isEmpty()) ? "default" : hocLieuId.trim();
        if (incomingSessionId == null || incomingSessionId.trim().isEmpty()) {
            return;
        }
        String cleanSessionId = incomingSessionId.trim();

        synchronized (LOCK) {
            Context appCtx = ctx.getApplicationContext();
            SharedPreferences sp = appCtx.getSharedPreferences(PREFS_POMODORO, Context.MODE_PRIVATE);

            String savedState = sp.getString(keyFor(cleanHocLieuId, "state"), STATE_IDLE);
            String savedSessionId = sp.getString(keyFor(cleanHocLieuId, "session_id"), "");
            long savedEndElapsed = sp.getLong(keyFor(cleanHocLieuId, "end_elapsed_ms"), 0L);
            long savedBootId = sp.getLong(keyFor(cleanHocLieuId, "boot_id"), UNKNOWN_BOOT_COUNT);
            String savedLastFinished = sp.getString(keyFor(cleanHocLieuId, "last_finished_session_id"), "");
            boolean alreadyNotified = sp.getBoolean(keyFor(cleanHocLieuId, "notified_finished"), false);

            long currentBootId = docBootCountHienTai(appCtx);

            if (cleanSessionId.equals(savedLastFinished)
                    && laTrangThaiHoanThanhHopLe(savedState, savedSessionId, savedEndElapsed)) {
                if (!alreadyNotified && coQuyenThongBao(appCtx)) {
                    String resolvedTitle = (tieuDe != null && !tieuDe.trim().isEmpty())
                            ? tieuDe.trim()
                            : sp.getString(keyFor(cleanHocLieuId, "title"), "Học liệu");
                    String tag = "pomodoro_" + cleanHocLieuId;
                    if (guiThongBaoAnToan(appCtx, cleanHocLieuId, resolvedTitle, tag, NOTIFICATION_ID)) {
                        sp.edit().putBoolean(keyFor(cleanHocLieuId, "notified_finished"), true).commit();
                    }
                }
                return;
            }

            if (!STATE_RUNNING.equals(savedState)) {
                return;
            }
            if (savedSessionId == null || savedSessionId.trim().isEmpty() || !cleanSessionId.equals(savedSessionId.trim())) {
                return;
            }
            if (savedBootId == UNKNOWN_BOOT_COUNT || currentBootId == UNKNOWN_BOOT_COUNT || savedBootId != currentBootId) {
                return;
            }
            if (savedEndElapsed <= 0L || savedEndElapsed > SystemClock.elapsedRealtime()) {
                return;
            }

            String resolvedTitle = (tieuDe != null && !tieuDe.trim().isEmpty())
                    ? tieuDe.trim()
                    : sp.getString(keyFor(cleanHocLieuId, "title"), "Học liệu");

            sp.edit()
                    .putString(keyFor(cleanHocLieuId, "state"), STATE_FINISHED)
                    .putLong(keyFor(cleanHocLieuId, "remaining_ms"), 0L)
                    .putLong(keyFor(cleanHocLieuId, "end_elapsed_ms"), 0L)
                    .putLong(keyFor(cleanHocLieuId, "boot_id"), UNKNOWN_BOOT_COUNT)
                    .putString(keyFor(cleanHocLieuId, "session_id"), "")
                    .putString(keyFor(cleanHocLieuId, "last_finished_session_id"), cleanSessionId)
                    .commit();

            if (!alreadyNotified && coQuyenThongBao(appCtx)) {
                String tag = "pomodoro_" + cleanHocLieuId;
                if (guiThongBaoAnToan(appCtx, cleanHocLieuId, resolvedTitle, tag, NOTIFICATION_ID)) {
                    sp.edit().putBoolean(keyFor(cleanHocLieuId, "notified_finished"), true).commit();
                }
            }
        }
    }

    public void reset(Context uiContext) {
        synchronized (LOCK) {
            dungCapNhatUi();
            huyAlarm(appContext, hocLieuId, tieuDeHocLieu, thoiLuongMs, sessionId, alarmRequestCode);
            trangThai = STATE_IDLE;
            conLaiMs = thoiLuongMs;
            mocKetThucElapsedMs = 0L;
            bootSessionId = UNKNOWN_BOOT_COUNT;
            sessionId = "";
            daThongBaoHoanThanh = false;
            luuTrangThai();
            thongBaoCapNhat();
        }
        Toast.makeText(uiContext, "Đã đặt lại Pomodoro", Toast.LENGTH_SHORT).show();
    }

    public void release() {
        synchronized (LOCK) {
            luuTrangThai();
            dungCapNhatUi();
            mocKetThucElapsedMs = 0L;
        }
    }

    private void batDauCapNhatUi() {
        dungCapNhatUi();
        uiHandler.postDelayed(tickRunnable, TICK_INTERVAL_MS);
    }

    private void dungCapNhatUi() {
        uiHandler.removeCallbacks(tickRunnable);
    }

    private void thongBaoCapNhat() {
        if (listener != null) {
            listener.onStateChanged(conLaiMs, thoiLuongMs, trangThai);
        }
    }

    private static PendingIntent taoAlarmPendingIntent(
            Context ctx, String hocLieuId, String tieuDe, long thoiLuongMs, String sessionId, int requestCode
    ) {
        String safeSession = (sessionId == null || sessionId.trim().isEmpty()) ? "none" : sessionId.trim();
        Intent intent = new Intent(ctx, PomodoroReceiver.class);
        intent.setData(Uri.parse("edutier://pomodoro/" + Uri.encode(hocLieuId) + "/" + Uri.encode(safeSession)));
        intent.putExtra(PomodoroReceiver.EXTRA_HOC_LIEU_ID, hocLieuId);
        intent.putExtra(PomodoroReceiver.EXTRA_TIEU_DE, tieuDe);
        intent.putExtra(PomodoroReceiver.EXTRA_THOI_LUONG_MS, thoiLuongMs);
        intent.putExtra(PomodoroReceiver.EXTRA_SESSION_ID, sessionId);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(ctx, requestCode, intent, flags);
    }

    private static void datAlarm(
            Context ctx, String hocLieuId, String tieuDe, long thoiLuongMs, String sessionId, long delayMs, int requestCode
    ) {
        AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        long triggerAtElapsed = SystemClock.elapsedRealtime() + Math.max(0L, delayMs);
        PendingIntent pendingIntent = taoAlarmPendingIntent(ctx, hocLieuId, tieuDe, thoiLuongMs, sessionId, requestCode);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pendingIntent);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAtElapsed, pendingIntent);
        }
    }

    private static void huyAlarm(
            Context ctx, String hocLieuId, String tieuDe, long thoiLuongMs, String sessionId, int requestCode
    ) {
        AlarmManager alarmManager = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;
        PendingIntent pendingIntent = taoAlarmPendingIntent(ctx, hocLieuId, tieuDe, thoiLuongMs, sessionId, requestCode);
        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    private static void taoNotificationChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Nhắc nhở Pomodoro",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Thông báo khi hoàn thành phiên học Pomodoro");
            NotificationManager manager = ctx.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private static boolean coQuyenThongBao(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private static boolean guiThongBaoAnToan(
            Context ctx, String hocLieuId, String tieuDe, String tag, int notifId
    ) {
        if (!coQuyenThongBao(ctx)) {
            return false;
        }
        NotificationManager manager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) {
            return false;
        }
        taoNotificationChannel(ctx);
        String safeTitle = (tieuDe == null || tieuDe.trim().isEmpty()) ? "Học liệu" : tieuDe.trim();
        Bitmap logoBitmap = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.logo1);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo1)
                .setLargeIcon(logoBitmap)
                .setContentTitle("Hoàn thành Pomodoro · #" + hocLieuId)
                .setContentText("Đã xong phiên học: " + safeTitle)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        try {
            manager.notify(tag, notifId, builder.build());
            return true;
        } catch (SecurityException e) {
            return false;
        }
    }

    private void themVaoCalendar(Context uiContext) {
        long thoiLuongSuKienMs = STATE_RUNNING.equals(trangThai) && conLaiMs > 0L
                ? conLaiMs
                : thoiLuongMs;
        long batDau = System.currentTimeMillis();
        long ketThuc = batDau + thoiLuongSuKienMs;

        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, "Pomodoro: " + tieuDeHocLieu)
                .putExtra(CalendarContract.Events.DESCRIPTION, "Phiên tập trung học liệu EduTier")
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, batDau)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, ketThuc);

        try {
            uiContext.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(uiContext, "Không tìm thấy ứng dụng Lịch", Toast.LENGTH_SHORT).show();
        }
    }

    private void guiEmailPhienHoc(Context uiContext) {
        long soPhut = Math.max(1L, thoiLuongMs / 60_000L);
        String moTaTrangThai = STATE_FINISHED.equals(trangThai)
                ? "Đã hoàn thành phiên Pomodoro " + soPhut + " phút"
                : "Phiên Pomodoro " + soPhut + " phút (trạng thái hiện tại: " + trangThai + ", còn lại " + formatTime(conLaiMs) + ")";

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Phiên học Pomodoro: " + tieuDeHocLieu);
        intent.putExtra(Intent.EXTRA_TEXT, moTaTrangThai + " cho học liệu: " + tieuDeHocLieu);

        try {
            uiContext.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(uiContext, "Không tìm thấy ứng dụng Email", Toast.LENGTH_SHORT).show();
        }
    }

    public static String formatTime(long millis) {
        long tongGiay = Math.max(0L, (millis + 999L) / 1000L);
        long phut = tongGiay / 60L;
        long giay = tongGiay % 60L;
        return String.format(Locale.US, "%02d:%02d", phut, giay);
    }
}