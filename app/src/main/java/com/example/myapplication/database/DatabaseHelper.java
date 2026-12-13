package com.example.myapplication.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.myapplication.model.HocLieu;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HocLieuOffline.db";
    private static final int DATABASE_VERSION = 4;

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

    public static final String TABLE_GHI_CHU_TIEN_DO = "GhiChuTienDo";
    public static final String COL_GCTD_ID = "idGhiChu";
    public static final String COL_GCTD_HOC_LIEU_ID = "hocLieuId";
    public static final String COL_GCTD_NOI_DUNG = "noiDungGhiChu";
    public static final String COL_GCTD_TRANG_THAI = "trangThaiTienDo";
    public static final String COL_GCTD_NGAY_CAP_NHAT = "ngayCapNhat";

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
        String createTableHocLieu = "CREATE TABLE " + TABLE_HOC_LIEU + " (" +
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
                COL_MO_TA + " TEXT" +
                ")";

        String createTableGhiChuTienDo = "CREATE TABLE " + TABLE_GHI_CHU_TIEN_DO + " (" +
                COL_GCTD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_GCTD_HOC_LIEU_ID + " TEXT NOT NULL, " +
                COL_GCTD_NOI_DUNG + " TEXT, " +
                COL_GCTD_TRANG_THAI + " TEXT, " +
                COL_GCTD_NGAY_CAP_NHAT + " TEXT, " +
                "FOREIGN KEY(" + COL_GCTD_HOC_LIEU_ID + ") REFERENCES " +
                TABLE_HOC_LIEU + "(" + COL_ID + ") ON DELETE CASCADE" +
                ")";

        db.execSQL(createTableHocLieu);
        db.execSQL(createTableGhiChuTienDo);

        chenDuLieuMau(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GHI_CHU_TIEN_DO);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HOC_LIEU);
        onCreate(db);
    }

    private void chenDuLieuMau(SQLiteDatabase db) {
        List<HocLieu> danhSachMau = new ArrayList<>();

        danhSachMau.add(new HocLieu(
                "HL01", "Lập trình Java cơ bản cho Android", "CNTT", "Cơ bản",
                "Video", "01/12/2026", "45 phút", 4.8, true, "",
                "Tổng quan cú pháp Java, hướng đối tượng và cách xử lý sự kiện giao diện."
        ));
        danhSachMau.add(new HocLieu(
                "HL02", "Cấu trúc dữ liệu và Giải thuật", "CNTT", "Trung bình",
                "PDF", "02/12/2026", "32 trang", 4.5, false, "",
                "Phân tích độ phức tạp thuật toán, danh sách liên kết, cây nhị phân và đồ thị."
        ));
        danhSachMau.add(new HocLieu(
                "HL03", "Kiến trúc MVVM và Firebase Realtime", "CNTT", "Nâng cao",
                "Video", "03/12/2026", "60 phút", 5.0, false, "",
                "Xây dựng ứng dụng Android chuẩn kiến trúc hiện đại đồng bộ dữ liệu thời gian thực."
        ));

        danhSachMau.add(new HocLieu(
                "HL04", "Đại số tuyến tính ứng dụng", "Toán ứng dụng", "Cơ bản",
                "PDF", "01/12/2026", "28 trang", 4.2, false, "",
                "Ma trận, định thức, hệ phương trình tuyến tính và không gian vectơ."
        ));
        danhSachMau.add(new HocLieu(
                "HL05", "Xác suất thống kê trong phân tích dữ liệu", "Toán ứng dụng", "Trung bình",
                "Bài giảng", "02/12/2026", "40 phút", 4.6, false, "",
                "Các quy luật phân phối xác suất, ước lượng tham số và kiểm định giả thuyết."
        ));
        danhSachMau.add(new HocLieu(
                "HL06", "Toán rời rạc và Lý thuyết đồ thị", "Toán ứng dụng", "Nâng cao",
                "PDF", "04/12/2026", "45 trang", 4.7, false, "",
                "Logic mệnh đề, thuật toán tìm đường đi ngắn nhất Dijkstra và cây khung nhỏ nhất."
        ));

        danhSachMau.add(new HocLieu(
                "HL07", "Ngữ pháp tiếng Anh giao tiếp nền tảng", "Ngoại ngữ", "Cơ bản",
                "Video", "01/12/2026", "35 phút", 4.9, true, "",
                "Hệ thống 12 thì cơ bản, câu điều kiện và các mẫu câu giao tiếp hàng ngày."
        ));
        danhSachMau.add(new HocLieu(
                "HL08", "Luyện nghe và đọc hiểu TOEIC 650+", "Ngoại ngữ", "Trung bình",
                "Bài giảng", "03/12/2026", "50 phút", 4.8, false, "",
                "Chiến thuật làm bài Part 3, Part 4 và từ vựng chủ đề văn phòng, thương mại."
        ));
        danhSachMau.add(new HocLieu(
                "HL09", "Tiếng Anh chuyên ngành Công nghệ thông tin", "Ngoại ngữ", "Nâng cao",
                "PDF", "05/12/2026", "38 trang", 4.6, false, "",
                "Đọc hiểu tài liệu kỹ thuật, viết báo cáo dự án và thuyết trình phần mềm bằng tiếng Anh."
        ));

        danhSachMau.add(new HocLieu(
                "HL10", "Nguyên lý Kinh tế vi mô", "Kinh tế", "Cơ bản",
                "PDF", "02/12/2026", "30 trang", 4.3, false, "",
                "Quy luật cung cầu, độ co giãn của giá và hành vi lựa chọn của người tiêu dùng."
        ));
        danhSachMau.add(new HocLieu(
                "HL11", "Quản trị dự án khởi nghiệp số", "Kinh tế", "Trung bình",
                "Video", "04/12/2026", "55 phút", 4.7, false, "",
                "Lập kế hoạch kinh doanh, phân tích mô hình Canvas và quản lý rủi ro dự án."
        ));
        danhSachMau.add(new HocLieu(
                "HL12", "Phân tích tài chính doanh nghiệp", "Kinh tế", "Nâng cao",
                "Bài giảng", "06/12/2026", "48 phút", 4.5, false, "",
                "Đọc hiểu bảng cân đối kế toán, báo cáo lưu chuyển tiền tệ và định giá đầu tư."
        ));

        for (HocLieu hl : danhSachMau) {
            ContentValues values = getContentValuesFromHocLieu(hl);
            db.insert(TABLE_HOC_LIEU, null, values);
        }
    }

    private ContentValues getContentValuesFromHocLieu(HocLieu hl) {
        ContentValues values = new ContentValues();
        values.put(COL_ID, hl.getId());
        values.put(COL_TIEU_DE, hl.getTieuDe());
        values.put(COL_LINH_VUC, hl.getLinhVuc());
        values.put(COL_MUC_DO, hl.getMucDo());
        values.put(COL_THE_LOAI, hl.getTheLoai());
        values.put(COL_NGAY_DANG, hl.getNgayDang());
        values.put(COL_THOI_LUONG_HOAC_SO_TRANG, hl.getThoiLuongHoacSoTrang());
        values.put(COL_DIEM_DANH_GIA, hl.getDiemDanhGia());
        values.put(COL_YEU_THICH, hl.isYeuThich() ? 1 : 0);
        values.put(COL_DUONG_DAN, hl.getDuongDan());
        values.put(COL_MO_TA, hl.getMoTa());
        return values;
    }

    private HocLieu cursorToHocLieu(Cursor cursor) {
        HocLieu hl = new HocLieu();
        hl.setId(cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)));
        hl.setTieuDe(cursor.getString(cursor.getColumnIndexOrThrow(COL_TIEU_DE)));
        hl.setLinhVuc(cursor.getString(cursor.getColumnIndexOrThrow(COL_LINH_VUC)));
        hl.setMucDo(cursor.getString(cursor.getColumnIndexOrThrow(COL_MUC_DO)));
        hl.setTheLoai(cursor.getString(cursor.getColumnIndexOrThrow(COL_THE_LOAI)));
        hl.setNgayDang(cursor.getString(cursor.getColumnIndexOrThrow(COL_NGAY_DANG)));
        hl.setThoiLuongHoacSoTrang(cursor.getString(cursor.getColumnIndexOrThrow(COL_THOI_LUONG_HOAC_SO_TRANG)));
        hl.setDiemDanhGia(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DIEM_DANH_GIA)));
        hl.setYeuThich(cursor.getInt(cursor.getColumnIndexOrThrow(COL_YEU_THICH)) == 1);
        hl.setDuongDan(cursor.getString(cursor.getColumnIndexOrThrow(COL_DUONG_DAN)));
        hl.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow(COL_MO_TA)));
        return hl;
    }

    public long themHocLieu(HocLieu hl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = getContentValuesFromHocLieu(hl);
        return db.insertWithOnConflict(TABLE_HOC_LIEU, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public int suaHocLieu(HocLieu hl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = getContentValuesFromHocLieu(hl);
        return db.update(TABLE_HOC_LIEU, values, COL_ID + " = ?", new String[]{hl.getId()});
    }

    public int xoaHocLieu(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_HOC_LIEU, COL_ID + " = ?", new String[]{id});
    }

    public List<HocLieu> layTatCaHocLieu() {
        List<HocLieu> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HOC_LIEU + " ORDER BY " + COL_NGAY_DANG + " DESC", null)) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToHocLieu(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public List<HocLieu> layDanhSachTheoLinhVucVaMucDo(String linhVuc, String mucDo) {
        List<HocLieu> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_HOC_LIEU + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (linhVuc != null && !linhVuc.isEmpty() && !linhVuc.equalsIgnoreCase("Tất cả")) {
            query.append(" AND ").append(COL_LINH_VUC).append(" = ?");
            args.add(linhVuc);
        }
        if (mucDo != null && !mucDo.isEmpty() && !mucDo.equalsIgnoreCase("Tất cả")) {
            query.append(" AND ").append(COL_MUC_DO).append(" = ?");
            args.add(mucDo);
        }

        try (Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]))) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToHocLieu(cursor));
                } while (cursor.moveToNext());
            }
        }
        return list;
    }

    public int capNhatDiemDanhGia(String id, double diemMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DIEM_DANH_GIA, diemMoi);
        return db.update(TABLE_HOC_LIEU, values, COL_ID + " = ?", new String[]{id});
    }

    public int capNhatYeuThich(String id, boolean yeuThich) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_YEU_THICH, yeuThich ? 1 : 0);
        return db.update(TABLE_HOC_LIEU, values, COL_ID + " = ?", new String[]{id});
    }

    public HocLieu layHocLieuTheoId(String id) {
        if (id == null || id.trim().isEmpty()) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_HOC_LIEU + " WHERE " + COL_ID + " = ? LIMIT 1",
                new String[]{id.trim()}
        )) {
            if (cursor.moveToFirst()) {
                return cursorToHocLieu(cursor);
            }
        }
        return null;
    }
}
