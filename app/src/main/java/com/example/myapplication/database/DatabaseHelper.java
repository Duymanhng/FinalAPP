package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.LichDoc;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.model.ThongBao;
import com.example.myapplication.model.TienDoCaNhan;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HocLieuOffline.db";
    private static final int DATABASE_VERSION = 8;

    private static DatabaseHelper instance;

    public static final String TABLE_HOC_LIEU = "HocLieu";
    public static final String COL_ID = "id";
    public static final String COL_TIEU_DE = "tieuDe";
    public static final String COL_LINH_VUC = "linhVuc";
    public static final String COL_MUC_DO = "mucDo";
    public static final String COL_THE_LOAI = "theLoai";
    public static final String COL_NGAY_DANG = "ngayDang";
    public static final String COL_THOI_LUONG_HOAC_SO_TRANG = "thoiLuongHoacSoTrang";
    public static final String COL_DIEM_DANH_GIA = "diemDanhGia";
    public static final String COL_YEU_THICH = "yeuThich";
    public static final String COL_DUONG_DAN = "duongDan";
    public static final String COL_MO_TA = "moTa";

    public static final String COL_CAP_NHAT_LUC = "capNhatLuc";
    public static final String COL_DA_DONG_BO = "daDongBo";
    public static final String COL_DA_XOA = "daXoa";
    public static final String COL_CONG_KHAI = "congKhai";
    public static final String COL_NGUOI_TAO_ID = "nguoiTaoId";

    public static final String TABLE_TAI_KHOAN = "TaiKhoan";
    public static final String COL_HO_TEN = "hoTen";
    public static final String COL_EMAIL = "email";
    public static final String COL_MAT_KHAU = "matKhau";
    public static final String COL_VAI_TRO = "vaiTro";
    public static final String COL_LOP = "lop";
    public static final String COL_TRUONG = "truong";
    public static final String COL_ANH_DAI_DIEN = "anhDaiDien";

    public static final String TABLE_TIEN_DO = "TienDoCaNhan";
    public static final String COL_USER_ID = "userId";
    public static final String COL_HOC_LIEU_ID = "hocLieuId";
    public static final String COL_PHAN_TRAM_DOC = "phanTramDoc";
    public static final String COL_GHI_CHU = "ghiChu";

    public static final String TABLE_LICH_DOC = "LichDoc";
    public static final String COL_THOI_GIAN_NHAC = "thoiGianNhac";
    public static final String COL_DA_HOAN_THANH = "daHoanThanh";

    public static final String TABLE_THONG_BAO = "ThongBao";
    public static final String COL_NOI_DUNG = "noiDung";
    public static final String COL_NGUOI_GUI = "nguoiGui";
    public static final String COL_THOI_GIAN = "thoiGian";
    public static final String COL_DOI_TUONG_NHAN = "doiTuongNhan";
    public static final String COL_EMAIL_NHAN = "emailNhan";
    public static final String COL_LOAI_THONG_BAO = "loaiThongBao";

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_HOC_LIEU + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_TIEU_DE + " TEXT NOT NULL, " +
                COL_LINH_VUC + " TEXT, " +
                COL_MUC_DO + " TEXT, " +
                COL_THE_LOAI + " TEXT, " +
                COL_NGAY_DANG + " TEXT, " +
                COL_THOI_LUONG_HOAC_SO_TRANG + " TEXT, " +
                COL_DIEM_DANH_GIA + " REAL DEFAULT 0.0, " +
                COL_YEU_THICH + " INTEGER DEFAULT 0, " +
                COL_DUONG_DAN + " TEXT, " +
                COL_MO_TA + " TEXT, " +
                COL_CAP_NHAT_LUC + " INTEGER DEFAULT 0, " +
                COL_DA_DONG_BO + " INTEGER DEFAULT 0, " +
                COL_DA_XOA + " INTEGER DEFAULT 0, " +
                COL_CONG_KHAI + " INTEGER DEFAULT 1, " +
                COL_NGUOI_TAO_ID + " TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_TAI_KHOAN + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_HO_TEN + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_MAT_KHAU + " TEXT, " +
                COL_VAI_TRO + " TEXT, " +
                COL_LOP + " TEXT, " +
                COL_TRUONG + " TEXT, " +
                COL_ANH_DAI_DIEN + " TEXT, " +
                COL_CAP_NHAT_LUC + " INTEGER DEFAULT 0, " +
                COL_DA_DONG_BO + " INTEGER DEFAULT 0, " +
                COL_DA_XOA + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_TIEN_DO + " (" +
                COL_USER_ID + " TEXT NOT NULL, " +
                COL_HOC_LIEU_ID + " TEXT NOT NULL, " +
                COL_YEU_THICH + " INTEGER DEFAULT 0, " +
                COL_PHAN_TRAM_DOC + " INTEGER DEFAULT 0, " +
                COL_GHI_CHU + " TEXT, " +
                COL_CAP_NHAT_LUC + " INTEGER DEFAULT 0, " +
                COL_DA_DONG_BO + " INTEGER DEFAULT 0, " +
                COL_DA_XOA + " INTEGER DEFAULT 0, " +
                "PRIMARY KEY (" + COL_USER_ID + ", " + COL_HOC_LIEU_ID + "))");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_LICH_DOC + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_USER_ID + " TEXT NOT NULL, " +
                COL_HOC_LIEU_ID + " TEXT, " +
                COL_TIEU_DE + " TEXT, " +
                COL_THOI_GIAN_NHAC + " TEXT, " +
                COL_DA_HOAN_THANH + " INTEGER DEFAULT 0, " +
                COL_CAP_NHAT_LUC + " INTEGER DEFAULT 0, " +
                COL_DA_DONG_BO + " INTEGER DEFAULT 0, " +
                COL_DA_XOA + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_THONG_BAO + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_TIEU_DE + " TEXT, " +
                COL_NOI_DUNG + " TEXT, " +
                COL_NGUOI_GUI + " TEXT, " +
                COL_THOI_GIAN + " TEXT, " +
                COL_DOI_TUONG_NHAN + " TEXT, " +
                COL_EMAIL_NHAN + " TEXT, " +
                COL_LOAI_THONG_BAO + " TEXT, " +
                COL_CAP_NHAT_LUC + " INTEGER DEFAULT 0, " +
                COL_DA_DONG_BO + " INTEGER DEFAULT 0, " +
                COL_DA_XOA + " INTEGER DEFAULT 0)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_hl_linhvuc_mucdo ON " + TABLE_HOC_LIEU + "(" + COL_LINH_VUC + ", " + COL_MUC_DO + ")");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_td_user_hl ON " + TABLE_TIEN_DO + "(" + COL_USER_ID + ", " + COL_HOC_LIEU_ID + ")");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_ld_user ON " + TABLE_LICH_DOC + "(" + COL_USER_ID + ")");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_ld_hl ON " + TABLE_LICH_DOC + "(" + COL_HOC_LIEU_ID + ")");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tk_email ON " + TABLE_TAI_KHOAN + "(" + COL_EMAIL + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 7) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_HOC_LIEU + " ADD COLUMN " + COL_CONG_KHAI + " INTEGER DEFAULT 1");
            } catch (Exception ignored) {
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_HOC_LIEU + " ADD COLUMN " + COL_NGUOI_TAO_ID + " TEXT");
            } catch (Exception ignored) {
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_THONG_BAO + " ADD COLUMN " + COL_DOI_TUONG_NHAN + " TEXT");
            } catch (Exception ignored) {
            }
            try {
                db.execSQL("ALTER TABLE " + TABLE_THONG_BAO + " ADD COLUMN " + COL_EMAIL_NHAN + " TEXT");
            } catch (Exception ignored) {
            }
            if (oldVersion < 6) {
                db.execSQL("DROP TABLE IF EXISTS GhiChuTienDo");
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_THONG_BAO);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_LICH_DOC);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIEN_DO);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_TAI_KHOAN);
                db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOC_LIEU);
                onCreate(db);
                return;
            }
        }
        if (oldVersion < 8) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_THONG_BAO + " ADD COLUMN " + COL_LOAI_THONG_BAO + " TEXT");
            } catch (Exception ignored) {
            }
        }
    }

    public List<HocLieu> chenDuLieuMauNeuRong() {
        List<HocLieu> hienTai = layTatCaHocLieu();
        if (!hienTai.isEmpty()) return hienTai;

        List<HocLieu> danhSachMau = new ArrayList<>();
        danhSachMau.add(new HocLieu("HL01", "Lập trình Java cơ bản cho Android", "CNTT", "Cơ bản", "Video", "01/12/2026", "45 phút", 4.8, false, "", "Tổng quan cú pháp Java, hướng đối tượng và cách xử lý sự kiện giao diện."));
        danhSachMau.add(new HocLieu("HL02", "Cấu trúc dữ liệu và Giải thuật", "CNTT", "Trung bình", "PDF", "02/12/2026", "32 trang", 4.5, false, "", "Phân tích độ phức tạp thuật toán, danh sách liên kết, cây nhị phân và đồ thị."));
        danhSachMau.add(new HocLieu("HL03", "Kiến trúc MVVM và Firebase Realtime", "CNTT", "Nâng cao", "Video", "03/12/2026", "60 phút", 5.0, false, "", "Xây dựng ứng dụng Android chuẩn kiến trúc hiện đại đồng bộ dữ liệu thời gian thực."));
        danhSachMau.add(new HocLieu("HL04", "Đại số tuyến tính ứng dụng", "Toán ứng dụng", "Cơ bản", "PDF", "01/12/2026", "28 trang", 4.2, false, "", "Ma trận, định thức, hệ phương trình tuyến tính và không gian vectơ."));
        danhSachMau.add(new HocLieu("HL05", "Xác suất thống kê trong phân tích dữ liệu", "Toán ứng dụng", "Trung bình", "Bài giảng", "02/12/2026", "40 phút", 4.6, false, "", "Các quy luật phân phối xác suất, ước lượng tham số và kiểm định giả thuyết."));
        danhSachMau.add(new HocLieu("HL06", "Toán rời rạc và Lý thuyết đồ thị", "Toán ứng dụng", "Nâng cao", "PDF", "04/12/2026", "45 trang", 4.7, false, "", "Logic mệnh đề, thuật toán tìm đường đi ngắn nhất Dijkstra và cây khung nhỏ nhất."));
        danhSachMau.add(new HocLieu("HL07", "Ngữ pháp tiếng Anh giao tiếp nền tảng", "Ngoại ngữ", "Cơ bản", "Video", "01/12/2026", "35 phút", 4.9, false, "", "Hệ thống 12 thì cơ bản, câu điều kiện và các mẫu câu giao tiếp hàng ngày."));
        danhSachMau.add(new HocLieu("HL08", "Luyện nghe và đọc hiểu TOEIC 650+", "Ngoại ngữ", "Trung bình", "Bài giảng", "03/12/2026", "50 phút", 4.8, false, "", "Chiến thuật làm bài Part 3, Part 4 và từ vựng chủ đề văn phòng, thương mại."));
        danhSachMau.add(new HocLieu("HL09", "Tiếng Anh chuyên ngành Công nghệ thông tin", "Ngoại ngữ", "Nâng cao", "PDF", "05/12/2026", "38 trang", 4.6, false, "", "Đọc hiểu tài liệu kỹ thuật, viết báo cáo dự án và thuyết trình phần mềm bằng tiếng Anh."));
        danhSachMau.add(new HocLieu("HL10", "Nguyên lý Kinh tế vi mô", "Kinh tế", "Cơ bản", "PDF", "02/12/2026", "30 trang", 4.3, false, "", "Quy luật cung cầu, độ co giãn của giá và hành vi lựa chọn của người tiêu dùng."));
        danhSachMau.add(new HocLieu("HL11", "Quản trị dự án khởi nghiệp số", "Kinh tế", "Trung bình", "Video", "04/12/2026", "55 phút", 4.7, false, "", "Lập kế hoạch kinh doanh, phân tích mô hình Canvas và quản lý rủi ro dự án."));
        danhSachMau.add(new HocLieu("HL12", "Phân tích tài chính doanh nghiệp", "Kinh tế", "Nâng cao", "Bài giảng", "06/12/2026", "48 phút", 4.5, false, "", "Đọc hiểu bảng cân đối kế toán, báo cáo lưu chuyển tiền tệ và định giá đầu tư."));

        SQLiteDatabase db = this.getWritableDatabase();
        for (HocLieu hl : danhSachMau) {
            hl.setCapNhatLuc(System.currentTimeMillis());
            hl.setDaDongBo(0);
            hl.setDaXoa(0);
            db.insertWithOnConflict(TABLE_HOC_LIEU, null, toValuesHocLieu(hl), SQLiteDatabase.CONFLICT_REPLACE);
        }
        return danhSachMau;
    }

    private ContentValues toValuesHocLieu(HocLieu hl) {
        ContentValues v = new ContentValues();
        v.put(COL_ID, hl.getId());
        v.put(COL_TIEU_DE, hl.getTieuDe());
        v.put(COL_LINH_VUC, hl.getLinhVuc());
        v.put(COL_MUC_DO, hl.getMucDo());
        v.put(COL_THE_LOAI, hl.getTheLoai());
        v.put(COL_NGAY_DANG, hl.getNgayDang());
        v.put(COL_THOI_LUONG_HOAC_SO_TRANG, hl.getThoiLuongHoacSoTrang());
        v.put(COL_DIEM_DANH_GIA, hl.getDiemDanhGia());
        v.put(COL_YEU_THICH, hl.isYeuThich() ? 1 : 0);
        v.put(COL_DUONG_DAN, hl.getDuongDan());
        v.put(COL_MO_TA, hl.getMoTa());
        v.put(COL_CAP_NHAT_LUC, hl.getCapNhatLuc());
        v.put(COL_DA_DONG_BO, hl.getDaDongBo());
        v.put(COL_DA_XOA, hl.getDaXoa());
        v.put(COL_CONG_KHAI, hl.getCongKhai());
        v.put(COL_NGUOI_TAO_ID, hl.getNguoiTaoId() != null ? hl.getNguoiTaoId() : "");
        return v;
    }

    private HocLieu cursorToHocLieu(Cursor c) {
        HocLieu hl = new HocLieu();
        hl.setId(c.getString(c.getColumnIndexOrThrow(COL_ID)));
        hl.setTieuDe(c.getString(c.getColumnIndexOrThrow(COL_TIEU_DE)));
        hl.setLinhVuc(c.getString(c.getColumnIndexOrThrow(COL_LINH_VUC)));
        hl.setMucDo(c.getString(c.getColumnIndexOrThrow(COL_MUC_DO)));
        hl.setTheLoai(c.getString(c.getColumnIndexOrThrow(COL_THE_LOAI)));
        hl.setNgayDang(c.getString(c.getColumnIndexOrThrow(COL_NGAY_DANG)));
        hl.setThoiLuongHoacSoTrang(c.getString(c.getColumnIndexOrThrow(COL_THOI_LUONG_HOAC_SO_TRANG)));
        hl.setDiemDanhGia(c.getDouble(c.getColumnIndexOrThrow(COL_DIEM_DANH_GIA)));
        hl.setYeuThich(c.getInt(c.getColumnIndexOrThrow(COL_YEU_THICH)) == 1);
        hl.setDuongDan(c.getString(c.getColumnIndexOrThrow(COL_DUONG_DAN)));
        hl.setMoTa(c.getString(c.getColumnIndexOrThrow(COL_MO_TA)));
        hl.setCapNhatLuc(c.getLong(c.getColumnIndexOrThrow(COL_CAP_NHAT_LUC)));
        hl.setDaDongBo(c.getInt(c.getColumnIndexOrThrow(COL_DA_DONG_BO)));
        hl.setDaXoa(c.getInt(c.getColumnIndexOrThrow(COL_DA_XOA)));
        int idxCongKhai = c.getColumnIndex(COL_CONG_KHAI);
        hl.setCongKhai(idxCongKhai >= 0 && !c.isNull(idxCongKhai) ? c.getInt(idxCongKhai) : 1);
        int idxNguoiTao = c.getColumnIndex(COL_NGUOI_TAO_ID);
        hl.setNguoiTaoId(idxNguoiTao >= 0 && !c.isNull(idxNguoiTao) ? c.getString(idxNguoiTao) : "");
        return hl;
    }

    public long themHocLieu(HocLieu hl) {
        if (hl.getCapNhatLuc() <= 0) hl.setCapNhatLuc(System.currentTimeMillis());
        hl.setDaDongBo(0);
        hl.setDaXoa(0);
        return getWritableDatabase().insertWithOnConflict(TABLE_HOC_LIEU, null, toValuesHocLieu(hl), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int suaHocLieu(HocLieu hl) {
        hl.setCapNhatLuc(System.currentTimeMillis());
        hl.setDaDongBo(0);
        return getWritableDatabase().update(TABLE_HOC_LIEU, toValuesHocLieu(hl), COL_ID + " = ?", new String[]{hl.getId()});
    }

    public int xoaHocLieu(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_XOA, 1);
        v.put(COL_DA_DONG_BO, 0);
        v.put(COL_CAP_NHAT_LUC, System.currentTimeMillis());
        return getWritableDatabase().update(TABLE_HOC_LIEU, v, COL_ID + " = ?", new String[]{id});
    }

    public void luuHocLieuTuMayChu(HocLieu hl) {
        if (hl == null || hl.getId() == null || hl.getId().trim().isEmpty()) return;
        hl.setId(hl.getId().trim());
        if (hl.getTieuDe() == null) {
            hl.setTieuDe("");
        }
        HocLieu cu = layHocLieuBaoGomDaXoa(hl.getId());
        if (cu != null) {
            boolean cuLaDuLieuMauRongLink = (cu.getDuongDan() == null || cu.getDuongDan().trim().isEmpty())
                    && hl.getDuongDan() != null && !hl.getDuongDan().trim().isEmpty();
            if (!cuLaDuLieuMauRongLink) {
                if (cu.getDaDongBo() == 0 && (hl.getCapNhatLuc() <= 0 || cu.getCapNhatLuc() > hl.getCapNhatLuc())) {
                    return;
                }
                if (cu.getDaDongBo() == 1 && hl.getCapNhatLuc() > 0 && cu.getCapNhatLuc() > hl.getCapNhatLuc()) {
                    return;
                }
            }
        }
        hl.setDaDongBo(1);
        getWritableDatabase().insertWithOnConflict(TABLE_HOC_LIEU, null, toValuesHocLieu(hl), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public HocLieu layHocLieuBaoGomDaXoa(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_ID + " = ? LIMIT 1",
                new String[]{id.trim()})) {
            if (c.moveToFirst()) return cursorToHocLieu(c);
        }
        return null;
    }

    public HocLieu layHocLieuTheoId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_ID + " = ? AND " + COL_DA_XOA + " = 0 LIMIT 1",
                new String[]{id.trim()})) {
            if (c.moveToFirst()) return cursorToHocLieu(c);
        }
        return null;
    }

    public List<HocLieu> layTatCaHocLieu() {
        List<HocLieu> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_DA_XOA + " = 0 ORDER BY " + COL_CAP_NHAT_LUC + " DESC, " + COL_NGAY_DANG + " DESC",
                null)) {
            while (c.moveToNext()) list.add(cursorToHocLieu(c));
        }
        return list;
    }

    public List<HocLieu> layDanhSachTheoLinhVucVaMucDo(String linhVuc, String mucDo) {
        List<HocLieu> list = new ArrayList<>();
        StringBuilder q = new StringBuilder("SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_DA_XOA + " = 0");
        List<String> args = new ArrayList<>();
        if (linhVuc != null && !linhVuc.trim().isEmpty() && !linhVuc.trim().equalsIgnoreCase("Tất cả")) {
            String lv = linhVuc.trim();
            if (lv.equalsIgnoreCase("Toán") || lv.equalsIgnoreCase("Toán học") || lv.equalsIgnoreCase("Toán ứng dụng")) {
                q.append(" AND (TRIM(").append(COL_LINH_VUC).append(") = ? OR TRIM(")
                        .append(COL_LINH_VUC).append(") = ? OR TRIM(")
                        .append(COL_LINH_VUC).append(") = ?)");
                args.add("Toán");
                args.add("Toán học");
                args.add("Toán ứng dụng");
            } else {
                q.append(" AND TRIM(").append(COL_LINH_VUC).append(") = ?");
                args.add(lv);
            }
        }
        if (mucDo != null && !mucDo.trim().isEmpty() && !mucDo.trim().equalsIgnoreCase("Tất cả")) {
            q.append(" AND TRIM(").append(COL_MUC_DO).append(") = ?");
            args.add(mucDo.trim());
        }
        try (Cursor c = getReadableDatabase().rawQuery(q.toString(), args.toArray(new String[0]))) {
            while (c.moveToNext()) list.add(cursorToHocLieu(c));
        }
        return list;
    }

    public int capNhatDiemDanhGia(String id, double diemMoi) {
        ContentValues v = new ContentValues();
        v.put(COL_DIEM_DANH_GIA, diemMoi);
        v.put(COL_CAP_NHAT_LUC, System.currentTimeMillis());
        v.put(COL_DA_DONG_BO, 0);
        return getWritableDatabase().update(TABLE_HOC_LIEU, v, COL_ID + " = ?", new String[]{id});
    }

    public int capNhatYeuThich(String id, boolean yeuThich) {
        ContentValues v = new ContentValues();
        v.put(COL_YEU_THICH, yeuThich ? 1 : 0);
        v.put(COL_CAP_NHAT_LUC, System.currentTimeMillis());
        v.put(COL_DA_DONG_BO, 0);
        return getWritableDatabase().update(TABLE_HOC_LIEU, v, COL_ID + " = ?", new String[]{id});
    }

    public List<HocLieu> layHocLieuChuaDongBo() {
        List<HocLieu> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_DA_DONG_BO + " = 0", null)) {
            while (c.moveToNext()) list.add(cursorToHocLieu(c));
        }
        return list;
    }

    public void danhDauHocLieuDaDongBo(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_DONG_BO, 1);
        getWritableDatabase().update(TABLE_HOC_LIEU, v, COL_ID + " = ?", new String[]{id});
    }

    private ContentValues toValuesTaiKhoan(TaiKhoan tk) {
        ContentValues v = new ContentValues();
        v.put(COL_ID, tk.getId());
        v.put(COL_HO_TEN, tk.getHoTen());
        v.put(COL_EMAIL, tk.getEmail());
        v.put(COL_MAT_KHAU, "");
        v.put(COL_VAI_TRO, tk.getVaiTro());
        v.put(COL_LOP, tk.getLop());
        v.put(COL_TRUONG, tk.getTruong());
        v.put(COL_ANH_DAI_DIEN, tk.getAnhDaiDien() != null ? tk.getAnhDaiDien() : "");
        v.put(COL_CAP_NHAT_LUC, tk.getCapNhatLuc());
        v.put(COL_DA_DONG_BO, tk.getDaDongBo());
        v.put(COL_DA_XOA, tk.getDaXoa());
        return v;
    }

    private TaiKhoan cursorToTaiKhoan(Cursor c) {
        TaiKhoan tk = new TaiKhoan();
        tk.setId(c.getString(c.getColumnIndexOrThrow(COL_ID)));
        tk.setHoTen(c.getString(c.getColumnIndexOrThrow(COL_HO_TEN)));
        tk.setEmail(c.getString(c.getColumnIndexOrThrow(COL_EMAIL)));
        tk.setMatKhau("");
        tk.setVaiTro(c.getString(c.getColumnIndexOrThrow(COL_VAI_TRO)));
        tk.setLop(c.getString(c.getColumnIndexOrThrow(COL_LOP)));
        tk.setTruong(c.getString(c.getColumnIndexOrThrow(COL_TRUONG)));
        tk.setAnhDaiDien(c.getString(c.getColumnIndexOrThrow(COL_ANH_DAI_DIEN)));
        tk.setCapNhatLuc(c.getLong(c.getColumnIndexOrThrow(COL_CAP_NHAT_LUC)));
        tk.setDaDongBo(c.getInt(c.getColumnIndexOrThrow(COL_DA_DONG_BO)));
        tk.setDaXoa(c.getInt(c.getColumnIndexOrThrow(COL_DA_XOA)));
        return tk;
    }

    public long luuTaiKhoan(TaiKhoan tk) {
        tk.setCapNhatLuc(System.currentTimeMillis());
        tk.setDaDongBo(0);
        return getWritableDatabase().insertWithOnConflict(TABLE_TAI_KHOAN, null, toValuesTaiKhoan(tk), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void luuTaiKhoanTuMayChu(TaiKhoan tk) {
        if (tk == null || tk.getId() == null || tk.getId().trim().isEmpty()) return;
        TaiKhoan cu = layTaiKhoanTheoId(tk.getId());
        if (cu != null && cu.getCapNhatLuc() > tk.getCapNhatLuc() && tk.getCapNhatLuc() > 0) return;
        tk.setDaDongBo(1);
        getWritableDatabase().insertWithOnConflict(TABLE_TAI_KHOAN, null, toValuesTaiKhoan(tk), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public TaiKhoan layTaiKhoanTheoId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE " + COL_ID + " = ? AND " + COL_DA_XOA + " = 0 LIMIT 1",
                new String[]{id.trim()})) {
            if (c.moveToFirst()) return cursorToTaiKhoan(c);
        }
        return null;
    }

    public TaiKhoan layTaiKhoanTheoEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE lower(" + COL_EMAIL + ") = lower(?) AND " + COL_DA_XOA + " = 0 LIMIT 1",
                new String[]{email.trim()})) {
            if (c.moveToFirst()) return cursorToTaiKhoan(c);
        }
        return null;
    }

    public List<TaiKhoan> layTatCaTaiKhoan() {
        List<TaiKhoan> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE " + COL_DA_XOA + " = 0 ORDER BY " + COL_CAP_NHAT_LUC + " DESC",
                null)) {
            while (c.moveToNext()) list.add(cursorToTaiKhoan(c));
        }
        return list;
    }

    public List<TaiKhoan> layTatCaTaiKhoanSinhVien() {
        List<TaiKhoan> result = new ArrayList<>();
        for (TaiKhoan tk : layTatCaTaiKhoan()) {
            if (DongBoFirebase.laTaiKhoanSinhVien(tk)) {
                result.add(tk);
            }
        }
        return result;
    }

    public int demSoSinhVien() {
        return layTatCaTaiKhoanSinhVien().size();
    }

    public int xoaTaiKhoan(String id) {
        if (id == null || id.trim().isEmpty()) return 0;
        ContentValues v = new ContentValues();
        v.put(COL_DA_XOA, 1);
        v.put(COL_DA_DONG_BO, 0);
        v.put(COL_CAP_NHAT_LUC, System.currentTimeMillis());
        return getWritableDatabase().update(TABLE_TAI_KHOAN, v, COL_ID + " = ?", new String[]{id.trim()});
    }

    public int demTongLuotDoc() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_TIEN_DO + " WHERE " + COL_DA_XOA + " = 0 AND " + COL_PHAN_TRAM_DOC + " > 0",
                null)) {
            if (c.moveToFirst()) return c.getInt(0);
        }
        return 0;
    }

    public List<TaiKhoan> layTaiKhoanChuaDongBo() {
        List<TaiKhoan> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TAI_KHOAN + " WHERE " + COL_DA_DONG_BO + " = 0", null)) {
            while (c.moveToNext()) list.add(cursorToTaiKhoan(c));
        }
        return list;
    }

    public void danhDauTaiKhoanDaDongBo(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_DONG_BO, 1);
        getWritableDatabase().update(TABLE_TAI_KHOAN, v, COL_ID + " = ?", new String[]{id});
    }

    private ContentValues toValuesTienDo(TienDoCaNhan td) {
        ContentValues v = new ContentValues();
        v.put(COL_USER_ID, td.getUserId());
        v.put(COL_HOC_LIEU_ID, td.getHocLieuId());
        v.put(COL_YEU_THICH, td.isYeuThich() ? 1 : 0);
        v.put(COL_PHAN_TRAM_DOC, td.getPhanTramDoc());
        v.put(COL_GHI_CHU, td.getGhiChu());
        v.put(COL_CAP_NHAT_LUC, td.getCapNhatLuc());
        v.put(COL_DA_DONG_BO, td.getDaDongBo());
        v.put(COL_DA_XOA, td.getDaXoa());
        return v;
    }

    private TienDoCaNhan cursorToTienDo(Cursor c) {
        TienDoCaNhan td = new TienDoCaNhan();
        td.setUserId(c.getString(c.getColumnIndexOrThrow(COL_USER_ID)));
        td.setHocLieuId(c.getString(c.getColumnIndexOrThrow(COL_HOC_LIEU_ID)));
        td.setYeuThich(c.getInt(c.getColumnIndexOrThrow(COL_YEU_THICH)) == 1);
        td.setPhanTramDoc(c.getInt(c.getColumnIndexOrThrow(COL_PHAN_TRAM_DOC)));
        td.setGhiChu(c.getString(c.getColumnIndexOrThrow(COL_GHI_CHU)));
        td.setCapNhatLuc(c.getLong(c.getColumnIndexOrThrow(COL_CAP_NHAT_LUC)));
        td.setDaDongBo(c.getInt(c.getColumnIndexOrThrow(COL_DA_DONG_BO)));
        td.setDaXoa(c.getInt(c.getColumnIndexOrThrow(COL_DA_XOA)));
        return td;
    }

    public long luuTienDo(TienDoCaNhan td) {
        td.setCapNhatLuc(System.currentTimeMillis());
        td.setDaDongBo(0);
        return getWritableDatabase().insertWithOnConflict(TABLE_TIEN_DO, null, toValuesTienDo(td), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void luuTienDoTuMayChu(TienDoCaNhan td) {
        if (td == null || td.getUserId() == null || td.getHocLieuId() == null) return;
        TienDoCaNhan cu = layTienDo(td.getUserId(), td.getHocLieuId());
        if (cu != null && cu.getCapNhatLuc() > td.getCapNhatLuc() && td.getCapNhatLuc() > 0) return;
        td.setDaDongBo(1);
        getWritableDatabase().insertWithOnConflict(TABLE_TIEN_DO, null, toValuesTienDo(td), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public TienDoCaNhan layTienDo(String userId, String hocLieuId) {
        if (userId == null || hocLieuId == null) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TIEN_DO + " WHERE " + COL_USER_ID + " = ? AND " + COL_HOC_LIEU_ID + " = ? LIMIT 1",
                new String[]{userId, hocLieuId})) {
            if (c.moveToFirst()) return cursorToTienDo(c);
        }
        return null;
    }

    public List<TienDoCaNhan> layTienDoTheoUser(String userId) {
        List<TienDoCaNhan> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return list;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TIEN_DO + " WHERE " + COL_USER_ID + " = ? AND " + COL_DA_XOA + " = 0",
                new String[]{userId})) {
            while (c.moveToNext()) list.add(cursorToTienDo(c));
        }
        return list;
    }

    public int tinhTienDoTrungBinhTheoUser(String userId) {
        List<TienDoCaNhan> ds = layTienDoTheoUser(userId);
        if (ds.isEmpty()) return 0;
        int tong = 0;
        for (TienDoCaNhan td : ds) {
            int p = td.getPhanTramDoc();
            if (p < 0) p = 0;
            if (p > 100) p = 100;
            tong += p;
        }
        return Math.round((float) tong / ds.size());
    }

    public int demLuotDocTuan() {
        long bayNgayTruoc = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000;
        int luotTuan = 0;
        int tongLuot = 0;

        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COL_CAP_NHAT_LUC + " FROM " + TABLE_TIEN_DO + " WHERE " + COL_DA_XOA + " = 0 AND " + COL_PHAN_TRAM_DOC + " > 0",
                null)) {
            while (c.moveToNext()) {
                tongLuot++;
                if (c.getLong(0) >= bayNgayTruoc) {
                    luotTuan++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COL_CAP_NHAT_LUC + " FROM " + TABLE_LICH_DOC + " WHERE " + COL_DA_XOA + " = 0 AND " + COL_DA_HOAN_THANH + " = 1",
                null)) {
            while (c.moveToNext()) {
                tongLuot++;
                if (c.getLong(0) >= bayNgayTruoc) {
                    luotTuan++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return luotTuan > 0 ? luotTuan : tongLuot;
    }

    public List<TienDoCaNhan> layTienDoChuaDongBo() {
        List<TienDoCaNhan> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_TIEN_DO + " WHERE " + COL_DA_DONG_BO + " = 0", null)) {
            while (c.moveToNext()) list.add(cursorToTienDo(c));
        }
        return list;
    }

    public void danhDauTienDoDaDongBo(String userId, String hocLieuId) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_DONG_BO, 1);
        getWritableDatabase().update(TABLE_TIEN_DO, v, COL_USER_ID + " = ? AND " + COL_HOC_LIEU_ID + " = ?", new String[]{userId, hocLieuId});
    }

    private ContentValues toValuesLichDoc(LichDoc ld) {
        ContentValues v = new ContentValues();
        v.put(COL_ID, ld.getId());
        v.put(COL_USER_ID, ld.getUserId());
        v.put(COL_HOC_LIEU_ID, ld.getHocLieuId());
        v.put(COL_TIEU_DE, ld.getTieuDe());
        v.put(COL_THOI_GIAN_NHAC, ld.getThoiGianNhac());
        v.put(COL_DA_HOAN_THANH, ld.isDaHoanThanh() ? 1 : 0);
        v.put(COL_CAP_NHAT_LUC, ld.getCapNhatLuc());
        v.put(COL_DA_DONG_BO, ld.getDaDongBo());
        v.put(COL_DA_XOA, ld.getDaXoa());
        return v;
    }

    private LichDoc cursorToLichDoc(Cursor c) {
        if (c == null) return null;
        try {
            LichDoc ld = new LichDoc();
            ld.setId(c.getString(c.getColumnIndexOrThrow(COL_ID)));
            ld.setUserId(c.getString(c.getColumnIndexOrThrow(COL_USER_ID)));
            ld.setHocLieuId(c.getString(c.getColumnIndexOrThrow(COL_HOC_LIEU_ID)));
            ld.setTieuDe(c.getString(c.getColumnIndexOrThrow(COL_TIEU_DE)));
            ld.setThoiGianNhac(c.getString(c.getColumnIndexOrThrow(COL_THOI_GIAN_NHAC)));
            ld.setDaHoanThanh(c.getInt(c.getColumnIndexOrThrow(COL_DA_HOAN_THANH)) == 1);
            ld.setCapNhatLuc(c.getLong(c.getColumnIndexOrThrow(COL_CAP_NHAT_LUC)));
            ld.setDaDongBo(c.getInt(c.getColumnIndexOrThrow(COL_DA_DONG_BO)));
            ld.setDaXoa(c.getInt(c.getColumnIndexOrThrow(COL_DA_XOA)));
            return ld;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public long luuLichDoc(LichDoc ld) {
        ld.setCapNhatLuc(System.currentTimeMillis());
        ld.setDaDongBo(0);
        return getWritableDatabase().insertWithOnConflict(TABLE_LICH_DOC, null, toValuesLichDoc(ld), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int xoaLichDoc(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_XOA, 1);
        v.put(COL_DA_DONG_BO, 0);
        v.put(COL_CAP_NHAT_LUC, System.currentTimeMillis());
        return getWritableDatabase().update(TABLE_LICH_DOC, v, COL_ID + " = ?", new String[]{id});
    }

    public void luuLichDocTuMayChu(LichDoc ld) {
        if (ld == null || ld.getId() == null || ld.getId().trim().isEmpty()) return;
        LichDoc cu = layLichDocTheoId(ld.getId());
        if (cu != null && cu.getCapNhatLuc() > ld.getCapNhatLuc() && ld.getCapNhatLuc() > 0) return;
        ld.setDaDongBo(1);
        getWritableDatabase().insertWithOnConflict(TABLE_LICH_DOC, null, toValuesLichDoc(ld), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public LichDoc layLichDocTheoId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_LICH_DOC + " WHERE " + COL_ID + " = ? LIMIT 1",
                new String[]{id.trim()})) {
            if (c.moveToFirst()) return cursorToLichDoc(c);
        }
        return null;
    }

    public List<LichDoc> layLichDocTheoUser(String userId) {
        List<LichDoc> list = new ArrayList<>();
        if (userId == null || userId.trim().isEmpty()) return list;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_LICH_DOC + " WHERE " + COL_USER_ID + " = ? AND " + COL_DA_XOA + " = 0 ORDER BY " + COL_CAP_NHAT_LUC + " DESC",
                new String[]{userId})) {
            if (c != null) {
                while (c.moveToNext()) {
                    LichDoc ld = cursorToLichDoc(c);
                    if (ld != null) list.add(ld);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<LichDoc> layLichDocChuaDongBo() {
        List<LichDoc> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_LICH_DOC + " WHERE " + COL_DA_DONG_BO + " = 0", null)) {
            while (c.moveToNext()) {
                LichDoc ld = cursorToLichDoc(c);
                if (ld != null) list.add(ld);
            }
        }
        return list;
    }

    public void danhDauLichDocDaDongBo(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_DONG_BO, 1);
        getWritableDatabase().update(TABLE_LICH_DOC, v, COL_ID + " = ?", new String[]{id});
    }

    private ContentValues toValuesThongBao(ThongBao tb) {
        ContentValues v = new ContentValues();
        v.put(COL_ID, tb.getId());
        v.put(COL_TIEU_DE, tb.getTieuDe());
        v.put(COL_NOI_DUNG, tb.getNoiDung());
        v.put(COL_NGUOI_GUI, tb.getNguoiGui());
        v.put(COL_THOI_GIAN, tb.getThoiGian());
        v.put(COL_DOI_TUONG_NHAN, tb.getDoiTuongNhan() != null ? tb.getDoiTuongNhan() : "");
        v.put(COL_EMAIL_NHAN, tb.getEmailNhan() != null ? tb.getEmailNhan() : "");
        v.put(COL_LOAI_THONG_BAO, tb.getLoaiThongBao() != null && !tb.getLoaiThongBao().trim().isEmpty()
                ? tb.getLoaiThongBao().trim()
                : "Học liệu mới");
        v.put(COL_CAP_NHAT_LUC, tb.getCapNhatLuc());
        v.put(COL_DA_DONG_BO, tb.getDaDongBo());
        v.put(COL_DA_XOA, tb.getDaXoa());
        return v;
    }

    private ThongBao cursorToThongBao(Cursor c) {
        ThongBao tb = new ThongBao();
        tb.setId(c.getString(c.getColumnIndexOrThrow(COL_ID)));
        tb.setTieuDe(c.getString(c.getColumnIndexOrThrow(COL_TIEU_DE)));
        tb.setNoiDung(c.getString(c.getColumnIndexOrThrow(COL_NOI_DUNG)));
        tb.setNguoiGui(c.getString(c.getColumnIndexOrThrow(COL_NGUOI_GUI)));
        tb.setThoiGian(c.getString(c.getColumnIndexOrThrow(COL_THOI_GIAN)));
        tb.setCapNhatLuc(c.getLong(c.getColumnIndexOrThrow(COL_CAP_NHAT_LUC)));
        tb.setDaDongBo(c.getInt(c.getColumnIndexOrThrow(COL_DA_DONG_BO)));
        tb.setDaXoa(c.getInt(c.getColumnIndexOrThrow(COL_DA_XOA)));
        int idxDoiTuong = c.getColumnIndex(COL_DOI_TUONG_NHAN);
        tb.setDoiTuongNhan(idxDoiTuong >= 0 && !c.isNull(idxDoiTuong) ? c.getString(idxDoiTuong) : "Tất cả người dùng");
        int idxEmail = c.getColumnIndex(COL_EMAIL_NHAN);
        tb.setEmailNhan(idxEmail >= 0 && !c.isNull(idxEmail) ? c.getString(idxEmail) : "");
        int idxLoai = c.getColumnIndex(COL_LOAI_THONG_BAO);
        String loai = idxLoai >= 0 && !c.isNull(idxLoai) ? c.getString(idxLoai) : "";
        tb.setLoaiThongBao(!loai.trim().isEmpty() ? loai.trim() : "Học liệu mới");
        return tb;
    }

    public long luuThongBao(ThongBao tb) {
        tb.setCapNhatLuc(System.currentTimeMillis());
        tb.setDaDongBo(0);
        return getWritableDatabase().insertWithOnConflict(TABLE_THONG_BAO, null, toValuesThongBao(tb), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void luuThongBaoTuMayChu(ThongBao tb) {
        if (tb == null || tb.getId() == null || tb.getId().trim().isEmpty()) return;
        ThongBao cu = layThongBaoTheoId(tb.getId());
        if (cu != null && cu.getCapNhatLuc() > tb.getCapNhatLuc() && tb.getCapNhatLuc() > 0) return;
        tb.setDaDongBo(1);
        getWritableDatabase().insertWithOnConflict(TABLE_THONG_BAO, null, toValuesThongBao(tb), SQLiteDatabase.CONFLICT_REPLACE);
    }

    public ThongBao layThongBaoTheoId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_THONG_BAO + " WHERE " + COL_ID + " = ? LIMIT 1",
                new String[]{id.trim()})) {
            if (c.moveToFirst()) return cursorToThongBao(c);
        }
        return null;
    }

    public List<ThongBao> layTatCaThongBao() {
        List<ThongBao> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_THONG_BAO + " WHERE " + COL_DA_XOA + " = 0 ORDER BY " + COL_CAP_NHAT_LUC + " DESC",
                null)) {
            while (c.moveToNext()) list.add(cursorToThongBao(c));
        }
        return list;
    }

    public List<ThongBao> layThongBaoChoNguoiDung(String email, String vaiTro) {
        List<ThongBao> tatCa = layTatCaThongBao();
        if (com.example.myapplication.util.DieuHuongManHinh.laVaiTroQuanTri(vaiTro)) {
            return tatCa;
        }
        String emailChuan = email != null ? email.trim() : "";
        List<ThongBao> ketQua = new ArrayList<>();
        for (ThongBao tb : tatCa) {
            String doiTuong = tb.getDoiTuongNhan() != null ? tb.getDoiTuongNhan().trim() : "";
            if (doiTuong.isEmpty()
                    || "Tất cả người dùng".equalsIgnoreCase(doiTuong)
                    || "Tất cả sinh viên".equalsIgnoreCase(doiTuong)
                    || "Sinh viên".equalsIgnoreCase(doiTuong)) {
                ketQua.add(tb);
                continue;
            }
            if ("Người dùng cụ thể".equalsIgnoreCase(doiTuong)) {
                String emailNhan = tb.getEmailNhan() != null ? tb.getEmailNhan().trim() : "";
                if (!emailChuan.isEmpty() && !emailNhan.isEmpty()) {
                    for (String item : emailNhan.split(",")) {
                        if (emailChuan.equalsIgnoreCase(item.trim())) {
                            ketQua.add(tb);
                            break;
                        }
                    }
                }
            }
        }
        return ketQua;
    }

    public List<ThongBao> layThongBaoChuaDongBo() {
        List<ThongBao> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE_THONG_BAO + " WHERE " + COL_DA_DONG_BO + " = 0", null)) {
            while (c.moveToNext()) list.add(cursorToThongBao(c));
        }
        return list;
    }

    public void danhDauThongBaoDaDongBo(String id) {
        ContentValues v = new ContentValues();
        v.put(COL_DA_DONG_BO, 1);
        getWritableDatabase().update(TABLE_THONG_BAO, v, COL_ID + " = ?", new String[]{id});
    }

    public synchronized void xoaDuLieuNguoiDungKhiDangXuat() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(TABLE_TAI_KHOAN, null, null);
            db.delete(TABLE_TIEN_DO, null, null);
            db.delete(TABLE_LICH_DOC, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
