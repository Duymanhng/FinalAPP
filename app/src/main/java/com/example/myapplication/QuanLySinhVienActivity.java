package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QuanLySinhVienActivity extends AppCompatActivity {

    private static class SinhVienItem {
        final String hoTen;
        final String mssv;
        final String nganh;
        final String email;
        final String khoaHoc;
        final String sdt;
        final int tienDo;
        final boolean hoatDong;

        SinhVienItem(String hoTen, String mssv, String nganh, String email, String khoaHoc, String sdt, int tienDo, boolean hoatDong) {
            this.hoTen = hoTen;
            this.mssv = mssv;
            this.nganh = nganh;
            this.email = email;
            this.khoaHoc = khoaHoc;
            this.sdt = sdt;
            this.tienDo = tienDo;
            this.hoatDong = hoatDong;
        }
    }

    private final List<SinhVienItem> danhSachGoc = new ArrayList<>();
    private final List<SinhVienItem> danhSachHienThi = new ArrayList<>();

    private EditText edtTimKiem;
    private TextView tvTongSv;
    private TextView tvSvHoatDong;
    private TextView tvSvDaKhoa;
    private TextView tvLocNganh;
    private TextView tvLocTrangThai;
    private TextView tvChuThichSoLuong;
    private SinhVienAdapter adapter;

    private String nganhDangChon = "Tất cả";
    private String trangThaiDangChon = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qtv_quan_ly_sv);

        findViewById(R.id.nutquaylai).setOnClickListener(v -> finish());
        findViewById(R.id.nutthemsinhvien).setOnClickListener(v ->
                startActivity(new Intent(QuanLySinhVienActivity.this, ThemSuaSinhVienActivity.class))
        );

        tvTongSv = findViewById(R.id.tvTongSinhVien);
        tvSvHoatDong = findViewById(R.id.tvSvHoatDong);
        tvSvDaKhoa = findViewById(R.id.tvSvDaKhoa);
        edtTimKiem = findViewById(R.id.onhaptimkiemsv);
        tvLocNganh = findViewById(R.id.chulocnganh);
        tvLocTrangThai = findViewById(R.id.chuloctrangthai);
        tvChuThichSoLuong = findViewById(R.id.chuthichsoluongsv);

        khoiTaoDuLieuMau();

        ListView lvSinhVien = findViewById(R.id.danhsachsinhvien);
        adapter = new SinhVienAdapter();
        lvSinhVien.setAdapter(adapter);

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

        findViewById(R.id.nutlocnganh).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] options = {"Tất cả", "CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
            for (String item : options) {
                menu.getMenu().add(item);
            }
            menu.setOnMenuItemClickListener(item -> {
                nganhDangChon = item.getTitle().toString();
                tvLocNganh.setText("Ngành: " + nganhDangChon);
                apDungBoLoc();
                return true;
            });
            menu.show();
        });

        findViewById(R.id.nutloctrangthai).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] options = {"Tất cả", "Hoạt động", "Đã khóa"};
            for (String item : options) {
                menu.getMenu().add(item);
            }
            menu.setOnMenuItemClickListener(item -> {
                trangThaiDangChon = item.getTitle().toString();
                tvLocTrangThai.setText("Trạng thái: " + trangThaiDangChon);
                apDungBoLoc();
                return true;
            });
            menu.show();
        });

        apDungBoLoc();
    }

    private void khoiTaoDuLieuMau() {
        danhSachGoc.clear();
        danhSachGoc.add(new SinhVienItem("Nguyễn Nhật Minh", "22110045", "CNTT", "minh.nn@edutier.edu.vn", "K2022", "0901234567", 78, true));
        danhSachGoc.add(new SinhVienItem("Trần Thảo Vy", "22110112", "Kinh tế", "vy.tt@edutier.edu.vn", "K2022", "0902345678", 64, true));
        danhSachGoc.add(new SinhVienItem("Lê Hoàng Nam", "21110308", "Toán ứng dụng", "nam.lh@edutier.edu.vn", "K2021", "0903456789", 45, false));
        danhSachGoc.add(new SinhVienItem("Phạm Gia Hân", "23110089", "Ngoại ngữ", "han.pg@edutier.edu.vn", "K2023", "0904567890", 91, true));
    }

    private void apDungBoLoc() {
        String tuKhoa = edtTimKiem.getText().toString().trim().toLowerCase(Locale.ROOT);
        danhSachHienThi.clear();

        int hoatDongCount = 0;
        int daKhoaCount = 0;
        for (SinhVienItem sv : danhSachGoc) {
            if (sv.hoatDong) {
                hoatDongCount++;
            } else {
                daKhoaCount++;
            }

            boolean khopNganh = "Tất cả".equals(nganhDangChon) || sv.nganh.equalsIgnoreCase(nganhDangChon);
            boolean khopTrangThai = "Tất cả".equals(trangThaiDangChon)
                    || ("Hoạt động".equals(trangThaiDangChon) && sv.hoatDong)
                    || ("Đã khóa".equals(trangThaiDangChon) && !sv.hoatDong);
            boolean khopTuKhoa = tuKhoa.isEmpty()
                    || sv.hoTen.toLowerCase(Locale.ROOT).contains(tuKhoa)
                    || sv.mssv.toLowerCase(Locale.ROOT).contains(tuKhoa);

            if (khopNganh && khopTrangThai && khopTuKhoa) {
                danhSachHienThi.add(sv);
            }
        }

        tvTongSv.setText(String.valueOf(danhSachGoc.size()));
        tvSvHoatDong.setText(String.valueOf(hoatDongCount));
        tvSvDaKhoa.setText(String.valueOf(daKhoaCount));
        tvChuThichSoLuong.setText("Hiển thị " + danhSachHienThi.size() + " sinh viên");
        adapter.notifyDataSetChanged();
    }

    private class SinhVienAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return danhSachHienThi.size();
        }

        @Override
        public Object getItem(int position) {
            return danhSachHienThi.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(QuanLySinhVienActivity.this)
                        .inflate(R.layout.item_sinh_vien, parent, false);
            }

            SinhVienItem sv = danhSachHienThi.get(position);
            TextView tvChuCai = view.findViewById(R.id.tvChuCaiSv);
            TextView tvHoTen = view.findViewById(R.id.tvHoTenSv);
            TextView tvTrangThai = view.findViewById(R.id.tvTrangThaiSv);
            TextView tvThongTin = view.findViewById(R.id.tvThongTinSv);
            ProgressBar progress = view.findViewById(R.id.progressTienDoSv);
            TextView tvPhanTram = view.findViewById(R.id.tvPhanTramSv);

            tvChuCai.setText(sv.hoTen.substring(0, 1).toUpperCase(Locale.ROOT));
            tvHoTen.setText(sv.hoTen);
            tvThongTin.setText("MSSV: " + sv.mssv + " · " + sv.nganh + " · " + sv.khoaHoc);
            progress.setProgress(sv.tienDo);
            tvPhanTram.setText(sv.tienDo + "%");

            tvTrangThai.setText(sv.hoatDong ? "Hoạt động" : "Đã khóa");
            tvTrangThai.setTextColor(ContextCompat.getColor(
                    QuanLySinhVienActivity.this,
                    sv.hoatDong ? R.color.teal : R.color.rose
            ));

            view.findViewById(R.id.nutsuasv).setOnClickListener(v -> {
                Intent intent = new Intent(QuanLySinhVienActivity.this, ThemSuaSinhVienActivity.class);
                intent.putExtra("HO_TEN", sv.hoTen);
                intent.putExtra("MSSV", sv.mssv);
                intent.putExtra("NGANH", sv.nganh);
                intent.putExtra("EMAIL", sv.email);
                intent.putExtra("KHOA_HOC", sv.khoaHoc);
                intent.putExtra("SDT", sv.sdt);
                intent.putExtra("HOAT_DONG", sv.hoatDong);
                startActivity(intent);
            });

            view.findViewById(R.id.nutxoasv).setOnClickListener(v ->
                    new AlertDialog.Builder(QuanLySinhVienActivity.this)
                            .setTitle("Xóa sinh viên")
                            .setMessage("Bạn có chắc muốn xóa sinh viên \"" + sv.hoTen + "\"?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                danhSachGoc.remove(sv);
                                apDungBoLoc();
                                Toast.makeText(QuanLySinhVienActivity.this, "Đã xóa sinh viên", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Hủy", null)
                            .show()
            );

            return view;
        }
    }
}
