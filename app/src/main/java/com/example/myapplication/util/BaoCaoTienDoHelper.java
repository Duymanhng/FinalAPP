package com.example.myapplication.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.widget.Toast;

import com.example.myapplication.DanhSachHocLieuActivity;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TienDoCaNhan;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class BaoCaoTienDoHelper {

    public static final class BaoCaoTienDo {
        public final String tieuDeEmail;
        public final String noiDung;
        public final int tongHocLieu;
        public final int soDaHoanThanh;
        public final int soYeuThich;
        public final int soCoGhiChu;
        public final double tyLeHoanThanh;

        public BaoCaoTienDo(
                String tieuDeEmail,
                String noiDung,
                int tongHocLieu,
                int soDaHoanThanh,
                int soYeuThich,
                int soCoGhiChu,
                double tyLeHoanThanh
        ) {
            this.tieuDeEmail = tieuDeEmail;
            this.noiDung = noiDung;
            this.tongHocLieu = tongHocLieu;
            this.soDaHoanThanh = soDaHoanThanh;
            this.soYeuThich = soYeuThich;
            this.soCoGhiChu = soCoGhiChu;
            this.tyLeHoanThanh = tyLeHoanThanh;
        }
    }

    private BaoCaoTienDoHelper() {
    }

    public static String chuanHoaScopeUser(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return "guest";
        }
        return userId.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    public static SharedPreferences layPrefsHoanThanhTheoUser(Context context, String userId) {
        String scope = chuanHoaScopeUser(userId);
        return context.getSharedPreferences(
                DanhSachHocLieuActivity.PREFS_TIEN_DO + "_" + scope,
                Context.MODE_PRIVATE
        );
    }

    public static String layKeyHoanThanhTheoUser(String userId) {
        return DanhSachHocLieuActivity.KEY_DS_HOAN_THANH + "_" + chuanHoaScopeUser(userId);
    }

    public static Set<String> layTapMaHoanThanhTheoUser(Context context, String userId) {
        SharedPreferences userPrefs = layPrefsHoanThanhTheoUser(context, userId);
        String keyTheoUser = layKeyHoanThanhTheoUser(userId);
        Set<String> raw = userPrefs.getStringSet(keyTheoUser, Collections.emptySet());
        return raw != null ? new HashSet<>(raw) : new HashSet<>();
    }

    public static BaoCaoTienDo tongHopBaoCao(
            Context context,
            DatabaseHelper db,
            String userId,
            String hoTen,
            String email
    ) {
        List<HocLieu> dsHocLieu = db != null ? db.layTatCaHocLieu() : Collections.emptyList();
        List<TienDoCaNhan> dsTienDo = (db != null && userId != null && !userId.trim().isEmpty())
                ? db.layTienDoTheoUser(userId.trim())
                : Collections.emptyList();

        Set<String> dsMaHoanThanh = layTapMaHoanThanhTheoUser(context, userId);

        Map<String, TienDoCaNhan> mapTienDo = new HashMap<>();
        for (TienDoCaNhan td : dsTienDo) {
            if (td != null && td.getHocLieuId() != null && !td.getHocLieuId().trim().isEmpty()) {
                mapTienDo.put(td.getHocLieuId().trim(), td);
            }
        }

        int tongHocLieu = dsHocLieu.size();
        int soDaHoanThanh = 0;
        int soYeuThich = 0;
        int soCoGhiChu = 0;
        StringBuilder chiTiet = new StringBuilder();

        for (HocLieu hl : dsHocLieu) {
            String id = hl.getId() != null ? hl.getId().trim() : "";
            TienDoCaNhan td = !id.isEmpty() ? mapTienDo.get(id) : null;
            boolean daXong = (!id.isEmpty() && dsMaHoanThanh.contains(id))
                    || (td != null && td.getPhanTramDoc() >= 100);
            boolean yeuThich = td != null && td.isYeuThich();
            boolean coGhiChu = td != null && td.getGhiChu() != null && !td.getGhiChu().trim().isEmpty();

            if (daXong) soDaHoanThanh++;
            if (yeuThich) soYeuThich++;
            if (coGhiChu) soCoGhiChu++;

            int phanTram = daXong ? 100 : (td != null ? Math.max(0, Math.min(100, td.getPhanTramDoc())) : 0);
            String tenHl = (hl.getTieuDe() != null && !hl.getTieuDe().trim().isEmpty()) ? hl.getTieuDe().trim() : id;
            chiTiet.append("- ").append(tenHl)
                    .append(": ").append(phanTram).append("%")
                    .append(daXong ? " (Hoàn thành)" : "")
                    .append(yeuThich ? " [Yêu thích]" : "")
                    .append("\n");
        }

        double tyLe = tongHocLieu > 0 ? (soDaHoanThanh * 100.0) / tongHocLieu : 0.0;
        String tenNguoiHoc = (hoTen != null && !hoTen.trim().isEmpty())
                ? hoTen.trim()
                : ((email != null && !email.trim().isEmpty()) ? email.trim() : "Sinh viên");
        String emailHienThi = (email != null && !email.trim().isEmpty()) ? email.trim() : "Chưa cập nhật";

        String tieuDeEmail = "Báo cáo tiến độ học tập EduTier - " + tenNguoiHoc;
        StringBuilder noiDung = new StringBuilder();
        noiDung.append("BÁO CÁO TIẾN ĐỘ HỌC TẬP - EDUTIER\n")
                .append("Người học: ").append(tenNguoiHoc).append("\n")
                .append("Email: ").append(emailHienThi).append("\n")
                .append("Hoàn thành: ").append(soDaHoanThanh).append("/").append(tongHocLieu).append(" học liệu\n")
                .append(String.format(Locale.ROOT, "Tỷ lệ hoàn thành: %.1f%%\n", tyLe))
                .append("Yêu thích: ").append(soYeuThich).append(" học liệu\n")
                .append("Có ghi chú: ").append(soCoGhiChu).append("\n\n");

        if (tongHocLieu == 0) {
            noiDung.append("Chưa có học liệu nào để tổng hợp báo cáo.");
        } else {
            noiDung.append("Chi tiết:\n").append(chiTiet);
        }

        return new BaoCaoTienDo(
                tieuDeEmail,
                noiDung.toString().trim(),
                tongHocLieu,
                soDaHoanThanh,
                soYeuThich,
                soCoGhiChu,
                tyLe
        );
    }

    public static void moUngDungEmail(Context context, String emailNguoiNhan, BaoCaoTienDo baoCao) {
        if (context == null || baoCao == null) return;

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        if (emailNguoiNhan != null && !emailNguoiNhan.trim().isEmpty()) {
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailNguoiNhan.trim()});
        }
        intent.putExtra(Intent.EXTRA_SUBJECT, baoCao.tieuDeEmail);
        intent.putExtra(Intent.EXTRA_TEXT, baoCao.noiDung);

        try {
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Không tìm thấy ứng dụng Email phù hợp", Toast.LENGTH_SHORT).show();
            }
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "Không tìm thấy ứng dụng Email phù hợp", Toast.LENGTH_SHORT).show();
        }
    }
}