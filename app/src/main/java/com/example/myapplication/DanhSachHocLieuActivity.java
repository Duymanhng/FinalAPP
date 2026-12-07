package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.adapter.HocLieuAdapter;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class DanhSachHocLieuActivity extends AppCompatActivity {

    private ListView lvHocLieu;
    private HocLieuAdapter adapter;
    private final List<HocLieu> danhSachGoc = new ArrayList<>();
    private final List<HocLieu> danhSachHienThi = new ArrayList<>();

    private TextView tvChuThichSoLuong;
    private TextView tvLocTheLoai;
    private TextView tvSapXep;
    private EditText edtTimKiem;
    private FloatingActionButton fabThemHocLieu;

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private boolean laQuanTri = false;
    private String linhVucLoc = null;
    private String mucDoLoc = null;
    private String theLoaiDangChon = "Tất cả";
    private boolean sapXepTheoDanhGia = true;

    private TextView tvTieuDePhu;
    private TextView tvTieuDeManHinh;
    private String linhVuc = "";
    private String mucDo = "";
    private String cheDoDanhSach = "";
    private String tuKhoaBanDau = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.danh_sach_hoc_lieu);

        Intent intent = getIntent();
        if (intent != null) {
            String extraVaiTro = intent.getStringExtra(DieuHuongManHinh.EXTRA_VAI_TRO);
            if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
                vaiTro = extraVaiTro.trim();
            }
            email = nonNull(intent.getStringExtra(DieuHuongManHinh.EXTRA_EMAIL));
            hoTen = nonNull(intent.getStringExtra(DieuHuongManHinh.EXTRA_HO_TEN));
            laQuanTri = "QUAN_TRI".equalsIgnoreCase(vaiTro);

            String extraLinhVuc = intent.getStringExtra(DieuHuongManHinh.EXTRA_LINH_VUC);
            if (extraLinhVuc != null) {
                linhVuc = extraLinhVuc.trim();
                linhVucLoc = linhVuc;
            }

            String extraMucDo = intent.getStringExtra(DieuHuongManHinh.EXTRA_MUC_DO);
            if (extraMucDo != null) {
                mucDo = extraMucDo.trim();
                mucDoLoc = mucDo;
            }

            String extraCheDo = intent.getStringExtra(DieuHuongManHinh.EXTRA_CHE_DO_DANH_SACH);
            if (extraCheDo != null) {
                cheDoDanhSach = extraCheDo.trim();
            }

            String extraTuKhoa = intent.getStringExtra(DieuHuongManHinh.EXTRA_TU_KHOA);
            if (extraTuKhoa != null) {
                tuKhoaBanDau = extraTuKhoa.trim();
            }
        }

        anhXaView();
        khoiTaoDuLieuMau();
        thietLapDanhSach();
        thietLapSuKien();
        String tuKhoa = getIntent().getStringExtra("TU_KHOA");
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            edtTimKiem.setText(tuKhoa.trim());
        }
        apDungBoLoc();
    }

    private void moTrangCaNhan() {
        Intent intent = new Intent(DanhSachHocLieuActivity.this, TrangCaNhanActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        startActivity(intent);
    }

    private void anhXaView() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        ImageButton btnTuyChon = findViewById(R.id.nuttuychon);
        if (btnTuyChon != null) {
            btnTuyChon.setOnClickListener(v -> {
                PopupMenu menu = new PopupMenu(this, v);
                menu.getMenu().add("Trang cá nhân");
                menu.getMenu().add("Lịch đọc");
                menu.setOnMenuItemClickListener(item -> {
                    String title = item.getTitle() != null ? item.getTitle().toString() : "";
                    if ("Trang cá nhân".equals(title)) {
                        moTrangCaNhan();
                        return true;
                    } else if ("Lịch đọc".equals(title)) {
                        Intent intent = new Intent(DanhSachHocLieuActivity.this, LichDocActivity.class);
                        intent.putExtra("VAI_TRO", vaiTro);
                        intent.putExtra("EMAIL", email);
                        intent.putExtra("HO_TEN", hoTen);
                        startActivity(intent);
                        return true;
                    }
                    return false;
                });
                menu.show();
            });
        }

        lvHocLieu = findViewById(R.id.danhsachhoclieu);
        tvChuThichSoLuong = findViewById(R.id.chuthichsoluong);
        tvLocTheLoai = findViewById(R.id.chuloctheloai);
        tvSapXep = findViewById(R.id.chusapxep);
        edtTimKiem = findViewById(R.id.onhaptimkiem);
        fabThemHocLieu = findViewById(R.id.nutthemhoclieu);

        if (fabThemHocLieu != null) {
            fabThemHocLieu.setVisibility(laQuanTri ? View.VISIBLE : View.GONE);
        }
        if (edtTimKiem != null && !tuKhoaBanDau.isEmpty()) {
            edtTimKiem.setText(tuKhoaBanDau);
        }
        capNhatTieuDeManHinh();
    }
    private void capNhatTieuDeManHinh() {
        if (DieuHuongManHinh.CHE_DO_DA_LUU.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) tvTieuDePhu.setText("Danh sách yêu thích");
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Học liệu đã lưu");
        }
        else if (DieuHuongManHinh.CHE_DO_TAT_CA.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) tvTieuDePhu.setText("Tất cả lĩnh vực");
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Tài liệu đọc");
        }
        else if (DieuHuongManHinh.CHE_DO_TIM_KIEM.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) tvTieuDePhu.setText("Kết quả tìm kiếm");
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Tìm học liệu");
        }
        else if (!linhVuc.isEmpty() || !mucDo.isEmpty()) {
            String phu = linhVuc + (!linhVuc.isEmpty() && !mucDo.isEmpty() ? " · " : "") + mucDo;
            if (tvTieuDePhu != null) tvTieuDePhu.setText(phu);
        }
    }
    private void thietLapDanhSach() {
        adapter = new HocLieuAdapter(this, danhSachHienThi, laQuanTri, new HocLieuAdapter.OnHocLieuActionListener() {
            @Override
            public void onItemClick(HocLieu hocLieu, int position) {
                Intent intent = new Intent(DanhSachHocLieuActivity.this, ChiTietHocLieuActivity.class);
                intent.putExtra(DieuHuongManHinh.EXTRA_VAI_TRO, vaiTro);
                intent.putExtra(DieuHuongManHinh.EXTRA_EMAIL, email);
                intent.putExtra(DieuHuongManHinh.EXTRA_HO_TEN, hoTen);
                intent.putExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, hocLieu);
                startActivity(intent);
            }
            @Override
            public void onToggleYeuThich(HocLieu hocLieu, int position) {
                hocLieu.setYeuThich(!hocLieu.isYeuThich());
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onSuaClick(HocLieu hocLieu, int position) {
                DieuHuongManHinh.moThemSuaHocLieu(DanhSachHocLieuActivity.this, hocLieu);
            }
            @Override
            public void onXoaClick(HocLieu hocLieu, int position) {
                new AlertDialog.Builder(DanhSachHocLieuActivity.this)
                        .setTitle("Xóa học liệu")
                        .setMessage("Bạn có chắc muốn xóa \"" + hocLieu.getTieuDe() + "\"?")
                        .setPositiveButton("Xóa", (d, w) -> {
                            danhSachGoc.remove(hocLieu);
                            apDungBoLoc();
                            Toast.makeText(DanhSachHocLieuActivity.this, "Đã xóa học liệu", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });

        lvHocLieu.setAdapter(adapter);
    }
    private void thietLapSuKien() {
        edtTimKiem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                apDungBoLoc();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        findViewById(R.id.nutloctheloai).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] loaiOptions = {"Tất cả", "PDF", "Video", "Slide", "Đề thi", "Mã nguồn"};
            for (String loai : loaiOptions) {
                menu.getMenu().add(loai);
            }
            menu.setOnMenuItemClickListener(item -> {
                theLoaiDangChon = item.getTitle() != null ? item.getTitle().toString() : "Tất cả";
                tvLocTheLoai.setText("Thể loại: " + theLoaiDangChon);
                apDungBoLoc();
                return true;
            });
            menu.show();
        });

        findViewById(R.id.nutsapxep).setOnClickListener(v -> {
            sapXepTheoDanhGia = !sapXepTheoDanhGia;
            tvSapXep.setText(sapXepTheoDanhGia ? "Sắp xếp: Đánh giá" : "Sắp xếp: Tên A-Z");
            apDungBoLoc();
        });

        if (fabThemHocLieu != null) {
            fabThemHocLieu.setOnClickListener(v ->
                    DieuHuongManHinh.moThemSuaHocLieu(DanhSachHocLieuActivity.this, null)
            );
        }
    }
    private void apDungBoLoc() {
        String tuKhoa = edtTimKiem.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<HocLieu> ketQua = new ArrayList<>();

        for (HocLieu hl : danhSachGoc) {
            boolean khopLinhVuc = linhVuc.isEmpty()
                    || (hl.getLinhVuc() != null && hl.getLinhVuc().equalsIgnoreCase(linhVuc));
            boolean khopMucDo = mucDo.isEmpty()
                    || (hl.getMucDo() != null && hl.getMucDo().equalsIgnoreCase(mucDo));
            boolean khopDaLuu = !DieuHuongManHinh.CHE_DO_DA_LUU.equals(cheDoDanhSach)
                    || hl.isYeuThich();
            boolean khopLoai = "Tất cả".equals(theLoaiDangChon)
                    || (hl.getTheLoai() != null && hl.getTheLoai().equalsIgnoreCase(theLoaiDangChon));
            boolean khopTuKhoa = tuKhoa.isEmpty()
                    || (hl.getTieuDe() != null && hl.getTieuDe().toLowerCase(Locale.ROOT).contains(tuKhoa));

            if (khopLinhVuc && khopMucDo && khopDaLuu && khopLoai && khopTuKhoa) {
                ketQua.add(hl);
            }
        }

        if (sapXepTheoDanhGia) {
            Collections.sort(ketQua, (a, b) -> Double.compare(b.getDiemDanhGia(), a.getDiemDanhGia()));
        }
        else {
            Collections.sort(ketQua, (a, b) -> a.getTieuDe().compareToIgnoreCase(b.getTieuDe()));
        }

        adapter.capNhatDanhSach(ketQua);
        StringBuilder moTa = new StringBuilder();
        moTa.append(ketQua.size()).append(" học liệu");
        if (linhVucLoc != null && !linhVucLoc.trim().isEmpty()) {
            moTa.append(" · ").append(linhVucLoc.trim());
        }
        if (mucDoLoc != null && !mucDoLoc.trim().isEmpty()) {
            moTa.append(" (").append(mucDoLoc.trim()).append(")");
        }
        if (laQuanTri) {
            moTa.append(" · Chế độ Quản trị viên");
        }
        tvChuThichSoLuong.setText(moTa.toString());
    }

    private void khoiTaoDuLieuMau() {
        danhSachGoc.clear();
        danhSachGoc.add(new HocLieu("1", "Lập trình hướng đối tượng với Java", "CNTT", "Trung bình", "PDF", "12/11/2026", "42 trang", 4.9, true, "https://example.com/java-oop.pdf", "Giáo trình OOP Java đầy đủ ví dụ."));
        danhSachGoc.add(new HocLieu("2", "Thiết kế RecyclerView & ListView mượt", "CNTT", "Trung bình", "Video", "10/11/2026", "24 phút", 4.8, false, "https://example.com/listview-video", "Hướng dẫn áp dụng ViewHolder tối ưu cuộn."));
        danhSachGoc.add(new HocLieu("3", "Slide Chương 4: Lớp và đối tượng", "CNTT", "Cơ bản", "Slide", "08/11/2026", "36 slide", 4.7, true, "https://example.com/slide-c4", "Bài giảng tóm tắt trên lớp."));
        danhSachGoc.add(new HocLieu("4", "Đề thi giữa kỳ Cấu trúc dữ liệu & Giải thuật", "CNTT", "Trung bình", "Đề thi", "05/11/2026", "60 phút · 40 câu", 4.6, false, "https://example.com/dethi-ctdl", "Bộ đề ôn tập có đáp án chi tiết."));
        danhSachGoc.add(new HocLieu("5", "Source code mẫu EduTier Adapter & SQLite", "CNTT", "Nâng cao", "Mã nguồn", "02/11/2026", "12 file Java", 4.9, true, "https://github.com/Duymanhng/FinalAPP", "Mã nguồn tham khảo thực hành."));
        danhSachGoc.add(new HocLieu("6", "Giải tích 2 – Tích phân bội và ứng dụng", "Toán ứng dụng", "Trung bình", "PDF", "29/10/2026", "28 trang", 4.5, false, "https://example.com/gt2.pdf", "Tài liệu bài tập có lời giải."));
        danhSachGoc.add(new HocLieu("7", "Kỹ năng đọc hiểu IELTS Academic Reading", "Ngoại ngữ", "Trung bình", "Video", "25/10/2026", "32 phút", 4.8, true, "https://example.com/ielts-video", "Chiến lược làm bài nhanh và chính xác."));
        danhSachGoc.add(new HocLieu("8", "Slide Kinh tế vi mô – Cung cầu thị trường", "Kinh tế", "Cơ bản", "Slide", "20/10/2026", "30 slide", 4.4, false, "https://example.com/ktvm-slide", "Tổng hợp đồ thị cân bằng cung cầu."));
    }

    private static String nonNull(String value) {
        return value == null ? "" : value.trim();
    }
}
