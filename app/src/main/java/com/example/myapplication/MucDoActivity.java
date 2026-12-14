package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MucDoActivity extends AppCompatActivity {

    private static final String PREFS_TIEN_DO_APP = "edutier_tien_do_hoc_lieu";

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private String linhVuc = "CNTT";

    private ProgressBar vongTronTienDo, thanhTienDoCoBan, thanhTienDoTrungBinh, thanhTienDoNangCao;
    private TextView phanTramTong, moTaTongTienDo;
    private TextView trangThaiCoBan, phanTramCoBan, moTaCoBan;
    private TextView trangThaiTrungBinh, phanTramTrungBinh, moTaTrungBinh, noiDungThongBaoLenCap;
    private View khungThongBaoLenCap;
    private TextView trangThaiNangCao, phanTramNangCao, moTaNangCao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.muc_do_hoc);

        Intent intent = getIntent();
        if (intent != null) {
            String extraVaiTro = intent.getStringExtra(DieuHuongManHinh.EXTRA_VAI_TRO);
            if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
                vaiTro = extraVaiTro.trim();
            }
            String extraEmail = intent.getStringExtra(DieuHuongManHinh.EXTRA_EMAIL);
            if (extraEmail != null) {
                email = extraEmail.trim();
            }
            String extraHoTen = intent.getStringExtra(DieuHuongManHinh.EXTRA_HO_TEN);
            if (extraHoTen != null) {
                hoTen = extraHoTen.trim();
            }
            String extraLinhVuc = intent.getStringExtra(DieuHuongManHinh.EXTRA_LINH_VUC);
            if (extraLinhVuc != null && !extraLinhVuc.trim().isEmpty()) {
                linhVuc = extraLinhVuc.trim();
            }
        }

        TextView tvTenLinhVuc = findViewById(R.id.tenlinhvuc);
        if (tvTenLinhVuc != null) {
            tvTenLinhVuc.setText(linhVuc);
        }

        anhXaViewTienDo();
        hienThiTienDoTheoLinhVuc(linhVuc);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        View theCoBan = findViewById(R.id.thecoban);
        if (theCoBan != null) {
            theCoBan.setOnClickListener(v -> moDanhSachTheoMucDo("Cơ bản"));
        }

        View theTrungBinh = findViewById(R.id.thetrungbinh);
        if (theTrungBinh != null) {
            theTrungBinh.setOnClickListener(v -> moDanhSachTheoMucDo("Trung bình"));
        }

        View theNangCao = findViewById(R.id.thenangcao);
        if (theNangCao != null) {
            theNangCao.setOnClickListener(v -> moDanhSachTheoMucDo("Nâng cao"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hienThiTienDoTheoLinhVuc(linhVuc);
    }

    private void moDanhSachTheoMucDo(String mucDo) {
        DieuHuongManHinh.moDanhSachHocLieu(this, linhVuc, mucDo, vaiTro);
    }

    private void anhXaViewTienDo() {
        vongTronTienDo = findViewById(R.id.vongtrontiendo);
        phanTramTong = findViewById(R.id.phantramtong);
        moTaTongTienDo = findViewById(R.id.motatongtiendo);

        trangThaiCoBan = findViewById(R.id.trangthaicoban);
        thanhTienDoCoBan = findViewById(R.id.thanhtiendocoban);
        phanTramCoBan = findViewById(R.id.phantramcoban);
        moTaCoBan = findViewById(R.id.motacoban);

        trangThaiTrungBinh = findViewById(R.id.trangthaitrungbinh);
        thanhTienDoTrungBinh = findViewById(R.id.thanhtiendotrungbinh);
        phanTramTrungBinh = findViewById(R.id.phantramtrungbinh);
        moTaTrungBinh = findViewById(R.id.motatrungbinh);
        khungThongBaoLenCap = findViewById(R.id.khungthongbaolencap);
        noiDungThongBaoLenCap = findViewById(R.id.noidungthongbaolencap);

        trangThaiNangCao = findViewById(R.id.trangthainangcao);
        thanhTienDoNangCao = findViewById(R.id.thanhtiendonangcao);
        phanTramNangCao = findViewById(R.id.phantramnangcao);
        moTaNangCao = findViewById(R.id.motanangcao);
    }

    private void hienThiTienDoTheoLinhVuc(String tenLinhVuc) {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        SharedPreferences prefsTienDo = getSharedPreferences(PREFS_TIEN_DO_APP, MODE_PRIVATE);
        SharedPreferences prefsDanhSach = getSharedPreferences(DanhSachHocLieuActivity.PREFS_TIEN_DO, MODE_PRIVATE);
        Set<String> dsHoanThanh = prefsDanhSach.getStringSet(DanhSachHocLieuActivity.KEY_DS_HOAN_THANH, new HashSet<>());

        List<HocLieu> dsCoBan = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Cơ bản");
        List<HocLieu> dsTrungBinh = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Trung bình");
        List<HocLieu> dsNangCao = db.layDanhSachTheoLinhVucVaMucDo(tenLinhVuc, "Nâng cao");

        int tongCoBan = dsCoBan.size();
        int hoanThanhCoBan = 0;
        for (HocLieu hl : dsCoBan) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhCoBan++;
            }
        }
        int savedCoBan = prefsTienDo.getInt(taoKey(tenLinhVuc, "Cơ bản", "hoan_thanh"), -1);
        if (savedCoBan >= 0) {
            hoanThanhCoBan = Math.max(hoanThanhCoBan, Math.min(savedCoBan, tongCoBan));
        }

        int tongTrungBinh = dsTrungBinh.size();
        int hoanThanhTrungBinh = 0;
        for (HocLieu hl : dsTrungBinh) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhTrungBinh++;
            }
        }
        int savedTrungBinh = prefsTienDo.getInt(taoKey(tenLinhVuc, "Trung bình", "hoan_thanh"), -1);
        if (savedTrungBinh >= 0) {
            hoanThanhTrungBinh = Math.max(hoanThanhTrungBinh, Math.min(savedTrungBinh, tongTrungBinh));
        }

        int tongNangCao = dsNangCao.size();
        int hoanThanhNangCao = 0;
        for (HocLieu hl : dsNangCao) {
            if (hl.getId() != null && dsHoanThanh.contains(hl.getId().trim())) {
                hoanThanhNangCao++;
            }
        }
        int savedNangCao = prefsTienDo.getInt(taoKey(tenLinhVuc, "Nâng cao", "hoan_thanh"), -1);
        if (savedNangCao >= 0) {
            hoanThanhNangCao = Math.max(hoanThanhNangCao, Math.min(savedNangCao, tongNangCao));
        }

        int ptCoBan = tinhPhanTram(hoanThanhCoBan, tongCoBan);
        int ptTrungBinh = tinhPhanTram(hoanThanhTrungBinh, tongTrungBinh);
        int ptNangCao = tinhPhanTram(hoanThanhNangCao, tongNangCao);

        int daHoanThanh = hoanThanhCoBan + hoanThanhTrungBinh + hoanThanhNangCao;
        int tongHocLieu = tongCoBan + tongTrungBinh + tongNangCao;
        int tongPhanTram = tinhPhanTram(daHoanThanh, tongHocLieu);

        if (vongTronTienDo != null) vongTronTienDo.setProgress(tongPhanTram);
        if (phanTramTong != null) phanTramTong.setText(tongPhanTram + "%");
        if (moTaTongTienDo != null) {
            moTaTongTienDo.setText(daHoanThanh + " / " + tongHocLieu + " học liệu đã hoàn thành");
        }

        capNhatTheMucDo(trangThaiCoBan, thanhTienDoCoBan, phanTramCoBan, moTaCoBan,
                ptCoBan, tongCoBan, layChuDeMucDo(tenLinhVuc, "Cơ bản"));

        capNhatTheMucDo(trangThaiTrungBinh, thanhTienDoTrungBinh, phanTramTrungBinh, moTaTrungBinh,
                ptTrungBinh, tongTrungBinh, layChuDeMucDo(tenLinhVuc, "Trung bình"));

        if (khungThongBaoLenCap != null) {
            boolean duDieuKienLenCap = ptTrungBinh >= 70;
            khungThongBaoLenCap.setVisibility(duDieuKienLenCap ? View.VISIBLE : View.GONE);
            if (duDieuKienLenCap && noiDungThongBaoLenCap != null) {
                noiDungThongBaoLenCap.setText("Bạn đã đạt trên 70% – sẵn sàng lên cấp Nâng cao!");
            }
        }

        capNhatTheMucDo(trangThaiNangCao, thanhTienDoNangCao, phanTramNangCao, moTaNangCao,
                ptNangCao, tongNangCao, layChuDeMucDo(tenLinhVuc, "Nâng cao"));
    }

    private void capNhatTheMucDo(TextView tvTrangThai, ProgressBar thanhTienDo, TextView tvPhanTram,
                                 TextView tvMoTa, int phanTram, int tongHocLieu, String chuDe) {
        if (tvTrangThai != null) {
            tvTrangThai.setText(xacDinhTrangThai(phanTram));
        }
        if (thanhTienDo != null) {
            thanhTienDo.setProgress(phanTram);
        }
        if (tvPhanTram != null) {
            tvPhanTram.setText(phanTram + "%");
        }
        if (tvMoTa != null) {
            tvMoTa.setText(tongHocLieu + " học liệu · " + chuDe);
        }
    }

    private String xacDinhTrangThai(int phanTram) {
        if (phanTram >= 100) {
            return "Hoàn thành";
        }
        if (phanTram > 0) {
            return "Đang học";
        }
        return "Chưa bắt đầu";
    }

    private String taoKey(String linhVuc, String mucDo, String loai) {
        return (linhVuc + "_" + mucDo + "_" + loai).toLowerCase().replace(" ", "_");
    }

    private int[] layMacDinhMucDo(String linhVuc, String mucDo) {
        if ("Toán ứng dụng".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{14, 15};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{5, 15};
            return new int[]{0, 10};
        }
        if ("Ngoại ngữ".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{18, 18};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{14, 18};
            return new int[]{3, 12};
        }
        if ("Kinh tế".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{15, 15};
            if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{9, 16};
            return new int[]{0, 12};
        }
        // CNTT mặc định
        if ("Cơ bản".equalsIgnoreCase(mucDo)) return new int[]{18, 18};
        if ("Trung bình".equalsIgnoreCase(mucDo)) return new int[]{14, 20};
        return new int[]{0, 10};
    }

    private String layChuDeMucDo(String linhVuc, String mucDo) {
        if ("Toán ứng dụng".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return "Đại số tuyến tính, Giải tích";
            if ("Trung bình".equalsIgnoreCase(mucDo)) return "Xác suất thống kê, Tối ưu hóa";
            return "Phương pháp số, Mô hình toán học";
        }
        if ("Ngoại ngữ".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return "Ngữ pháp nền tảng, Từ vựng cốt lõi";
            if ("Trung bình".equalsIgnoreCase(mucDo)) return "Đọc hiểu học thuật, Nghe nói";
            return "Viết luận chuyên sâu, Giao tiếp nâng cao";
        }
        if ("Kinh tế".equalsIgnoreCase(linhVuc)) {
            if ("Cơ bản".equalsIgnoreCase(mucDo)) return "Kinh tế vi mô, Kinh tế vĩ mô";
            if ("Trung bình".equalsIgnoreCase(mucDo)) return "Tài chính doanh nghiệp, Marketing";
            return "Phân tích đầu tư, Chiến lược kinh doanh";
        }
        // CNTT mặc định
        if ("Cơ bản".equalsIgnoreCase(mucDo)) return "Nền tảng lập trình, cấu trúc dữ liệu";
        if ("Trung bình".equalsIgnoreCase(mucDo)) return "Lập trình hướng đối tượng, CSDL";
        return "Kiến trúc phần mềm, Android nâng cao";
    }

    private int tinhPhanTram(int hoanThanh, int tong) {
        if (tong <= 0) {
            return 0;
        }
        return Math.round((hoanThanh * 100f) / tong);
    }
    public static void luuTienDoHocLieu(android.content.Context context, String linhVuc, String mucDo,
                                        int hoanThanh, int tongHocLieu) {
        if (context == null || linhVuc == null || mucDo == null) {
            return;
        }
        String prefix = (linhVuc.trim() + "_" + mucDo.trim())
                .toLowerCase(java.util.Locale.ROOT)
                .replace(" ", "_");
        android.content.SharedPreferences prefs = context.getSharedPreferences(
                PREFS_TIEN_DO_APP, android.content.Context.MODE_PRIVATE
        );
        int tongHopLe = Math.max(0, tongHocLieu);
        int hoanThanhHopLe = Math.max(0, Math.min(hoanThanh, tongHopLe));

        prefs.edit()
                .putInt(prefix + "_hoan_thanh", hoanThanhHopLe)
                .putInt(prefix + "_tong", tongHopLe)
                .apply();
    }
}