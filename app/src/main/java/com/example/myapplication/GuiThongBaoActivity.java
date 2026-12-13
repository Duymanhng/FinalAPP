package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.ThongBao;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GuiThongBaoActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private final List<ThongBao> danhSachDaGui = new ArrayList<>();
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

    private String loaiDangChon = "Học liệu mới";
    private String doiTuongDangChon = "Tất cả sinh viên";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        db = DatabaseHelper.getInstance(this);
        taiThongBaoTuSql();
        adapter = new ThongBaoAdapter();
        rvDaGui.setAdapter(adapter);
        DongBoFirebase.dongBoThongBaoVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiThongBaoTuSql();
                adapter.notifyDataSetChanged();
            }
        }));

        tabSoan.setOnClickListener(v -> chuyenTab(true));
        tabDaGui.setOnClickListener(v -> chuyenTab(false));

        findViewById(R.id.chipTatCaSv).setOnClickListener(v -> {
            doiTuongDangChon = "Tất cả sinh viên";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });
        findViewById(R.id.chipTheoNganh).setOnClickListener(v -> {
            doiTuongDangChon = "Theo ngành CNTT";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });
        findViewById(R.id.chipCaNhan).setOnClickListener(v -> {
            doiTuongDangChon = "Sinh viên cụ thể";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });

        findViewById(R.id.chipLoaiHocLieu).setOnClickListener(v -> capNhatLoai("Học liệu mới"));
        findViewById(R.id.chipLoaiNhacLich).setOnClickListener(v -> capNhatLoai("Nhắc lịch học"));
        findViewById(R.id.chipLoaiHeThong).setOnClickListener(v -> capNhatLoai("Hệ thống"));

        findViewById(R.id.btnChonHocLieuDinhKem).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] options = {"Không đính kèm", "Lập trình hướng đối tượng với Java", "Giải tích 2 – Tích phân bội"};
            for (String item : options) {
                menu.getMenu().add(item);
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
            Toast.makeText(this, "Đã làm mới biểu mẫu", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.nutGuiThongBao).setOnClickListener(v -> {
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
            String thoiGian = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
            String nguoiGui = getSharedPreferences("USER_PREFS", MODE_PRIVATE).getString("HO_TEN", "Quản trị viên");
            ThongBao tb = new ThongBao("TB" + System.currentTimeMillis(), tieuDe, noiDung, nguoiGui, thoiGian);
            db.luuThongBao(tb);
            DongBoFirebase.dayThongBaoLenMay(this, tb);
            taiThongBaoTuSql();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Đã gửi thông báo thành công", Toast.LENGTH_SHORT).show();
            chuyenTab(false);
        });
    }

    private void capNhatLoai(String loai) {
        loaiDangChon = loai;
        badgeLoaiXemTruoc.setText(loai);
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
    }

    private class ThongBaoAdapter extends RecyclerView.Adapter<ThongBaoAdapter.ThongBaoViewHolder> {

        class ThongBaoViewHolder extends RecyclerView.ViewHolder {
            final TextView tvLoai;
            final TextView tvThoiGian;
            final TextView tvTieuDe;
            final TextView tvNoiDung;
            final TextView tvHocLieuKem;
            final TextView tvDoiTuongNhan;

            ThongBaoViewHolder(@NonNull View itemView) {
                super(itemView);
                tvLoai = itemView.findViewById(R.id.tvLoaiThongBao);
                tvThoiGian = itemView.findViewById(R.id.tvThoiGianGui);
                tvTieuDe = itemView.findViewById(R.id.tvTieuDeThongBao);
                tvNoiDung = itemView.findViewById(R.id.tvNoiDungThongBao);
                tvHocLieuKem = itemView.findViewById(R.id.tvHocLieuKemTheo);
                tvDoiTuongNhan = itemView.findViewById(R.id.tvDoiTuongNhan);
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
            holder.tvLoai.setText(loaiDangChon);
            holder.tvThoiGian.setText(item.getThoiGian() != null ? item.getThoiGian() : "");
            holder.tvTieuDe.setText(item.getTieuDe() != null ? item.getTieuDe() : "");
            holder.tvNoiDung.setText(item.getNoiDung() != null ? item.getNoiDung() : "");
            holder.tvHocLieuKem.setText("Người gửi: " + (item.getNguoiGui() != null ? item.getNguoiGui() : "Quản trị viên"));
            holder.tvDoiTuongNhan.setText("Gửi đến: " + doiTuongDangChon);
        }

        @Override
        public int getItemCount() {
            return danhSachDaGui.size();
        }
    }
}
