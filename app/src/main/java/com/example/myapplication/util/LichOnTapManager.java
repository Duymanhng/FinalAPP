package com.example.myapplication.util;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LichOnTapManager {

    public static final String EXTRA_MA_LICH = "extra_ma_lich";
    public static final String EXTRA_MA_HOC_LIEU = LichOnTapReceiver.EXTRA_MA_HOC_LIEU;
    public static final String EXTRA_TIEU_DE = LichOnTapReceiver.EXTRA_TIEU_DE;
    public static final String EXTRA_MO_TA = LichOnTapReceiver.EXTRA_MO_TA;
    public static final String EXTRA_THOI_GIAN_ON_TAP = LichOnTapReceiver.EXTRA_THOI_GIAN_ON_TAP;

    public static final int LOAI_BAO_THUC_THAT_BAI = 0;
    public static final int LOAI_BAO_THUC_CHINH_XAC = 1;
    public static final int LOAI_BAO_THUC_KHONG_CHINH_XAC = 2;

    private static final int MA_LICH_KHONG_HOP_LE = -1;

    private static final String PREF_NAME = "edutier_lich_on_tap_prefs";
    private static final String KEY_DANH_SACH_LICH = "danh_sach_lich_on_tap";
    private static final String KEY_BO_DEM_ID = "bo_dem_id_lich";
    private static final int MA_LICH_BAT_DAU = 1001;
    private static final int MA_LICH_TOI_DA = 2_000_000_000;

    public static class LichOnTapItem {
        public final int maLich;
        public final String maHocLieu;
        public final String tieuDe;
        public final String moTa;
        public final long thoiGianOnTapMillis;

        public LichOnTapItem(
                int maLich,
                String maHocLieu,
                String tieuDe,
                String moTa,
                long thoiGianOnTapMillis
        ) {
            this.maLich = maLich;
            this.maHocLieu = maHocLieu != null ? maHocLieu.trim() : "";
            this.tieuDe = tieuDe != null ? tieuDe.trim() : "";
            this.moTa = moTa != null ? moTa : "";
            this.thoiGianOnTapMillis = thoiGianOnTapMillis;
        }

        public boolean hopLe() {
            return maLich > 0
                    && !maHocLieu.isEmpty()
                    && !tieuDe.isEmpty()
                    && thoiGianOnTapMillis > 0L;
        }

        public JSONObject toJson() throws JSONException {
            JSONObject obj = new JSONObject();
            obj.put("maLich", maLich);
            obj.put("maHocLieu", maHocLieu);
            obj.put("tieuDe", tieuDe);
            obj.put("moTa", moTa);
            obj.put("thoiGianOnTapMillis", thoiGianOnTapMillis);
            return obj;
        }

        public static LichOnTapItem fromJson(JSONObject obj) throws JSONException {
            int id = obj.getInt("maLich");
            String maHl = obj.optString("maHocLieu", "");
            String td = obj.optString("tieuDe", "");
            String mt = obj.optString("moTa", "");
            long thoiGian = obj.getLong("thoiGianOnTapMillis");
            return new LichOnTapItem(id, maHl, td, mt, thoiGian);
        }
    }

    private final Context appContext;
    private final SharedPreferences prefs;
    private final AlarmManager alarmManager;

    public LichOnTapManager(Context context) {
        this.appContext = context.getApplicationContext();
        this.prefs = this.appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.alarmManager = (AlarmManager) this.appContext.getSystemService(Context.ALARM_SERVICE);
    }

    public boolean taoLichOnTap(
            String maHocLieu,
            String tieuDe,
            String moTa,
            long thoiGianOnTapMillis
    ) {
        int trangThai = taoLichOnTapKemTrangThai(maHocLieu, tieuDe, moTa, thoiGianOnTapMillis);
        return trangThai == LOAI_BAO_THUC_CHINH_XAC
                || trangThai == LOAI_BAO_THUC_KHONG_CHINH_XAC;
    }

    public int taoLichOnTapKemTrangThai(
            String maHocLieu,
            String tieuDe,
            String moTa,
            long thoiGianOnTapMillis
    ) {
        String maHlChuan = maHocLieu != null ? maHocLieu.trim() : "";
        String tieuDeChuan = tieuDe != null ? tieuDe.trim() : "";
        long hienTai = System.currentTimeMillis();

        if (maHlChuan.isEmpty() || tieuDeChuan.isEmpty()) {
            return LOAI_BAO_THUC_THAT_BAI;
        }
        if (thoiGianOnTapMillis <= hienTai) {
            return LOAI_BAO_THUC_THAT_BAI;
        }
        if (alarmManager == null) {
            return LOAI_BAO_THUC_THAT_BAI;
        }

        List<LichOnTapItem> danhSachHienTai = layTatCaLichHopLe();
        int maLich = sinhMaLichMoi(danhSachHienTai);
        if (maLich <= 0) {
            return LOAI_BAO_THUC_THAT_BAI;
        }

        LichOnTapItem item = new LichOnTapItem(
                maLich,
                maHlChuan,
                tieuDeChuan,
                moTa != null ? moTa : "",
                thoiGianOnTapMillis
        );

        PendingIntent pendingIntent = taoPendingIntentChoLich(item);
        if (pendingIntent == null) {
            return LOAI_BAO_THUC_THAT_BAI;
        }

        int loaiBaoThuc = lenLichAlarm(alarmManager, thoiGianOnTapMillis, pendingIntent);
        if (loaiBaoThuc != LOAI_BAO_THUC_CHINH_XAC
                && loaiBaoThuc != LOAI_BAO_THUC_KHONG_CHINH_XAC) {
            pendingIntent.cancel();
            return LOAI_BAO_THUC_THAT_BAI;
        }

        danhSachHienTai.add(item);
        luuDanhSachLich(danhSachHienTai);
        return loaiBaoThuc;
    }

    public boolean huyLichTheoMaLich(int maLich) {
        if (maLich <= 0) {
            return false;
        }
        List<LichOnTapItem> danhSach = layTatCaLichHopLe();
        List<LichOnTapItem> danhSachConLai = new ArrayList<>();
        LichOnTapItem canXoa = null;

        for (LichOnTapItem item : danhSach) {
            if (item.maLich == maLich && canXoa == null) {
                canXoa = item;
            } else {
                danhSachConLai.add(item);
            }
        }

        if (canXoa == null) {
            return false;
        }

        huyAlarmChoItem(canXoa);
        luuDanhSachLich(danhSachConLai);
        return true;
    }

    public void huyTatCaLichCuaHocLieu(String maHocLieu) {
        String maHlChuan = maHocLieu != null ? maHocLieu.trim() : "";
        if (maHlChuan.isEmpty()) {
            return;
        }

        List<LichOnTapItem> danhSach = layTatCaLichHopLe();
        List<LichOnTapItem> conLai = new ArrayList<>();
        boolean coThayDoi = false;

        for (LichOnTapItem item : danhSach) {
            if (maHlChuan.equals(item.maHocLieu)) {
                huyAlarmChoItem(item);
                coThayDoi = true;
            } else {
                conLai.add(item);
            }
        }

        if (coThayDoi) {
            luuDanhSachLich(conLai);
        }
    }

    public List<LichOnTapItem> layTatCaLich() {
        return layTatCaLichHopLe();
    }

    public List<LichOnTapItem> layLichTheoHocLieu(String maHocLieu) {
        List<LichOnTapItem> ketQua = new ArrayList<>();
        String maHlChuan = maHocLieu != null ? maHocLieu.trim() : "";
        if (maHlChuan.isEmpty()) {
            return ketQua;
        }
        for (LichOnTapItem item : layTatCaLichHopLe()) {
            if (maHlChuan.equals(item.maHocLieu)) {
                ketQua.add(item);
            }
        }
        return ketQua;
    }

    public int khoiPhucCacLichConHieuLuc() {
        if (alarmManager == null) {
            return 0;
        }

        long hienTai = System.currentTimeMillis();
        List<LichOnTapItem> danhSachHienTai = layTatCaLichHopLe();
        List<LichOnTapItem> danhSachLuuGi = new ArrayList<>();
        int soLuongKhoiPhuc = 0;

        for (LichOnTapItem item : danhSachHienTai) {
            if (item.thoiGianOnTapMillis <= hienTai) {
                continue;
            }

            PendingIntent pendingIntent = taoPendingIntentChoLich(item);
            if (pendingIntent == null) {
                danhSachLuuGi.add(item);
                continue;
            }

            int loaiBaoThuc = lenLichAlarm(alarmManager, item.thoiGianOnTapMillis, pendingIntent);
            if (loaiBaoThuc == LOAI_BAO_THUC_CHINH_XAC
                    || loaiBaoThuc == LOAI_BAO_THUC_KHONG_CHINH_XAC) {
                soLuongKhoiPhuc++;
            }
            danhSachLuuGi.add(item);
        }

        luuDanhSachLich(danhSachLuuGi);
        return soLuongKhoiPhuc;
    }

    public void donDepLichDaQuaHan() {
        long hienTai = System.currentTimeMillis();
        List<LichOnTapItem> danhSach = layTatCaLichHopLe();
        List<LichOnTapItem> conHieuLuc = new ArrayList<>();
        boolean coThayDoi = false;

        for (LichOnTapItem item : danhSach) {
            if (item.thoiGianOnTapMillis > hienTai) {
                conHieuLuc.add(item);
            } else {
                coThayDoi = true;
            }
        }

        if (coThayDoi) {
            luuDanhSachLich(conHieuLuc);
        }
    }

    private int sinhMaLichMoi(List<LichOnTapItem> danhSachHienTai) {
        Set<Integer> tapIdDaDung = new HashSet<>();
        for (LichOnTapItem item : danhSachHienTai) {
            if (item != null && item.maLich > 0) {
                tapIdDaDung.add(item.maLich);
            }
        }

        long tongSoIdKhaDung = (long) MA_LICH_TOI_DA - (long) MA_LICH_BAT_DAU + 1L;
        if (tongSoIdKhaDung <= 0L || tapIdDaDung.size() >= tongSoIdKhaDung) {
            return MA_LICH_KHONG_HOP_LE;
        }

        int current = prefs.getInt(KEY_BO_DEM_ID, MA_LICH_BAT_DAU - 1);
        long nextCandidate = (long) current + 1L;
        if (nextCandidate < MA_LICH_BAT_DAU || nextCandidate > MA_LICH_TOI_DA) {
            nextCandidate = MA_LICH_BAT_DAU;
        }

        int candidate = (int) nextCandidate;
        long soLanKiemTra = 0L;
        while (tapIdDaDung.contains(candidate) && soLanKiemTra < tongSoIdKhaDung) {
            if ((long) candidate + 1L > MA_LICH_TOI_DA) {
                candidate = MA_LICH_BAT_DAU;
            } else {
                candidate++;
            }
            soLanKiemTra++;
        }

        if (tapIdDaDung.contains(candidate)) {
            return MA_LICH_KHONG_HOP_LE;
        }

        prefs.edit().putInt(KEY_BO_DEM_ID, candidate).apply();
        return candidate;
    }

    private Intent taoIntentChoLich(LichOnTapItem item) {
        Intent intent = new Intent(appContext, LichOnTapReceiver.class);
        intent.putExtra(EXTRA_MA_LICH, item.maLich);
        intent.putExtra(EXTRA_MA_HOC_LIEU, item.maHocLieu);
        intent.putExtra(EXTRA_TIEU_DE, item.tieuDe);
        intent.putExtra(EXTRA_MO_TA, item.moTa);
        intent.putExtra(EXTRA_THOI_GIAN_ON_TAP, item.thoiGianOnTapMillis);
        return intent;
    }

    private PendingIntent taoPendingIntentChoLich(LichOnTapItem item) {
        Intent intent = taoIntentChoLich(item);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(
                appContext,
                item.maLich,
                intent,
                flags
        );
    }

    private void huyAlarmChoItem(LichOnTapItem item) {
        if (alarmManager == null) {
            return;
        }
        Intent intent = taoIntentChoLich(item);
        int flags = PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent existing = PendingIntent.getBroadcast(
                appContext,
                item.maLich,
                intent,
                flags
        );
        if (existing != null) {
            alarmManager.cancel(existing);
            existing.cancel();
        }
    }

    private int lenLichAlarm(AlarmManager manager, long triggerAtMillis, PendingIntent operation) {
        if (manager == null || operation == null) {
            return LOAI_BAO_THUC_THAT_BAI;
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (manager.canScheduleExactAlarms()) {
                    manager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerAtMillis,
                            operation
                    );
                    return LOAI_BAO_THUC_CHINH_XAC;
                }
                manager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        operation
                );
                return LOAI_BAO_THUC_KHONG_CHINH_XAC;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                manager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        operation
                );
                return LOAI_BAO_THUC_CHINH_XAC;
            }
            manager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    operation
            );
            return LOAI_BAO_THUC_CHINH_XAC;
        } catch (SecurityException e) {
            try {
                manager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        operation
                );
                return LOAI_BAO_THUC_KHONG_CHINH_XAC;
            } catch (Exception ignored) {
                return LOAI_BAO_THUC_THAT_BAI;
            }
        } catch (Exception ignored) {
            return LOAI_BAO_THUC_THAT_BAI;
        }
    }

    private List<LichOnTapItem> layTatCaLichHopLe() {
        List<LichOnTapItem> ketQua = new ArrayList<>();
        Set<Integer> idDaThay = new HashSet<>();
        String rawJson = prefs.getString(KEY_DANH_SACH_LICH, "[]");
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                LichOnTapItem item = LichOnTapItem.fromJson(obj);
                if (item.hopLe() && !idDaThay.contains(item.maLich)) {
                    idDaThay.add(item.maLich);
                    ketQua.add(item);
                }
            }
        } catch (JSONException e) {
            ketQua.clear();
        }
        return ketQua;
    }

    private void luuDanhSachLich(List<LichOnTapItem> danhSach) {
        JSONArray array = new JSONArray();
        for (LichOnTapItem item : danhSach) {
            if (item != null && item.hopLe()) {
                try {
                    array.put(item.toJson());
                } catch (JSONException ignored) {
                }
            }
        }
        prefs.edit().putString(KEY_DANH_SACH_LICH, array.toString()).apply();
    }
}