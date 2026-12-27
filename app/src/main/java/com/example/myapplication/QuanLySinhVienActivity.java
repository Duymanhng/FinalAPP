package com.example.myapplication;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class QuanLySinhVienActivity extends AppCompatActivity {

    private static class SinhVienItem {
        final String id;
        final String hoTen;
        final String mssv;
        final String nganh;
        final String email;
        final String khoaHoc;
        final String sdt;
        final int tienDo;
        final boolean hoatDong;

        SinhVienItem(String id, String hoTen, String mssv, String nganh, String email, String khoaHoc, String sdt, int tienDo, boolean hoatDong) {
            this.id = id;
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

    private DatabaseHelper db;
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

        db = DatabaseHelper.getInstance(this);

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

        RecyclerView rvSinhVien = findViewById(R.id.danhsachsinhvien);
        rvSinhVien.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SinhVienAdapter();
        rvSinhVien.setAdapter(adapter);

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
            Set<String> options = new LinkedHashSet<>();
            options.add("Tất cả");
            options.add("CNTT");
            options.add("Toán ứng dụng");
            options.add("Ngoại ngữ");
            options.add("Kinh tế");
            for (SinhVienItem sv : danhSachGoc) {
                if (sv.nganh != null && !sv.nganh.trim().isEmpty()) {
                    options.add(sv.nganh.trim());
                }
            }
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

        napDanhSachTuCSDL();
        dongBoDuLieuTuFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        napDanhSachTuCSDL();
        dongBoDuLieuTuFirebase();
    }

    private void dongBoDuLieuTuFirebase() {
        DongBoFirebase.dongBoDuLieuQuanTriVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                napDanhSachTuCSDL();
            }
        }));
    }

    private void napDanhSachTuCSDL() {
        if (db == null) return;
        List<TaiKhoan> dsTaiKhoan = db.layTatCaTaiKhoanSinhVien();
        danhSachGoc.clear();
        for (TaiKhoan tk : dsTaiKhoan) {
            String id = nonEmpty(tk.getId(), "");
            String email = nonEmpty(tk.getEmail(), "");
            String hoTen = nonEmpty(tk.getHoTen(), nonEmpty(email, "Sinh viên"));
            String nganh = nonEmpty(tk.getTruong(), "Chưa cập nhật");
            String khoaHoc = nonEmpty(tk.getLop(), "Chưa cập nhật");
            int tienDo = db.tinhTienDoTrungBinhTheoUser(id);
            boolean hoatDong = tk.getDaXoa() == 0;
            danhSachGoc.add(new SinhVienItem(id, hoTen, id, nganh, email, khoaHoc, "", tienDo, hoatDong));
        }
        apDungBoLoc();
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

            boolean khopNganh = "Tất cả".equals(nganhDangChon)
                    || sv.nganh.equalsIgnoreCase(nganhDangChon);
            boolean khopTrangThai = "Tất cả".equals(trangThaiDangChon)
                    || ("Hoạt động".equals(trangThaiDangChon) && sv.hoatDong)
                    || ("Đã khóa".equals(trangThaiDangChon) && !sv.hoatDong);
            boolean khopTuKhoa = tuKhoa.isEmpty()
                    || sv.hoTen.toLowerCase(Locale.ROOT).contains(tuKhoa)
                    || sv.mssv.toLowerCase(Locale.ROOT).contains(tuKhoa)
                    || sv.email.toLowerCase(Locale.ROOT).contains(tuKhoa)
                    || sv.nganh.toLowerCase(Locale.ROOT).contains(tuKhoa);

            if (khopNganh && khopTrangThai && khopTuKhoa) {
                danhSachHienThi.add(sv);
            }
        }

        tvTongSv.setText(String.valueOf(danhSachGoc.size()));
        tvSvHoatDong.setText(String.valueOf(hoatDongCount));
        tvSvDaKhoa.setText(String.valueOf(daKhoaCount));
        tvChuThichSoLuong.setText("Hiển thị " + danhSachHienThi.size() + "/" + danhSachGoc.size() + " sinh viên");
        adapter.notifyDataSetChanged();
    }

    private static String nonEmpty(String value, String fallback) {
        if (value == null) return fallback;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private class SinhVienAdapter extends RecyclerView.Adapter<SinhVienAdapter.SinhVienViewHolder> {

        class SinhVienViewHolder extends RecyclerView.ViewHolder {
            final TextView tvChuCai;
            final TextView tvHoTen;
            final TextView tvTrangThai;
            final TextView tvThongTin;
            final ProgressBar progress;
            final TextView tvPhanTram;
            final View btnSua;
            final View btnXoa;

            SinhVienViewHolder(@NonNull View itemView) {
                super(itemView);
                tvChuCai = itemView.findViewById(R.id.tvChuCaiSv);
                tvHoTen = itemView.findViewById(R.id.tvHoTenSv);
                tvTrangThai = itemView.findViewById(R.id.tvTrangThaiSv);
                tvThongTin = itemView.findViewById(R.id.tvThongTinSv);
                progress = itemView.findViewById(R.id.progressTienDoSv);
                tvPhanTram = itemView.findViewById(R.id.tvPhanTramSv);
                btnSua = itemView.findViewById(R.id.nutsuasv);
                btnXoa = itemView.findViewById(R.id.nutxoasv);
            }
        }

        @NonNull
        @Override
        public SinhVienViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(QuanLySinhVienActivity.this)
                    .inflate(R.layout.item_sinh_vien, parent, false);
            return new SinhVienViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull SinhVienViewHolder holder, int position) {
            SinhVienItem sv = danhSachHienThi.get(position);
            String chuCai = sv.hoTen.isEmpty() ? "S" : sv.hoTen.substring(0, 1).toUpperCase(Locale.ROOT);
            holder.tvChuCai.setText(chuCai);
            holder.tvHoTen.setText(sv.hoTen);

            StringBuilder thongTin = new StringBuilder();
            if (!sv.email.isEmpty()) {
                thongTin.append(sv.email);
            } else if (!sv.mssv.isEmpty()) {
                thongTin.append(sv.mssv);
            }
            if (!sv.nganh.isEmpty()) {
                if (thongTin.length() > 0) thongTin.append(" · ");
                thongTin.append(sv.nganh);
            }
            if (!sv.khoaHoc.isEmpty()) {
                if (thongTin.length() > 0) thongTin.append(" · ");
                thongTin.append(sv.khoaHoc);
            }
            holder.tvThongTin.setText(thongTin.toString());

            holder.progress.setProgress(sv.tienDo);
            holder.tvPhanTram.setText(sv.tienDo + "%");

            holder.tvTrangThai.setText(sv.hoatDong ? "Hoạt động" : "Đã khóa");
            holder.tvTrangThai.setTextColor(ContextCompat.getColor(
                    QuanLySinhVienActivity.this,
                    sv.hoatDong ? R.color.teal : R.color.rose
            ));
            holder.tvTrangThai.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(
                    QuanLySinhVienActivity.this,
                    sv.hoatDong ? R.color.teal_soft : R.color.rose_soft
            )));

            holder.btnSua.setOnClickListener(v -> {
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

            holder.btnXoa.setOnClickListener(v ->
                    new AlertDialog.Builder(QuanLySinhVienActivity.this)
                            .setTitle("Xóa sinh viên")
                            .setMessage("Bạn có chắc muốn xóa sinh viên \"" + sv.hoTen + "\"?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                TaiKhoan tk = db.layTaiKhoanTheoId(sv.id);
                                db.xoaTaiKhoan(sv.id);
                                if (tk != null) {
                                    tk.setDaXoa(1);
                                    tk.setCapNhatLuc(System.currentTimeMillis());
                                    DongBoFirebase.dayTaiKhoanLenMay(QuanLySinhVienActivity.this, tk);
                                }
                                danhSachGoc.remove(sv);
                                apDungBoLoc();
                                Toast.makeText(QuanLySinhVienActivity.this, "Đã xóa sinh viên", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Hủy", null)
                            .show()
            );
        }

        @Override
        public int getItemCount() {
            return danhSachHienThi.size();
        }
    }
}
