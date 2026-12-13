package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.LichDoc;

import java.util.ArrayList;
import java.util.List;

public class LichDocActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String userId;
    private TextView tvSoBuoiDoc;
    private RecyclerView rvLichDoc;
    private final List<LichDoc> danhSach = new ArrayList<>();
    private LichDocAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lich_hoc);

        db = DatabaseHelper.getInstance(this);
        userId = DongBoFirebase.layUserIdHienTai(this);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        tvSoBuoiDoc = findViewById(R.id.sobuoidoc);
        rvLichDoc = findViewById(R.id.danhsachlichdoc);
        rvLichDoc.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LichDocAdapter();
        rvLichDoc.setAdapter(adapter);

        findViewById(R.id.nutdatlichdoc).setOnClickListener(v -> hienHopThoaiDatLich());

        taiDanhSach();
        DongBoFirebase.dongBoLichDocVeMay(this, userId, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiDanhSach();
            }
        }));
    }

    private void taiDanhSach() {
        danhSach.clear();
        danhSach.addAll(db.layLichDocTheoUser(userId));
        if (tvSoBuoiDoc != null) {
            tvSoBuoiDoc.setText(danhSach.size() + " buổi đọc");
        }
        adapter.notifyDataSetChanged();
    }

    private void hienHopThoaiDatLich() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        EditText edtTieuDe = new EditText(this);
        edtTieuDe.setHint("Tên buổi đọc (VD: Ôn tập Java)");
        layout.addView(edtTieuDe);

        EditText edtThoiGian = new EditText(this);
        edtThoiGian.setHint("Giờ nhắc (VD: 20:00)");
        edtThoiGian.setText("20:00");
        layout.addView(edtThoiGian);

        new AlertDialog.Builder(this)
                .setTitle("Đặt lịch đọc mới")
                .setView(layout)
                .setPositiveButton("Lưu", (d, w) -> {
                    String tieuDe = edtTieuDe.getText().toString().trim();
                    String gio = edtThoiGian.getText().toString().trim();
                    if (tieuDe.isEmpty()) tieuDe = "Buổi tự học EduTier";
                    if (gio.isEmpty()) gio = "20:00";

                    LichDoc ld = new LichDoc(
                            "LD" + System.currentTimeMillis(),
                            userId,
                            "",
                            tieuDe,
                            gio,
                            false
                    );
                    db.luuLichDoc(ld);
                    DongBoFirebase.dayLichDocLenMay(this, ld);
                    taiDanhSach();
                    Toast.makeText(this, "Đã lưu lịch đọc mới", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private class LichDocAdapter extends RecyclerView.Adapter<LichDocAdapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            final TextView tvNgay;
            final TextView tvGio;
            final TextView tvTieuDe;
            final TextView tvThongTin;
            final ImageButton btnThaoTac;

            VH(@NonNull View itemView) {
                super(itemView);
                tvNgay = itemView.findViewById(R.id.nhanngay);
                tvGio = itemView.findViewById(R.id.giobatdau);
                tvTieuDe = itemView.findViewById(R.id.tieudelichdoc);
                tvThongTin = itemView.findViewById(R.id.thongtinlichdoc);
                btnThaoTac = itemView.findViewById(R.id.nutthaotac);
            }
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(LichDocActivity.this).inflate(R.layout.item_lich_doc, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            LichDoc item = danhSach.get(position);
            h.tvNgay.setText(item.isDaHoanThanh() ? "Đã xong" : "Lịch hẹn");
            h.tvGio.setText(item.getThoiGianNhac() != null ? item.getThoiGianNhac() : "20:00");
            h.tvTieuDe.setText(item.getTieuDe() != null ? item.getTieuDe() : "Buổi đọc");
            h.tvThongTin.setText(item.isDaHoanThanh() ? "Đã hoàn thành · Nhấn giữ để xóa" : "Chưa hoàn thành · Nhấn giữ để xóa");

            h.btnThaoTac.setOnClickListener(v -> {
                item.setDaHoanThanh(!item.isDaHoanThanh());
                db.luuLichDoc(item);
                DongBoFirebase.dayLichDocLenMay(LichDocActivity.this, item);
                notifyItemChanged(position);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(LichDocActivity.this)
                        .setTitle("Xóa lịch đọc")
                        .setMessage("Xóa lịch \"" + item.getTieuDe() + "\"?")
                        .setPositiveButton("Xóa", (d, w) -> {
                            db.xoaLichDoc(item.getId());
                            LichDoc daXoa = db.layLichDocTheoId(item.getId());
                            if (daXoa != null) {
                                DongBoFirebase.dayLichDocLenMay(LichDocActivity.this, daXoa);
                            }
                            taiDanhSach();
                            Toast.makeText(LichDocActivity.this, "Đã xóa lịch đọc", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return danhSach.size();
        }
    }
}
