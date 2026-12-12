package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.myapplication.adapters.HocLieuAdapter;
import com.example.myapplication.models.HocLieu;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class DanhSachHocLieuActivity extends AppCompatActivity {

    private ImageButton nutQuayLai, nutTuyChon;
    private TextView tieuDePhu, tieuDeManHinh, chuLocTheLoai, chuSapXep, chuThichSoLuong;
    private EditText oNhapTimKiem;
    private ConstraintLayout nutLocTheLoai, nutSapXep;
    private ListView listViewHocLieu;
    private FloatingActionButton nutThemHocLieu;

    private SessionManager session;
    private final List<HocLieu> danhSachGoc = new ArrayList<>();
    private final List<HocLieu> danhSachHienThi = new ArrayList<>();
    private HocLieuAdapter adapter;

    private String linhVucHienTai = "CNTT";
    private String mucDoHienTai = "Trung bình";
    private String theLoaiDangLoc = "Tất cả";
    private String kieuSapXep = "Đánh giá";
    private boolean chiXemYeuThich = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.danh_sach_hoc_lieu);

        session = new SessionManager(this);
        anhXaView();

        if (getIntent() != null) {
            if (getIntent().hasExtra("LINH_VUC")) {
                linhVucHienTai = getIntent().getStringExtra("LINH_VUC");
            }
            if (getIntent().hasExtra("MUC_DO")) {
                mucDoHienTai = getIntent().getStringExtra("MUC_DO");
            }
            if (getIntent().hasExtra("TU_KHOA_TIM_KIEM")) {
                oNhapTimKiem.setText(getIntent().getStringExtra("TU_KHOA_TIM_KIEM"));
            }
            chiXemYeuThich = getIntent().getBooleanExtra("CHI_XEM_YEU_THICH", false);
        }

        tieuDePhu.setText(chiXemYeuThich ? "Học liệu đã lưu" : (linhVucHienTai + " · " + mucDoHienTai));

        phanQuyenGiaoDien();
        khoiTaoDuLieuMau();
        thietLapSuKien();
        locVaSapXepDuLieu();
    }

    private void anhXaView() {
        nutQuayLai = findViewById(R.id.nutquaylai);
        nutTuyChon = findViewById(R.id.nuttuychon);
        tieuDePhu = findViewById(R.id.tieudephu);
        tieuDeManHinh = findViewById(R.id.tieudemanhinh);
        oNhapTimKiem = findViewById(R.id.onhaptimkiem);
        nutLocTheLoai = findViewById(R.id.nutloctheloai);
        chuLocTheLoai = findViewById(R.id.chuloctheloai);
        nutSapXep = findViewById(R.id.nutsapxep);
        chuSapXep = findViewById(R.id.chusapxep);
        chuThichSoLuong = findViewById(R.id.chuthichsoluong);
        listViewHocLieu = findViewById(R.id.danhsachhoclieu);
        nutThemHocLieu = findViewById(R.id.nutthemhoclieu);
    }

    private void phanQuyenGiaoDien() {
        nutThemHocLieu.setVisibility(session.isGuest() ? View.GONE : View.VISIBLE);
    }

    private void khoiTaoDuLieuMau() {
        String uid = session.getUserId();
        danhSachGoc.add(new HocLieu("1", "Lập trình hướng đối tượng với Java", linhVucHienTai, mucDoHienTai, "PDF", "12/11/2026", "24 trang", 4.8, "https://developer.android.com", true, uid));
        danhSachGoc.add(new HocLieu("2", "Cấu trúc dữ liệu & Giải thuật cơ bản", linhVucHienTai, mucDoHienTai, "Video", "10/11/2026", "45 phút", 4.9, "https://www.youtube.com", false, "admin_01"));
        danhSachGoc.add(new HocLieu("3", "Slide bài giảng Cơ sở dữ liệu SQLite", linhVucHienTai, mucDoHienTai, "Slide", "05/11/2026", "32 slide", 4.5, "https://sqlite.org", false, "user_khac"));

        adapter = new HocLieuAdapter(this, danhSachHienThi, session.getUserId(), session.getUserRole(),
                new HocLieuAdapter.OnHocLieuActionListener() {
                    @Override
                    public void onSuaClick(HocLieu hocLieu) {
                        hienThiDialogThemSua(hocLieu);
                    }

                    @Override
                    public void onXoaClick(HocLieu hocLieu) {
                        xacNhanXoaHocLieu(hocLieu);
                    }

                    @Override
                    public void onYeuThichClick(HocLieu hocLieu) {
                        hocLieu.setYeuThich(!hocLieu.isYeuThich());
                        locVaSapXepDuLieu();
                    }
                });
        listViewHocLieu.setAdapter(adapter);
    }

    private void thietLapSuKien() {
        nutQuayLai.setOnClickListener(v -> finish());

        // Tìm kiếm realtime
        oNhapTimKiem.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                locVaSapXepDuLieu();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Lọc theo thể loại
        nutLocTheLoai.setOnClickListener(v -> {
            String[] dsTheLoai = {"Tất cả", "PDF", "Video", "Slide"};
            new AlertDialog.Builder(this)
                    .setTitle("Chọn thể loại học liệu")
                    .setItems(dsTheLoai, (dialog, which) -> {
                        theLoaiDangLoc = dsTheLoai[which];
                        chuLocTheLoai.setText("Thể loại: " + theLoaiDangLoc);
                        locVaSapXepDuLieu();
                    })
                    .show();
        });

        // Sắp xếp
        nutSapXep.setOnClickListener(v -> {
            String[] dsSapXep = {"Đánh giá", "Mới nhất"};
            new AlertDialog.Builder(this)
                    .setTitle("Sắp xếp theo")
                    .setItems(dsSapXep, (dialog, which) -> {
                        kieuSapXep = dsSapXep[which];
                        chuSapXep.setText("Sắp xếp: " + kieuSapXep);
                        locVaSapXepDuLieu();
                    })
                    .show();
        });

        // Thêm mới
        nutThemHocLieu.setOnClickListener(v -> hienThiDialogThemSua(null));

        // Chạm item -> Tầng 4 (ChiTietHocLieuActivity)
        listViewHocLieu.setOnItemClickListener((parent, view, position, id) -> {
            HocLieu hl = danhSachHienThi.get(position);
            Intent intent = new Intent(this, ChiTietHocLieuActivity.class);
            intent.putExtra("HOC_LIEU", hl);
            startActivity(intent);
        });

        // Nhấn giữ item -> Sửa / Xóa có phân quyền
        listViewHocLieu.setOnItemLongClickListener((parent, view, position, id) -> {
            HocLieu hl = danhSachHienThi.get(position);

            if (session.isGuest()) {
                Toast.makeText(this, "Chế độ Khách chỉ được xem tài liệu!", Toast.LENGTH_SHORT).show();
                return true;
            }

            boolean isAdmin = session.isAdmin();
            boolean isOwner = session.getUserId().equals(hl.getNguoiTaoId());

            if (!isAdmin && !isOwner) {
                Toast.makeText(this, "Bạn chỉ được sửa/xóa học liệu do mình đăng tải!", Toast.LENGTH_SHORT).show();
                return true;
            }

            String[] luaChon = {"Chỉnh sửa học liệu", "Xóa học liệu"};
            new AlertDialog.Builder(this)
                    .setTitle(hl.getTen())
                    .setItems(luaChon, (dialog, which) -> {
                        if (which == 0) hienThiDialogThemSua(hl);
                        else xacNhanXoaHocLieu(hl);
                    })
                    .show();
            return true;
        });
    }

    private void locVaSapXepDuLieu() {
        String tuKhoa = oNhapTimKiem.getText().toString().trim().toLowerCase();
        danhSachHienThi.clear();

        for (HocLieu hl : danhSachGoc) {
            boolean khopTuKhoa = hl.getTen().toLowerCase().contains(tuKhoa);
            boolean khopTheLoai = "Tất cả".equals(theLoaiDangLoc) || hl.getTheLoai().equalsIgnoreCase(theLoaiDangLoc);
            boolean khopYeuThich = !chiXemYeuThich || hl.isYeuThich();

            if (khopTuKhoa && khopTheLoai && khopYeuThich) {
                danhSachHienThi.add(hl);
            }
        }

        if ("Đánh giá".equals(kieuSapXep)) {
            Collections.sort(danhSachHienThi, (a, b) -> Double.compare(b.getDiemDanhGia(), a.getDiemDanhGia()));
        } else {
            Collections.sort(danhSachHienThi, (a, b) -> b.getNgayTao().compareTo(a.getNgayTao()));
        }

        adapter.notifyDataSetChanged();
        chuThichSoLuong.setText(danhSachHienThi.size() + " học liệu · Nhấn giữ để sửa / xóa");
    }

    private void hienThiDialogThemSua(HocLieu hocLieuCanSua) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(hocLieuCanSua == null ? "Thêm học liệu mới" : "Cập nhật học liệu");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        final EditText edtTen = new EditText(this);
        edtTen.setHint("Tên học liệu");
        layout.addView(edtTen);

        final Spinner spnTheLoai = new Spinner(this);
        String[] dsLoai = {"PDF", "Video", "Slide"};
        spnTheLoai.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dsLoai));
        layout.addView(spnTheLoai);

        final EditText edtThoiLuong = new EditText(this);
        edtThoiLuong.setHint("Thời lượng / Số trang (VD: 20 trang)");
        layout.addView(edtThoiLuong);

        final EditText edtDuongDan = new EditText(this);
        edtDuongDan.setHint("Đường dẫn tài liệu (URL)");
        layout.addView(edtDuongDan);

        if (hocLieuCanSua != null) {
            edtTen.setText(hocLieuCanSua.getTen());
            edtThoiLuong.setText(hocLieuCanSua.getThoiLuong());
            edtDuongDan.setText(hocLieuCanSua.getDuongDan());
            for (int i = 0; i < dsLoai.length; i++) {
                if (dsLoai[i].equals(hocLieuCanSua.getTheLoai())) {
                    spnTheLoai.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(layout);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String ten = edtTen.getText().toString().trim();
            String loai = spnTheLoai.getSelectedItem().toString();
            String thoiLuong = edtThoiLuong.getText().toString().trim();
            String link = edtDuongDan.getText().toString().trim();

            if (ten.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên học liệu!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (hocLieuCanSua == null) {
                String ngayHomNay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                HocLieu moi = new HocLieu(
                        UUID.randomUUID().toString(), ten, linhVucHienTai, mucDoHienTai, loai,
                        ngayHomNay, thoiLuong.isEmpty() ? "10 trang" : thoiLuong,
                        5.0, link.isEmpty() ? "https://edutier.edu.vn" : link,
                        false, session.getUserId()
                );
                danhSachGoc.add(0, moi);
                Toast.makeText(this, "Đã thêm học liệu mới!", Toast.LENGTH_SHORT).show();
            } else {
                hocLieuCanSua.setTen(ten);
                hocLieuCanSua.setTheLoai(loai);
                hocLieuCanSua.setThoiLuong(thoiLuong);
                hocLieuCanSua.setDuongDan(link);
                Toast.makeText(this, "Đã cập nhật học liệu!", Toast.LENGTH_SHORT).show();
            }
            locVaSapXepDuLieu();
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void xacNhanXoaHocLieu(HocLieu hocLieu) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa \"" + hocLieu.getTen() + "\" không?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    danhSachGoc.remove(hocLieu);
                    locVaSapXepDuLieu();
                    Toast.makeText(this, "Đã xóa học liệu!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
