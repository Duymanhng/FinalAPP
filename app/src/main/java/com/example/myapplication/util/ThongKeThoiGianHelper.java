package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.database.DongBoFirebase;

import java.util.Calendar;
import java.util.Locale;

/**
 * Lưu trữ và truy xuất thời gian hoạt động thực tế trong ứng dụng theo từng ngày (T2 -> CN)
 * của tuần hiện tại, tách biệt theo tài khoản người dùng.
 */
public class ThongKeThoiGianHelper {

    private static final String PREF_NAME = "EDUTIER_WEEKLY_STATS";
    public static final int SO_NGAY_TRONG_TUAN = 7;

    private ThongKeThoiGianHelper() {
    }

    /**
     * Cộng thêm thời gian sử dụng (tính bằng mili-giây) vào ngày hôm nay.
     */
    public static void congThoiGian(Context context, long elapsedMs) {
        if (context == null || elapsedMs <= 0) return;

        Calendar cal = taoCalendarTuanChuan();
        int dayIndex = layChiSoNgayTrongTuan(cal); // 0 = T2 ... 6 = CN
        String key = taoKeyNgay(context, cal, dayIndex);

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        long cuMs = prefs.getLong(key, 0L);
        prefs.edit().putLong(key, cuMs + elapsedMs).apply();
    }

    /**
     * Trả về mảng 7 phần tử (giây) tương ứng T2..CN của tuần hiện tại.
     */
    public static long[] layThoiGianTuanNayGiay(Context context) {
        long[] ketQua = new long[SO_NGAY_TRONG_TUAN];
        if (context == null) return ketQua;

        Calendar cal = taoCalendarTuanChuan();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        for (int i = 0; i < SO_NGAY_TRONG_TUAN; i++) {
            long ms = prefs.getLong(taoKeyNgay(context, cal, i), 0L);
            ketQua[i] = ms / 1000L;
        }
        return ketQua;
    }

    /**
     * Trả về chỉ số ngày hôm nay (0 = T2 ... 6 = CN).
     */
    public static int layChiSoHomNay() {
        return layChiSoNgayTrongTuan(taoCalendarTuanChuan());
    }

    public static long layTongThoiGianTuanNayGiay(Context context) {
        long[] theoNgay = layThoiGianTuanNayGiay(context);
        long tong = 0L;
        for (long g : theoNgay) {
            tong += g;
        }
        return tong;
    }

    public static String dinhDangGioTuanNgan(long tongGiay) {
        if (tongGiay <= 0) {
            return "0g 0p";
        }
        if (tongGiay < 60) {
            return tongGiay + " giây";
        }
        long tongPhut = tongGiay / 60;
        long gio = tongPhut / 60;
        long phut = tongPhut % 60;
        return gio + "g " + phut + "p";
    }

    public static String dinhDangTongThoiGian(long tongGiay) {
        if (tongGiay <= 0) {
            return "0 phút";
        }
        if (tongGiay < 60) {
            return tongGiay + " giây";
        }
        long tongPhut = tongGiay / 60;
        if (tongPhut < 60) {
            return tongPhut + " phút";
        }
        long gio = tongPhut / 60;
        long phut = tongPhut % 60;
        if (phut == 0) {
            return gio + " giờ";
        }
        return gio + " giờ " + phut + " phút";
    }

    private static Calendar taoCalendarTuanChuan() {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        return cal;
    }

    private static int layChiSoNgayTrongTuan(Calendar cal) {
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        switch (dow) {
            case Calendar.MONDAY:
                return 0;
            case Calendar.TUESDAY:
                return 1;
            case Calendar.WEDNESDAY:
                return 2;
            case Calendar.THURSDAY:
                return 3;
            case Calendar.FRIDAY:
                return 4;
            case Calendar.SATURDAY:
                return 5;
            case Calendar.SUNDAY:
            default:
                return 6;
        }
    }

    private static String taoKeyNgay(Context context, Calendar cal, int dayIndex) {
        String userId = DongBoFirebase.layUserIdHienTai(context);
        int year = cal.get(Calendar.YEAR);
        int week = cal.get(Calendar.WEEK_OF_YEAR);
        int month = cal.get(Calendar.MONTH);
        if (week == 1 && month == Calendar.DECEMBER) {
            year++;
        } else if (week >= 52 && month == Calendar.JANUARY) {
            year--;
        }
        return String.format(Locale.US, "ms_%s_%d_W%02d_D%d", userId, year, week, dayIndex);
    }
}
