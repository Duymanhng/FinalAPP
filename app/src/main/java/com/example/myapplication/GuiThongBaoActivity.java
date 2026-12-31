package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;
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
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.model.ThongBao;
import com.example.myapplication.util.DieuHuongManHinh;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GuiThongBaoActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private final List<ThongBao> danhSachDaGui = new ArrayList<>();
    private final List<TaiKhoan> danhSachNguoiDung = new ArrayList<>();
    private final List<String> danhSachEmailDaChon = new ArrayList<>();
    private ThongBaoAdapter adapter;

    private TextView tabSoan;
    private TextView tabDaGui;
    private View khungSoan;
    private View khungNutDuoi;
    private RecyclerView rvDaGui;

    private EditText edtTieuDe;
    private EditText edtNoiDung;
    private TextView tvTieuDeXemTruoc;
    private TextView tvNoiDungXemTruoc;
    private TextView badgeLoaiXemTruoc;
    private TextView tvHocLieuDinhKem;
    private TextView tvDoiTuongChiTiet;
    private View btnChonDoiTuongChiTiet;
    private TextView tvUocTinhNguoiNhan;
    private TextView chipTatCa;
    private TextView chipSinhVien;
    private TextView chipCaNhan;
    private TextView chipLoaiHocLieu;
    private TextView chipLoaiNhacLich;
    private TextView chipLoaiHeThong;

    private String loaiDangChon = "Học liệu mới";
    private String doiTuongDangChon = "Tất cả người dùng";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!DieuHuongManHinh.laQuanTriVienHopLe(this)) {
            DieuHuongManHinh.tuChoiTruyCapQuanTri(this);
            return;
        }
        setContentView(R.layout.qtv_gui_thong_bao);

        findViewById(R.id.nutquaylai).setOnClickListener(v -> finish());

        tabSoan = findViewById(R.id.tabSoanThongBao);
        tabDaGui = findViewById(R.id.tabDaGui);
        khungSoan = findViewById(R.id.khungSoanThongBao);
        khungNutDuoi = findViewById(R.id.khungnutduoi);
        rvDaGui = findViewById(R.id.danhsachThongBaoDaGui);
        rvDaGui.setLayoutManager(new LinearLayoutManager(this));

        edtTieuDe = findViewById(R.id.edtTieuDeThongBao);
        edtNoiDung = findViewById(R.id.edtNoiDungThongBao);
        tvTieuDeXemTruoc = findViewById(R.id.tvTieuDeXemTruoc);
        tvNoiDungXemTruoc = findViewById(R.id.tvNoiDungXemTruoc);
        badgeLoaiXemTruoc = findViewById(R.id.badgeLoaiXemTruoc);
        tvHocLieuDinhKem = findViewById(R.id.tvHocLieuDinhKem);
        tvDoiTuongChiTiet = findViewById(R.id.tvDoiTuongChiTiet);
        btnChonDoiTuongChiTiet = findViewById(R.id.btnChonDoiTuongChiTiet);
        tvUocTinhNguoiNhan = findViewById(R.id.tvUocTinhNguoiNhan);
        chipTatCa = findViewById(R.id.chipTatCaSv);
        chipSinhVien = findViewById(R.id.chipTheoNganh);
        chipCaNhan = findViewById(R.id.chipCaNhan);
        chipLoaiHocLieu = findViewById(R.id.chipLoaiHocLieu);
        chipLoaiNhacLich = findViewById(R.id.chipLoaiNhacLich);
        chipLoaiHeThong = findViewById(R.id.chipLoaiHeThong);

        db = DatabaseHelper.getInstance(this);
        taiThongBaoTuSql();
        taiNguoiDungTuSql();
        adapter = new ThongBaoAdapter();
        rvDaGui.setAdapter(adapter);
        capNhatUocTinhNguoiNhan();

        DongBoFirebase.dongBoThongBaoVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiThongBaoTuSql();
                adapter.notifyDataSetChanged();
            }
        }));
        DongBoFirebase.dongBoTatCaTaiKhoanVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiNguoiDungTuSql();
                capNhatUocTinhNguoiNhan();
            }
        }));

        tabSoan.setOnClickListener(v -> chuyenTab(true));
        tabDaGui.setOnClickListener(v -> chuyenTab(false));

        chipTatCa.setOnClickListener(v -> chonDoiTuong("Tất cả người dùng"));
        chipSinhVien.setOnClickListener(v -> chonDoiTuong("Sinh viên"));
        chipCaNhan.setOnClickListener(v -> {
            chonDoiTuong("Người dùng cụ thể");
            hienHopThoaiChonEmail();
        });

        if (btnChonDoiTuongChiTiet != null) {
            btnChonDoiTuongChiTiet.setOnClickListener(v -> hienHopThoaiChonEmail());
        }

        chipLoaiHocLieu.setOnClickListener(v -> capNhatLoai("Học liệu mới"));
        chipLoaiNhacLich.setOnClickListener(v -> capNhatLoai("Nhắc lịch học"));
        chipLoaiHeThong.setOnClickListener(v -> capNhatLoai("Hệ thống"));
        capNhatLoai("Học liệu mới");

        findViewById(R.id.btnChonHocLieuDinhKem).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            menu.getMenu().add("Không đính kèm");
            for (HocLieu hl : db.layTatCaHocLieu()) {
                if (hl.getTieuDe() != null && !hl.getTieuDe().trim().isEmpty()) {
                    menu.getMenu().add(hl.getTieuDe().trim());
                }
            }
            menu.setOnMenuItemClickListener(item -> {
                tvHocLieuDinhKem.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String tieuDe = edtTieuDe.getText().toString().trim();
                String noiDung = edtNoiDung.getText().toString().trim();
                tvTieuDeXemTruoc.setText(tieuDe.isEmpty() ? "Tiêu đề thông báo" : tieuDe);
                tvNoiDungXemTruoc.setText(noiDung.isEmpty() ? "Nội dung xem trước sẽ hiển thị tại đây..." : noiDung);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        };
        edtTieuDe.addTextChangedListener(previewWatcher);
        edtNoiDung.addTextChangedListener(previewWatcher);

        findViewById(R.id.nutLamMoi).setOnClickListener(v -> {
            edtTieuDe.setText("");
            edtNoiDung.setText("");
            danhSachEmailDaChon.clear();
            chonDoiTuong("Tất cả người dùng");
            capNhatLoai("Học liệu mới");
            Toast.makeText(this, "Đã làm mới biểu mẫu", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.nutGuiThongBao).setOnClickListener(v -> xuLyGuiThongBao());
    }

    private void chonDoiTuong(String doiTuong) {
        doiTuongDangChon = doiTuong;
        datTrangThaiChip(chipTatCa, "Tất cả người dùng".equals(doiTuong));
        datTrangThaiChip(chipSinhVien, "Sinh viên".equals(doiTuong));
        datTrangThaiChip(chipCaNhan, "Người dùng cụ thể".equals(doiTuong));

        boolean laCaNhan = "Người dùng cụ thể".equals(doiTuong);
        if (btnChonDoiTuongChiTiet != null) {
            btnChonDoiTuongChiTiet.setVisibility(laCaNhan ? View.VISIBLE : View.GONE);
        }
        if (tvDoiTuongChiTiet != null) {
            if (laCaNhan) {
                tvDoiTuongChiTiet.setText(danhSachEmailDaChon.isEmpty()
                        ? "Chạm để chọn email người dùng từ Firebase"
                        : TextUtils.join(", ", danhSachEmailDaChon));
            } else {
                tvDoiTuongChiTiet.setText(doiTuong);
            }
        }
        capNhatUocTinhNguoiNhan();
    }

    private void datTrangThaiChip(TextView chip, boolean active) {
        if (chip == null) return;
        chip.setBackgroundResource(active ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        chip.setTextColor(ContextCompat.getColor(this, active ? R.color.primary : R.color.text_body));
    }

    private void taiNguoiDungTuSql() {
        danhSachNguoiDung.clear();
        for (TaiKhoan tk : db.layTatCaTaiKhoan()) {
            String em = tk.getEmail() != null ? tk.getEmail().trim() : "";
            if (!em.isEmpty() && Patterns.EMAIL_ADDRESS.matcher(em).matches()) {
                danhSachNguoiDung.add(tk);
            }
        }
    }

    private List<String> layDanhSachEmailNguoiNhan() {
        List<String> ketQua = new ArrayList<>();
        if ("Người dùng cụ thể".equals(doiTuongDangChon)) {
            ketQua.addAll(danhSachEmailDaChon);
            return ketQua;
        }
        for (TaiKhoan tk : danhSachNguoiDung) {
            String em = tk.getEmail() != null ? tk.getEmail().trim() : "";
            if (em.isEmpty()) continue;
            if ("Sinh viên".equals(doiTuongDangChon)) {
                boolean laAdmin = DieuHuongManHinh.laVaiTroQuanTri(tk.getVaiTro());
                if (laAdmin) continue;
            }
            if (!ketQua.contains(em)) {
                ketQua.add(em);
            }
        }
        return ketQua;
    }

    private void capNhatUocTinhNguoiNhan() {
        if (tvUocTinhNguoiNhan == null) return;
        int soEmail = layDanhSachEmailNguoiNhan().size();
        tvUocTinhNguoiNhan.setText("Người nhận dự kiến: " + doiTuongDangChon + " (" + soEmail + " email từ Firebase)");
    }

    private void hienHopThoaiChonEmail() {
        if (danhSachNguoiDung.isEmpty()) {
            Toast.makeText(this, "Chưa có tài khoản email nào trên Firebase", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] nhan = new String[danhSachNguoiDung.size()];
        boolean[] daChon = new boolean[danhSachNguoiDung.size()];
        for (int i = 0; i < danhSachNguoiDung.size(); i++) {
            TaiKhoan tk = danhSachNguoiDung.get(i);
            String ten = tk.getHoTen() != null && !tk.getHoTen().trim().isEmpty() ? tk.getHoTen().trim() : "Người dùng";
            String em = tk.getEmail() != null ? tk.getEmail().trim() : "";
            nhan[i] = ten + " (" + em + ")";
            daChon[i] = danhSachEmailDaChon.contains(em);
        }

        new AlertDialog.Builder(this)
                .setTitle("Chọn email người dùng (Firebase)")
                .setMultiChoiceItems(nhan, daChon, (dialog, which, isChecked) -> daChon[which] = isChecked)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    danhSachEmailDaChon.clear();
                    for (int i = 0; i < daChon.length; i++) {
                        if (daChon[i]) {
                            String em = danhSachNguoiDung.get(i).getEmail().trim();
                            if (!danhSachEmailDaChon.contains(em)) {
                                danhSachEmailDaChon.add(em);
                            }
                        }
                    }
                    chonDoiTuong("Người dùng cụ thể");
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void xuLyGuiThongBao() {
        String tieuDe = edtTieuDe.getText().toString().trim();
        String noiDung = edtNoiDung.getText().toString().trim();
        if (tieuDe.isEmpty()) {
            edtTieuDe.setError("Vui lòng nhập tiêu đề");
            edtTieuDe.requestFocus();
            return;
        }
        if (noiDung.isEmpty()) {
            edtNoiDung.setError("Vui lòng nhập nội dung");
            edtNoiDung.requestFocus();
            return;
        }
        List<String> dsEmail = layDanhSachEmailNguoiNhan();
        if ("Người dùng cụ thể".equals(doiTuongDangChon) && dsEmail.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất 1 email người dùng", Toast.LENGTH_SHORT).show();
            hienHopThoaiChonEmail();
            return;
        }

        String thoiGian = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String nguoiGui = getSharedPreferences("USER_PREFS", MODE_PRIVATE).getString("HO_TEN", "Quản trị viên");
        String dinhKem = tvHocLieuDinhKem != null ? tvHocLieuDinhKem.getText().toString().trim() : "";
        String noiDungDayDu = (!dinhKem.isEmpty() && !"Không đính kèm".equalsIgnoreCase(dinhKem) && !"Chọn học liệu đính kèm".equalsIgnoreCase(dinhKem))
                ? noiDung + "\n\nHọc liệu đính kèm: " + dinhKem
                : noiDung;

        ThongBao tb = new ThongBao("TB" + System.currentTimeMillis(), tieuDe, noiDungDayDu, nguoiGui, thoiGian);
        tb.setDoiTuongNhan(doiTuongDangChon);
        tb.setEmailNhan(TextUtils.join(", ", dsEmail));
        tb.setLoaiThongBao(loaiDangChon);
        db.luuThongBao(tb);
        DongBoFirebase.dayThongBaoLenMay(this, tb);
        taiThongBaoTuSql();
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Đã gửi thông báo thành công", Toast.LENGTH_SHORT).show();
        chuyenTab(false);
    }

    private void capNhatLoai(String loai) {
        loaiDangChon = loai;
        if (badgeLoaiXemTruoc != null) {
            badgeLoaiXemTruoc.setText(loai);
        }
        datTrangThaiChip(chipLoaiHocLieu, "Học liệu mới".equals(loai));
        datTrangThaiChip(chipLoaiNhacLich, "Nhắc lịch học".equals(loai));
        datTrangThaiChip(chipLoaiHeThong, "Hệ thống".equals(loai));
    }

    private void chuyenTab(boolean soanThongBao) {
        khungSoan.setVisibility(soanThongBao ? View.VISIBLE : View.GONE);
        khungNutDuoi.setVisibility(soanThongBao ? View.VISIBLE : View.GONE);
        rvDaGui.setVisibility(soanThongBao ? View.GONE : View.VISIBLE);

        tabSoan.setBackgroundResource(soanThongBao ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        tabSoan.setTextColor(ContextCompat.getColor(this, soanThongBao ? R.color.primary : R.color.text_secondary));

        tabDaGui.setBackgroundResource(!soanThongBao ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        tabDaGui.setTextColor(ContextCompat.getColor(this, !soanThongBao ? R.color.primary : R.color.text_secondary));
    }

    private void taiThongBaoTuSql() {
        danhSachDaGui.clear();
        danhSachDaGui.addAll(db.layTatCaThongBao());
        if (tabDaGui != null) {
            tabDaGui.setText("Đã gửi (" + danhSachDaGui.size() + ")");
        }
    }

    private class ThongBaoAdapter extends RecyclerView.Adapter<ThongBaoAdapter.ThongBaoViewHolder> {

        class ThongBaoViewHolder extends RecyclerView.ViewHolder {
            final TextView tvLoai;
            final TextView tvThoiGian;
            final TextView tvTieuDe;
            final TextView tvNoiDung;
            final TextView tvHocLieuKem;
            final TextView tvDoiTuongNhan;
            final TextView tvDaXem;

            ThongBaoViewHolder(@NonNull View itemView) {
                super(itemView);
                tvLoai = itemView.findViewById(R.id.tvLoaiThongBao);
                tvThoiGian = itemView.findViewById(R.id.tvThoiGianGui);
                tvTieuDe = itemView.findViewById(R.id.tvTieuDeThongBao);
                tvNoiDung = itemView.findViewById(R.id.tvNoiDungThongBao);
                tvHocLieuKem = itemView.findViewById(R.id.tvHocLieuKemTheo);
                tvDoiTuongNhan = itemView.findViewById(R.id.tvDoiTuongNhan);
                tvDaXem = itemView.findViewById(R.id.tvDaXem);
            }
        }

        @NonNull
        @Override
        public ThongBaoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(GuiThongBaoActivity.this)
                    .inflate(R.layout.item_thong_bao_da_gui, parent, false);
            return new ThongBaoViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ThongBaoViewHolder holder, int position) {
            ThongBao item = danhSachDaGui.get(position);
            String loaiHienThi = item.getLoaiThongBao() != null && !item.getLoaiThongBao().trim().isEmpty()
                    ? item.getLoaiThongBao().trim()
                    : "Học liệu mới";
            holder.tvLoai.setText(loaiHienThi);
            holder.tvThoiGian.setText(item.getThoiGian() != null ? item.getThoiGian() : "");
            holder.tvTieuDe.setText(item.getTieuDe() != null ? item.getTieuDe() : "");
            holder.tvNoiDung.setText(item.getNoiDung() != null ? item.getNoiDung() : "");
            holder.tvHocLieuKem.setText("Người gửi: " + (item.getNguoiGui() != null ? item.getNguoiGui() : "Quản trị viên"));
            String dich = item.getDoiTuongNhan() != null && !item.getDoiTuongNhan().trim().isEmpty()
                    ? item.getDoiTuongNhan().trim()
                    : doiTuongDangChon;
            String emNhan = item.getEmailNhan() != null && !item.getEmailNhan().trim().isEmpty()
                    ? " (" + item.getEmailNhan().trim() + ")"
                    : "";
            holder.tvDoiTuongNhan.setText("Gửi đến: " + dich + emNhan);
            holder.tvDaXem.setText("Đã gửi");
        }

        @Override
        public int getItemCount() {
            return danhSachDaGui.size();
        }
    }
}
