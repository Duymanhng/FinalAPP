package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.ThongBao;

import java.util.ArrayList;
import java.util.List;

public class ThongBaoActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvSoLuong;
    private TextView tvTrong;
    private final List<ThongBao> danhSach = new ArrayList<>();
    private ThongBaoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_bao);

        db = DatabaseHelper.getInstance(this);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        tvSoLuong = findViewById(R.id.tvSoLuongThongBao);
        tvTrong = findViewById(R.id.tvTrongThongBao);
        RecyclerView rv = findViewById(R.id.rvThongBao);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ThongBaoAdapter();
        rv.setAdapter(adapter);

        taiDuLieu();
        DongBoFirebase.dongBoThongBaoVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiDuLieu();
            }
        }));
    }

    private void taiDuLieu() {
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String email = prefs.getString("EMAIL", "");
        String vaiTro = prefs.getString("VAI_TRO", "SINH_VIEN");
        danhSach.clear();
        danhSach.addAll(db.layThongBaoChoNguoiDung(email, vaiTro));
        if (tvSoLuong != null) {
            tvSoLuong.setText(danhSach.size() + " thông báo");
        }
        if (tvTrong != null) {
            tvTrong.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);
        }
        adapter.notifyDataSetChanged();
    }

    private class ThongBaoAdapter extends RecyclerView.Adapter<ThongBaoAdapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            final TextView tvTieuDe;
            final TextView tvNoiDung;
            final TextView tvNguoiGui;
            final TextView tvThoiGian;

            VH(@NonNull View itemView) {
                super(itemView);
                tvTieuDe = itemView.findViewById(R.id.tvTieuDeThongBaoItem);
                tvNoiDung = itemView.findViewById(R.id.tvNoiDungThongBaoItem);
                tvNguoiGui = itemView.findViewById(R.id.tvNguoiGuiThongBaoItem);
                tvThoiGian = itemView.findViewById(R.id.tvThoiGianThongBaoItem);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(ThongBaoActivity.this).inflate(R.layout.item_thong_bao, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ThongBao tb = danhSach.get(position);
            h.tvTieuDe.setText(tb.getTieuDe() != null ? tb.getTieuDe() : "Thông báo");
            h.tvNoiDung.setText(tb.getNoiDung() != null ? tb.getNoiDung() : "");
            h.tvNguoiGui.setText(tb.getNguoiGui() != null && !tb.getNguoiGui().isEmpty() ? tb.getNguoiGui() : "Quản trị viên");
            h.tvThoiGian.setText(tb.getThoiGian() != null ? tb.getThoiGian() : "");
        }

        @Override
        public int getItemCount() {
            return danhSach.size();
        }
    }
}
