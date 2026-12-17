package com.example.myapplication.utils;

import com.example.myapplication.models.HocLieu;
import java.util.ArrayList;
import java.util.List;

public class KhoDuLieu {

    public static class ThongTinMuc {
        public String ten;
        public String moTa;

        public ThongTinMuc(String ten, String moTa) {
            this.ten = ten;
            this.moTa = moTa;
        }
    }

    public static final List<ThongTinMuc> dsLinhVuc = new ArrayList<>();
    public static final List<ThongTinMuc> dsMucDo = new ArrayList<>();
    public static final List<HocLieu> dsHocLieu = new ArrayList<>();

    static {
        dsLinhVuc.add(new ThongTinMuc("CNTT", "Lập trình, CSDL, Mạng & AI"));
        dsLinhVuc.add(new ThongTinMuc("Toán", "Giải tích, Đại số & Xác suất"));
        dsLinhVuc.add(new ThongTinMuc("Ngoại ngữ", "Tiếng Anh, IELTS & Giao tiếp"));
        dsLinhVuc.add(new ThongTinMuc("Kinh tế", "Quản trị, Marketing & Tài chính"));

        dsMucDo.add(new ThongTinMuc("Cơ bản", "Nền tảng nhập môn cho người mới"));
        dsMucDo.add(new ThongTinMuc("Trung bình", "Vận dụng thực hành & bài tập"));
        dsMucDo.add(new ThongTinMuc("Nâng cao", "Chuyên sâu, đồ án & nghiên cứu"));

        dsHocLieu.add(new HocLieu("1", "Lập trình hướng đối tượng với Java", "CNTT", "Cơ bản", "PDF", "15/12/2026", "24 trang", 4.8, "https://developer.android.com", true, "admin_01"));
        dsHocLieu.add(new HocLieu("2", "Cấu trúc dữ liệu & Giải thuật", "CNTT", "Trung bình", "Video", "14/12/2026", "45 phút", 4.9, "https://www.youtube.com", false, "admin_01"));
        dsHocLieu.add(new HocLieu("3", "Slide bài giảng SQLite Android", "CNTT", "Nâng cao", "Slide", "12/12/2026", "32 slide", 4.5, "https://sqlite.org", false, "user_01"));
    }

    // Đồng bộ tên Lĩnh vực sang tất cả học liệu liên quan khi Sửa
    public static void capNhatTenLinhVucDongBo(String tenCu, String tenMoi) {
        for (HocLieu hl : dsHocLieu) {
            if (hl.getLinhVuc() != null && hl.getLinhVuc().equalsIgnoreCase(tenCu)) {
                hl.setLinhVuc(tenMoi);
            }
        }
    }

    // Đồng bộ tên Mức độ sang tất cả học liệu liên quan khi Sửa
    public static void capNhatTenMucDoDongBo(String tenCu, String tenMoi) {
        for (HocLieu hl : dsHocLieu) {
            if (hl.getMucDo() != null && hl.getMucDo().equalsIgnoreCase(tenCu)) {
                hl.setMucDo(tenMoi);
            }
        }
    }

    public static int demHocLieuTheoLinhVuc(String tenLinhVuc) {
        int count = 0;
        for (HocLieu hl : dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(tenLinhVuc)) count++;
        }
        return count;
    }

    public static int demHocLieuTheoLinhVucVaMucDo(String tenLinhVuc, String tenMucDo) {
        int count = 0;
        for (HocLieu hl : dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(tenLinhVuc) && hl.getMucDo().equalsIgnoreCase(tenMucDo)) {
                count++;
            }
        }
        return count;
    }

    public static HocLieu timTheoId(String id) {
        for (HocLieu hl : dsHocLieu) {
            if (hl.getId().equals(id)) return hl;
        }
        return null;
    }

    public static void xoaHocLieuTheoId(String id) {
        for (int i = 0; i < dsHocLieu.size(); i++) {
            if (dsHocLieu.get(i).getId().equals(id)) {
                dsHocLieu.remove(i);
                break;
            }
        }
    }
}
