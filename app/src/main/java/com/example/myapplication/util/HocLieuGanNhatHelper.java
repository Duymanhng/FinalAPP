package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.database.DongBoFirebase;

import java.util.HashSet;
import java.util.Set;

/**
 * Lưu trữ và truy xuất mã học liệu được người dùng mở/đọc gần nhất
 * cùng tập hợp học liệu duy nhất đã click xem theo từng tài khoản.
 */
public class HocLieuGanNhatHelper {

    private static final String PREF_NAME = "EDUTIER_RECENT_MATERIAL";
    private static final String PREFIX_ID = "last_id_";
    private static final String PREFIX_TIME = "last_time_";
    private static final String PREFIX_VIEWED_SET = "viewed_ids_";

    private HocLieuGanNhatHelper() {
    }

    public static void luuHocLieuGanNhat(Context context, String hocLieuId) {
        if (context == null || hocLieuId == null || hocLieuId.trim().isEmpty()) return;
        String ma = hocLieuId.trim();
        String userId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        Set<String> cu = prefs.getStringSet(PREFIX_VIEWED_SET + userId, null);
        Set<String> daXem = cu != null ? new HashSet<>(cu) : new HashSet<>();
        daXem.add(ma);

        prefs.edit()
                .putString(PREFIX_ID + userId, ma)
                .putLong(PREFIX_TIME + userId, System.currentTimeMillis())
                .putStringSet(PREFIX_VIEWED_SET + userId, daXem)
                .apply();
    }

    public static int layTongHocLieuDaHoc(Context context) {
        if (context == null) return 0;
        String userId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> daXem = prefs.getStringSet(PREFIX_VIEWED_SET + userId, null);
        return daXem != null ? daXem.size() : 0;
    }

    public static String layHocLieuGanNhatId(Context context) {
        if (context == null) return "";
        String userId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String id = prefs.getString(PREFIX_ID + userId, "");
        return id == null ? "" : id.trim();
    }
}
