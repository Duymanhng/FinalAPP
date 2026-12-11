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
    private static final int DATABASE_VERSION = 2; // Version 2 để cập nhật bảng mới

    private static DatabaseHelper instance;

    public static final String TABLE_HOC_LIEU = "HocLieu";
    public static final String COL_ID = "id";
    public static final String COL_TEN_HL = "tenHocLieu";
    public static final String COL_TEN_ND = "tenNguoiDung";
    public static final String COL_NGAY_TAO_HL = "ngayTaoHocLieu";
    public static final String COL_LINH_VUC = "linhVuc";
    public static final String COL_MUC_DO = "mucDo";
    public static final String COL_MO_TA = "moTa";
    public static final String COL_TONG_DIEM = "tongDiem";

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
                COL_TEN_HL + " TEXT NOT NULL, " +
                COL_TEN_ND + " TEXT, " +
                COL_NGAY_TAO_HL + " TEXT, " +
                COL_LINH_VUC + " TEXT, " +
                COL_MUC_DO + " TEXT, " +
                COL_MO_TA + " TEXT, " +
                COL_TONG_DIEM + " REAL DEFAULT 0.0" +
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

        // 1. CNTT (3 mức độ)
        danhSachMau.add(new HocLieu(
                "HL01", "Lập trình Java cơ bản cho Android", "Tuyết Băng", "01/12/2026",
                "CNTT", "Cơ bản", "Tổng quan cú pháp Java, hướng đối tượng và cách xử lý sự kiện giao diện.", 4.8f
        ));
        danhSachMau.add(new HocLieu(
                "HL02", "Cấu trúc dữ liệu và Giải thuật", "Tuyết Băng", "02/12/2026",
                "CNTT", "Trung bình", "Phân tích độ phức tạp thuật toán, danh sách liên kết, cây nhị phân và đồ thị.", 4.5f
        ));
        danhSachMau.add(new HocLieu(
                "HL03", "Kiến trúc MVVM và Firebase Realtime", "Tuyết Băng", "03/12/2026",
                "CNTT", "Nâng cao", "Xây dựng ứng dụng Android chuẩn kiến trúc hiện đại đồng bộ dữ liệu thời gian thực.", 5.0f
        ));

        // 2. Toán (3 mức độ)
        danhSachMau.add(new HocLieu(
                "HL04", "Đại số tuyến tính ứng dụng", "Tuyết Băng", "01/12/2026",
                "Toán", "Cơ bản", "Ma trận, định thức, hệ phương trình tuyến tính và không gian vectơ.", 4.2f
        ));
        danhSachMau.add(new HocLieu(
                "HL05", "Xác suất thống kê trong phân tích dữ liệu", "Tuyết Băng", "02/12/2026",
                "Toán", "Trung bình", "Các quy luật phân phối xác suất, ước lượng tham số và kiểm định giả thuyết.", 4.6f
        ));
        danhSachMau.add(new HocLieu(
                "HL06", "Toán rời rạc và Lý thuyết đồ thị", "Tuyết Băng", "04/12/2026",
                "Toán", "Nâng cao", "Logic mệnh đề, thuật toán tìm đường đi ngắn nhất Dijkstra và cây khung nhỏ nhất.", 4.7f
        ));

        // 3. Ngoại ngữ (3 mức độ)
        danhSachMau.add(new HocLieu(
                "HL07", "Ngữ pháp tiếng Anh giao tiếp nền tảng", "Tuyết Băng", "01/12/2026",
                "Ngoại ngữ", "Cơ bản", "Hệ thống 12 thì cơ bản, câu điều kiện và các mẫu câu giao tiếp hàng ngày.", 4.9f
        ));
        danhSachMau.add(new HocLieu(
                "HL08", "Luyện nghe và đọc hiểu TOEIC 650+", "Tuyết Băng", "03/12/2026",
                "Ngoại ngữ", "Trung bình", "Chiến thuật làm bài Part 3, Part 4 và từ vựng chủ đề văn phòng, thương mại.", 4.8f
        ));
        danhSachMau.add(new HocLieu(
                "HL09", "Tiếng Anh chuyên ngành Công nghệ thông tin", "Tuyết Băng", "05/12/2026",
                "Ngoại ngữ", "Nâng cao", "Đọc hiểu tài liệu kỹ thuật, viết báo cáo dự án và thuyết trình phần mềm bằng tiếng Anh.", 4.6f
        ));

        // 4. Kinh tế (3 mức độ)
        danhSachMau.add(new HocLieu(
                "HL10", "Nguyên lý Kinh tế vi mô", "Tuyết Băng", "02/12/2026",
                "Kinh tế", "Cơ bản", "Quy luật cung cầu, độ co giãn của giá và hành vi lựa chọn của người tiêu dùng.", 4.3f
        ));
        danhSachMau.add(new HocLieu(
                "HL11", "Quản trị dự án khởi nghiệp số", "Tuyết Băng", "04/12/2026",
                "Kinh tế", "Trung bình", "Lập kế hoạch kinh doanh, phân tích mô hình Canvas và quản lý rủi ro dự án.", 4.7f
        ));
        danhSachMau.add(new HocLieu(
                "HL12", "Phân tích tài chính doanh nghiệp", "Tuyết Băng", "06/12/2026",
                "Kinh tế", "Nâng cao", "Đọc hiểu bảng cân đối kế toán, báo cáo lưu chuyển tiền tệ và định giá đầu tư.", 4.5f
        ));

        for (HocLieu hl : danhSachMau) {
            ContentValues values = getContentValuesFromHocLieu(hl);
            db.insert(TABLE_HOC_LIEU, null, values);
        }
    }

    private ContentValues getContentValuesFromHocLieu(HocLieu hl) {
        ContentValues values = new ContentValues();
        values.put(COL_ID, hl.getId());
        values.put(COL_TEN_HL, hl.getTenHocLieu());
        values.put(COL_TEN_ND, hl.getTenNguoiDung());
        values.put(COL_NGAY_TAO_HL, hl.getNgayTaoHocLieu());
        values.put(COL_LINH_VUC, hl.getLinhVuc());
        values.put(COL_MUC_DO, hl.getMucDo());
        values.put(COL_MO_TA, hl.getMoTa());
        values.put(COL_TONG_DIEM, hl.getTongDiem());
        return values;
    }

    private HocLieu cursorToHocLieu(Cursor cursor) {
        HocLieu hl = new HocLieu();
        hl.setId(cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)));
        hl.setTenHocLieu(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEN_HL)));
        hl.setTenNguoiDung(cursor.getString(cursor.getColumnIndexOrThrow(COL_TEN_ND)));
        hl.setNgayTaoHocLieu(cursor.getString(cursor.getColumnIndexOrThrow(COL_NGAY_TAO_HL)));
        hl.setLinhVuc(cursor.getString(cursor.getColumnIndexOrThrow(COL_LINH_VUC)));
        hl.setMucDo(cursor.getString(cursor.getColumnIndexOrThrow(COL_MUC_DO)));
        hl.setMoTa(cursor.getString(cursor.getColumnIndexOrThrow(COL_MO_TA)));
        hl.setTongDiem(cursor.getFloat(cursor.getColumnIndexOrThrow(COL_TONG_DIEM)));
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
        try (Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HOC_LIEU + " ORDER BY " + COL_NGAY_TAO_HL + " DESC", null)) {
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

    public int capNhatTongDiem(String id, float diemMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TONG_DIEM, diemMoi);
        return db.update(TABLE_HOC_LIEU, values, COL_ID + " = ?", new String[]{id});
    }
}
