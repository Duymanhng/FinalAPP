package com.example.myapplication.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.myapplication.ChiTietHocLieuActivity;
import com.example.myapplication.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LichOnTapReceiver extends BroadcastReceiver {

    public static final String CHANNEL_ID = "edutier_lich_on_tap_channel";
    public static final String CHANNEL_NAME = "Nhắc lịch ôn tập học liệu";

    public static final String EXTRA_MA_LICH = "extra_ma_lich";
    public static final String EXTRA_MA_HOC_LIEU = "extra_ma_hoc_lieu";
    public static final String EXTRA_TIEU_DE = "extra_tieu_de";
    public static final String EXTRA_MO_TA = "extra_mo_ta";
    public static final String EXTRA_THOI_GIAN_ON_TAP = "extra_thoi_gian_on_tap";

    private static final long DU_PHONG_BAT_DAU = 2_000_000_100L;
    private static final long DU_PHONG_TOI_DA = Integer.MAX_VALUE;
    private static final long DU_PHONG_KHOANG = DU_PHONG_TOI_DA - DU_PHONG_BAT_DAU + 1L;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }

        int maLich = intent.getIntExtra(EXTRA_MA_LICH, -1);
        String maHocLieu = intent.getStringExtra(EXTRA_MA_HOC_LIEU);
        String tieuDe = intent.getStringExtra(EXTRA_TIEU_DE);
        String moTa = intent.getStringExtra(EXTRA_MO_TA);
        long thoiGianOnTap = intent.getLongExtra(EXTRA_THOI_GIAN_ON_TAP, -1L);

        String tenHocLieu = (tieuDe != null && !tieuDe.trim().isEmpty())
                ? tieuDe.trim()
                : "Học liệu";
        String moTaHocLieu = (moTa != null) ? moTa.trim() : "";

        String thoiGianText = "";
        if (thoiGianOnTap > 0L) {
            thoiGianText = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(new Date(thoiGianOnTap));
        }

        String tieuDeThongBao = "Ôn tập " + tenHocLieu;
        StringBuilder noiDungBuilder = new StringBuilder();
        if (!thoiGianText.isEmpty()) {
            noiDungBuilder.append("Thời gian: ").append(thoiGianText);
        }
        if (!moTaHocLieu.isEmpty()) {
            if (noiDungBuilder.length() > 0) {
                noiDungBuilder.append(" · ");
            }
            noiDungBuilder.append(moTaHocLieu);
        }
        if (noiDungBuilder.length() == 0) {
            noiDungBuilder.append("Đến giờ ôn tập học liệu ").append(tenHocLieu);
        }
        String noiDungThongBao = noiDungBuilder.toString();

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Thông báo nhắc lịch ôn tập học liệu EduTier");
            notificationManager.createNotificationChannel(channel);
        }

        Intent moChiTietIntent = new Intent(context, ChiTietHocLieuActivity.class);
        moChiTietIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (maHocLieu != null && !maHocLieu.trim().isEmpty()) {
            moChiTietIntent.putExtra(DieuHuongManHinh.EXTRA_MA_HOC_LIEU, maHocLieu.trim());
        }

        int requestCodeThongBao = taoRequestCodeThongBao(maLich, maHocLieu, thoiGianOnTap);

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent contentPendingIntent = PendingIntent.getActivity(
                context,
                requestCodeThongBao,
                moChiTietIntent,
                pendingFlags
        );

        Bitmap logoBitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.logo1);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo1)
                .setLargeIcon(logoBitmap)
                .setContentTitle(tieuDeThongBao)
                .setContentText(noiDungThongBao)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(noiDungThongBao))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent);

        notificationManager.notify(requestCodeThongBao, builder.build());
    }

    private int taoRequestCodeThongBao(int maLich, String maHocLieu, long thoiGianOnTap) {
        if (maLich > 0) {
            return maLich;
        }

        long goc = System.currentTimeMillis();
        if (thoiGianOnTap > 0L) {
            goc = (goc * 31L) + thoiGianOnTap;
        }
        String maHlChuan = (maHocLieu != null) ? maHocLieu.trim() : "";
        if (!maHlChuan.isEmpty()) {
            goc = (goc * 31L) + ((long) maHlChuan.hashCode() & 0xffffffffL);
        }

        long offset = Math.floorMod(goc, DU_PHONG_KHOANG);
        return (int) (DU_PHONG_BAT_DAU + offset);
    }
}