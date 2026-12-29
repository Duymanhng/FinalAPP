package com.example.myapplication;

import android.content.Intent;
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
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.DieuHuongManHinh;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QuanLySinhVienActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private final List<TaiKhoan> danhSachGoc = new ArrayList<>();
    private final List<TaiKhoan> danhSachHienThi = new ArrayList<>();

    private EditText edtTimKiem;
    private TextView tvTongNguoiDung;
    private TextView tvSinhVienCount;
    private TextView tvQuanTriCount;
    private TextView tvLocVaiTro;
    private TextView tvLocTrangThai;
    private TextView tvChuThichSoLuong;
    private NguoiDungAdapter adapter;

    private String vaiTroDangChon = "Tất cả";
    private String truongDangChon = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!DieuHuongManHinh.laQuanTriVienHopLe(this)) {
            DieuHuongManHinh.tuChoiTruyCapQuanTri(this);
            return;
        }
        setContentView(R.layout.qtv_quan_ly_sv);

        db = DatabaseHelper.getInstance(this);

        findViewById(R.id.nutquaylai).setOnClickListener(v -> finish());
        findViewById(R.id.nutthemsinhvien).setOnClickListener(v ->
                startActivity(new Intent(QuanLySinhVienActivity.this, ThemSuaSinhVienActivity.class))
        );

        tvTongNguoiDung = findViewById(R.id.tvTongSinhVien);
        tvSinhVienCount = findViewById(R.id.tvSvHoatDong);
        tvQuanTriCount = findViewById(R.id.tvSvDaKhoa);
        edtTimKiem = findViewById(R.id.onhaptimkiemsv);
        tvLocVaiTro = findViewById(R.id.chulocnganh);
        tvLocTrangThai = findViewById(R.id.chuloctrangthai);
        tvChuThichSoLuong = findViewById(R.id.chuthichsoluongsv);

        if (tvLocVaiTro != null) tvLocVaiTro.setText("Vai trò: Tất cả");
        if (tvLocTrangThai != null) tvLocTrangThai.setText("Trường: Tất cả");
        if (edtTimKiem != null) edtTimKiem.setHint("Tìm theo tên hoặc email người dùng...");

        RecyclerView rvNguoiDung = findViewById(R.id.danhsachsinhvien);
        rvNguoiDung.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NguoiDungAdapter();
        rvNguoiDung.setAdapter(adapter);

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
            String[] options = {"Tất cả", "Sinh viên", "Quản trị viên"};
            for (String item : options) {
                menu.getMenu().add(item);
            }
            menu.setOnMenuItemClickListener(item -> {
                vaiTroDangChon = item.getTitle().toString();
                if (tvLocVaiTro != null) tvLocVaiTro.setText("Vai trò: " + vaiTroDangChon);
                apDungBoLoc();
                return true;
            });
            menu.show();
        });

        findViewById(R.id.nutloctrangthai).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            List<String> dsTruong = new ArrayList<>();
            dsTruong.add("Tất cả");
            for (TaiKhoan tk : danhSachGoc) {
                String truong = tk.getTruong() != null ? tk.getTruong().trim() : "";
                if (!truong.isEmpty() && !dsTruong.contains(truong)) {
                    dsTruong.add(truong);
                }
            }
            for (String item : dsTruong) {
                menu.getMenu().add(item);
            }
            menu.setOnMenuItemClickListener(item -> {
                truongDangChon = item.getTitle().toString();
                if (tvLocTrangThai != null) tvLocTrangThai.setText("Trường: " + truongDangChon);
                apDungBoLoc();
                return true;
            });
            menu.show();
        });

        taiDuLieuVaDongBo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        taiDuLieuTuSql();
        apDungBoLoc();
    }

    private void taiDuLieuVaDongBo() {
        taiDuLieuTuSql();
        apDungBoLoc();
        DongBoFirebase.dongBoTatCaTaiKhoanVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiDuLieuTuSql();
                apDungBoLoc();
            }
        }));
    }

    private void taiDuLieuTuSql() {
        danhSachGoc.clear();
        danhSachGoc.addAll(db.layTatCaTaiKhoan());
    }

    private int tinhTienDoTrungBinh(String userId) {
        if (userId == null || userId.trim().isEmpty()) return 0;
        List<TienDoCaNhan> dsTd = db.layTienDoTheoUser(userId);
        if (dsTd.isEmpty()) return 0;
        int tong = 0;
        for (TienDoCaNhan td : dsTd) {
            tong += Math.max(0, Math.min(100, td.getPhanTramDoc()));
        }
        return Math.round((float) tong / dsTd.size());
    }

    private void apDungBoLoc() {
        String tuKhoa = edtTimKiem != null ? edtTimKiem.getText().toString().trim().toLowerCase(Locale.ROOT) : "";
        danhSachHienThi.clear();

        int soSv = 0;
        int soQt = 0;
        for (TaiKhoan tk : danhSachGoc) {
            boolean laAdmin = "QUAN_TRI".equalsIgnoreCase(tk.getVaiTro() != null ? tk.getVaiTro().trim() : "");
            if (laAdmin) {
                soQt++;
            } else {
                soSv++;
            }

            boolean khopVaiTro = "Tất cả".equals(vaiTroDangChon)
                    || ("Quản trị viên".equals(vaiTroDangChon) && laAdmin)
                    || ("Sinh viên".equals(vaiTroDangChon) && !laAdmin);

            String truong = tk.getTruong() != null ? tk.getTruong().trim() : "";
            boolean khopTruong = "Tất cả".equals(truongDangChon) || truong.equalsIgnoreCase(truongDangChon);

            String ten = tk.getHoTen() != null ? tk.getHoTen().toLowerCase(Locale.ROOT) : "";
            String em = tk.getEmail() != null ? tk.getEmail().toLowerCase(Locale.ROOT) : "";
            boolean khopTuKhoa = tuKhoa.isEmpty() || ten.contains(tuKhoa) || em.contains(tuKhoa);

            if (khopVaiTro && khopTruong && khopTuKhoa) {
                danhSachHienThi.add(tk);
            }
        }

        if (tvTongNguoiDung != null) tvTongNguoiDung.setText(String.valueOf(danhSachGoc.size()));
        if (tvSinhVienCount != null) tvSinhVienCount.setText(String.valueOf(soSv));
        if (tvQuanTriCount != null) tvQuanTriCount.setText(String.valueOf(soQt));
        if (tvChuThichSoLuong != null) {
            tvChuThichSoLuong.setText("Hiển thị " + danhSachHienThi.size() + " người dùng (từ Firebase)");
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private class NguoiDungAdapter extends RecyclerView.Adapter<NguoiDungAdapter.ViewHolder> {

        class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvChuCai;
            final TextView tvHoTen;
            final TextView tvTrangThai;
            final TextView tvThongTin;
            final ProgressBar progress;
            final TextView tvPhanTram;
            final View btnSua;
            final View btnXoa;

            ViewHolder(@NonNull View itemView) {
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
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(QuanLySinhVienActivity.this)
                    .inflate(R.layout.item_sinh_vien, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            TaiKhoan tk = danhSachHienThi.get(position);
            String ten = (tk.getHoTen() != null && !tk.getHoTen().trim().isEmpty())
                    ? tk.getHoTen().trim()
                    : (tk.getEmail() != null ? tk.getEmail().trim() : "Người dùng");
            String em = tk.getEmail() != null ? tk.getEmail().trim() : "";
            String lop = tk.getLop() != null ? tk.getLop().trim() : "";
            String truong = tk.getTruong() != null ? tk.getTruong().trim() : "";
            boolean laAdmin = "QUAN_TRI".equalsIgnoreCase(tk.getVaiTro() != null ? tk.getVaiTro().trim() : "");

            holder.tvChuCai.setText(ten.substring(0, 1).toUpperCase(Locale.ROOT));
            holder.tvHoTen.setText(ten);

            StringBuilder moTa = new StringBuilder();
            if (!em.isEmpty()) moTa.append(em);
            if (!lop.isEmpty()) {
                if (moTa.length() > 0) moTa.append(" · ");
                moTa.append(lop);
            }
            if (!truong.isEmpty()) {
                if (moTa.length() > 0) moTa.append(" · ");
                moTa.append(truong);
            }
            holder.tvThongTin.setText(moTa.length() > 0 ? moTa.toString() : "Chưa có thông tin bổ sung");

            int tienDo = tinhTienDoTrungBinh(tk.getId());
            holder.progress.setProgress(tienDo);
            holder.tvPhanTram.setText(tienDo + "%");

            holder.tvTrangThai.setText(laAdmin ? "Quản trị" : "Sinh viên");
            holder.tvTrangThai.setTextColor(ContextCompat.getColor(
                    QuanLySinhVienActivity.this,
                    laAdmin ? R.color.primary : R.color.teal
            ));

            holder.btnSua.setOnClickListener(v -> {
                Intent intent = new Intent(QuanLySinhVienActivity.this, ThemSuaSinhVienActivity.class);
                intent.putExtra("USER_ID", tk.getId());
                intent.putExtra("HO_TEN", ten);
                intent.putExtra("EMAIL", em);
                intent.putExtra("KHOA_HOC", lop);
                intent.putExtra("NGANH", truong);
                intent.putExtra("VAI_TRO", tk.getVaiTro());
                intent.putExtra("HOAT_DONG", true);
                startActivity(intent);
            });

            holder.btnXoa.setOnClickListener(v ->
                    new AlertDialog.Builder(QuanLySinhVienActivity.this)
                            .setTitle("Xóa người dùng")
                            .setMessage("Bạn có chắc muốn xóa tài khoản \"" + ten + "\" (" + em + ")?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                db.xoaTaiKhoan(tk.getId());
                                DongBoFirebase.xoaTaiKhoanTrenMay(QuanLySinhVienActivity.this, tk.getId());
                                danhSachGoc.remove(tk);
                                apDungBoLoc();
                                Toast.makeText(QuanLySinhVienActivity.this, "Đã xóa người dùng", Toast.LENGTH_SHORT).show();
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
