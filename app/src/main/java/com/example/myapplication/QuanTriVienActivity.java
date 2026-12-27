package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;

import java.util.ArrayList;
import java.util.List;

public class QuanTriVienActivity extends AppCompatActivity {

    private String vaiTro = "QUAN_TRI";
    private String email = "";
    private String hoTen = "";
    private DatabaseHelper db;
    private TextView tvSoHocLieu;
    private TextView tvSoNguoiDung;
    private TextView tvSoLuotTruyCap;
    private RecyclerView rvGanDay;
    private final List<HocLieu> dsGanDay = new ArrayList<>();
    private HocLieuGanDayAdapter ganDayAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quan_tri_vien);
        db = DatabaseHelper.getInstance(this);
        tvSoHocLieu = findViewById(R.id.sohoclieu);
        tvSoNguoiDung = findViewById(R.id.sosinhvien);
        tvSoLuotTruyCap = findViewById(R.id.soluotdoc);
        rvGanDay = findViewById(R.id.danhsachhoclieuganday);

        if (rvGanDay != null) {
            rvGanDay.setLayoutManager(new LinearLayoutManager(this));
            ganDayAdapter = new HocLieuGanDayAdapter();
            rvGanDay.setAdapter(ganDayAdapter);
        }

        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTro = extraVaiTro.trim();
        } else {
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            vaiTro = prefs.getString("VAI_TRO", "SINH_VIEN");
        }

        if (!"QUAN_TRI".equalsIgnoreCase(vaiTro)) {
            Toast.makeText(this, "Truy cập bị từ chối: Yêu cầu quyền Quản trị viên.", Toast.LENGTH_LONG).show();
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit().clear().apply();
            Intent intent = new Intent(QuanTriVienActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }
        String extraEmail = getIntent().getStringExtra("EMAIL");
        if (extraEmail != null) {
            email = extraEmail.trim();
        }
        String extraHoTen = getIntent().getStringExtra("HO_TEN");
        if (extraHoTen != null) {
            hoTen = extraHoTen.trim();
        }

        ImageButton btnDangXuat = findViewById(R.id.nutdangxuat);
        btnDangXuat.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit()
                    .remove("VAI_TRO")
                    .remove("EMAIL")
                    .remove("HO_TEN")
                    .remove("USER_ID")
                    .remove("KHOA_HOC")
                    .remove("CHUYEN_NGANH")
                    .apply();
            Intent intent = new Intent(QuanTriVienActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        ImageButton btnMoHocVien = findViewById(R.id.nutmohocvien);
        if (btnMoHocVien != null) {
            btnMoHocVien.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("MO_TU_ADMIN", true);
                startActivity(intent);
            });
        }

        findViewById(R.id.nutquanlyhoclieu).setOnClickListener(v -> moDanhSachHocLieuQuanTri());
        findViewById(R.id.nutxemtatca).setOnClickListener(v -> moDanhSachHocLieuQuanTri());

        findViewById(R.id.nutthemhoclieu).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, ThemSuaHocLieuActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutquanlysinhvien).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, QuanLySinhVienActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutguithongbao).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, GuiThongBaoActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        View btnXemGiaoDienUser = findViewById(R.id.nutxemgiaodienuser);
        if (btnXemGiaoDienUser != null) {
            btnXemGiaoDienUser.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("CHE_DO_XEM_USER", true);
                startActivity(intent);
            });
        }

        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    private void dongBoSoLieuTuFirebase() {
        DongBoFirebase.dongBoDuLieuQuanTriVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                capNhatSoLieu();
            }
        }));
    }

    private void capNhatSoLieu() {
        if (db == null) return;
        List<HocLieu> tatCaHocLieu = db.layTatCaHocLieu();
        if (tvSoHocLieu != null) {
            tvSoHocLieu.setText(String.valueOf(tatCaHocLieu.size()));
        }
        if (tvSoNguoiDung != null) {
            tvSoNguoiDung.setText(String.valueOf(db.layTatCaTaiKhoan().size()));
        }
        if (tvSoLuotTruyCap != null) {
            tvSoLuotTruyCap.setText(String.valueOf(db.demTongLuotDoc()));
        }
        dsGanDay.clear();
        int gioiHan = Math.min(5, tatCaHocLieu.size());
        for (int i = 0; i < gioiHan; i++) {
            dsGanDay.add(tatCaHocLieu.get(i));
        }
        if (ganDayAdapter != null) {
            ganDayAdapter.notifyDataSetChanged();
        }
    }

    private void moDanhSachHocLieuQuanTri() {
        Intent intent = new Intent(QuanTriVienActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        startActivity(intent);
    }

    private class HocLieuGanDayAdapter extends RecyclerView.Adapter<HocLieuGanDayAdapter.ViewHolder> {

        class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvTieuDe;
            final TextView tvThongTin;
            final ImageButton btnSua;
            final ImageButton btnXoa;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTieuDe = itemView.findViewById(R.id.tieudehoclieu);
                tvThongTin = itemView.findViewById(R.id.thongtinhoclieu);
                btnSua = itemView.findViewById(R.id.nutsuahoclieu);
                btnXoa = itemView.findViewById(R.id.nutxoahoclieu);
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(QuanTriVienActivity.this)
                    .inflate(R.layout.item_hoc_lieu_admin, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            HocLieu hl = dsGanDay.get(position);
            holder.tvTieuDe.setText(hl.getTieuDe() != null ? hl.getTieuDe() : "");
            String quyen = hl.getCongKhai() == 0 ? "Riêng tư" : "Công khai";
            holder.tvThongTin.setText(
                    (hl.getLinhVuc() != null ? hl.getLinhVuc() : "") + " · "
                            + (hl.getMucDo() != null ? hl.getMucDo() : "") + " · "
                            + (hl.getTheLoai() != null ? hl.getTheLoai() : "") + " · " + quyen
            );

            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, ChiTietHocLieuActivity.class);
                intent.putExtra(DieuHuongManHinh.EXTRA_VAI_TRO, vaiTro);
                intent.putExtra(DieuHuongManHinh.EXTRA_EMAIL, email);
                intent.putExtra(DieuHuongManHinh.EXTRA_HO_TEN, hoTen);
                intent.putExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, hl);
                startActivity(intent);
            });

            holder.btnSua.setOnClickListener(v ->
                    DieuHuongManHinh.moThemSuaHocLieu(QuanTriVienActivity.this, hl)
            );

            holder.btnXoa.setOnClickListener(v ->
                    new AlertDialog.Builder(QuanTriVienActivity.this)
                            .setTitle("Xóa học liệu")
                            .setMessage("Bạn có chắc muốn xóa \"" + hl.getTieuDe() + "\"?")
                            .setPositiveButton("Xóa", (d, w) -> {
                                db.xoaHocLieu(hl.getId());
                                DongBoFirebase.xoaHocLieuTrenMay(QuanTriVienActivity.this, hl.getId());
                                capNhatSoLieu();
                                Toast.makeText(QuanTriVienActivity.this, "Đã xóa học liệu", Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton("Hủy", null)
                            .show()
            );
        }

        @Override
        public int getItemCount() {
            return dsGanDay.size();
        }
    }
}
