package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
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
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.LichDoc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class LichDocActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String userId;
    private TextView tvThangNam;
    private TextView tvSoBuoiDoc;
    private RecyclerView rvLichDoc;
    private TextView[] oNgay;
    private final String[] dsNgayTrongTuan = new String[7];
    private final String[] dsThangNamTrongTuan = new String[7];
    private final List<LichDoc> danhSachGoc = new ArrayList<>();
    private final List<LichDoc> danhSachHienThi = new ArrayList<>();
    private LichDocAdapter adapter;

    private String ngayDangChon = "";
    private boolean xemTatCa = false;
    private final SimpleDateFormat dinhDangNgay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lich_hoc);
        apDungWindowInsets();

        db = DatabaseHelper.getInstance(this);
        userId = DongBoFirebase.layUserIdHienTai(this);

        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        tvThangNam = findViewById(R.id.thangnam);
        tvSoBuoiDoc = findViewById(R.id.sobuoidoc);
        rvLichDoc = findViewById(R.id.danhsachlichdoc);
        rvLichDoc.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LichDocAdapter();
        rvLichDoc.setAdapter(adapter);

        thietLapDaiNgayTuan();

        if (tvSoBuoiDoc != null) {
            tvSoBuoiDoc.setOnClickListener(v -> {
                xemTatCa = !xemTatCa;
                capNhatGiaoDienDaiNgay();
                apDungLocNgay();
            });
        }

        findViewById(R.id.nutdatlichdoc).setOnClickListener(v -> hienHopThoaiDatLich());

        taiDanhSach();
        DongBoFirebase.dongBoLichDocVeMay(this, userId, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                taiDanhSach();
            }
        }));
    }

    private void apDungWindowInsets() {
        View root = findViewById(R.id.lichDocRoot);
        if (root == null) return;
        final int pLeft = root.getPaddingLeft();
        final int pTop = root.getPaddingTop();
        final int pRight = root.getPaddingRight();
        final int pBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(pLeft + bars.left, pTop + bars.top, pRight + bars.right, pBottom + bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private void thietLapDaiNgayTuan() {
        oNgay = new TextView[]{
                findViewById(R.id.ngay23),
                findViewById(R.id.ngay24),
                findViewById(R.id.ngay25),
                findViewById(R.id.ngay26),
                findViewById(R.id.ngay27),
                findViewById(R.id.ngay28),
                findViewById(R.id.ngay29)
        };

        Calendar homNay = Calendar.getInstance();
        ngayDangChon = dinhDangNgay.format(homNay.getTime());

        if (tvThangNam != null) {
            int thang = homNay.get(Calendar.MONTH) + 1;
            int nam = homNay.get(Calendar.YEAR);
            tvThangNam.setText("Tháng " + thang + ", " + nam);
        }

        Calendar dauTuan = Calendar.getInstance();
        int thu = dauTuan.get(Calendar.DAY_OF_WEEK);
        int lech = (thu == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - thu);
        dauTuan.add(Calendar.DAY_OF_MONTH, lech);

        for (int i = 0; i < 7; i++) {
            final int viTri = i;
            dsNgayTrongTuan[i] = dinhDangNgay.format(dauTuan.getTime());
            dsThangNamTrongTuan[i] = "Tháng " + (dauTuan.get(Calendar.MONTH) + 1) + ", " + dauTuan.get(Calendar.YEAR);
            if (oNgay[i] != null) {
                oNgay[i].setText(String.valueOf(dauTuan.get(Calendar.DAY_OF_MONTH)));
                oNgay[i].setOnClickListener(v -> {
                    xemTatCa = false;
                    ngayDangChon = dsNgayTrongTuan[viTri];
                    if (tvThangNam != null) {
                        tvThangNam.setText(dsThangNamTrongTuan[viTri]);
                    }
                    capNhatGiaoDienDaiNgay();
                    apDungLocNgay();
                });
            }
            dauTuan.add(Calendar.DAY_OF_MONTH, 1);
        }

        capNhatGiaoDienDaiNgay();
    }

    private void capNhatGiaoDienDaiNgay() {
        int mauChinh = ContextCompat.getColor(this, R.color.primary);
        int mauTrang = ContextCompat.getColor(this, R.color.text_white);
        int mauChu = ContextCompat.getColor(this, R.color.text_primary);

        for (int i = 0; i < 7; i++) {
            TextView tv = oNgay[i];
            if (tv == null) continue;
            boolean dangChon = !xemTatCa && ngayDangChon.equals(dsNgayTrongTuan[i]);
            tv.setSelected(dangChon);
            if (dangChon) {
                tv.setBackgroundResource(R.drawable.bg_rounded_12);
                tv.setBackgroundTintList(ColorStateList.valueOf(mauChinh));
                tv.setTextColor(mauTrang);
            } else {
                tv.setBackgroundResource(R.drawable.bg_icon_button);
                tv.setBackgroundTintList(null);
                tv.setTextColor(mauChu);
            }
        }
    }

    private void taiDanhSach() {
        danhSachGoc.clear();
        List<LichDoc> ds = db.layLichDocTheoUser(userId);
        if (ds != null) {
            danhSachGoc.addAll(ds);
        }
        apDungLocNgay();
    }

    private void apDungLocNgay() {
        danhSachHienThi.clear();
        if (xemTatCa) {
            danhSachHienThi.addAll(danhSachGoc);
        } else {
            for (LichDoc ld : danhSachGoc) {
                String tg = ld.getThoiGianNhac() != null ? ld.getThoiGianNhac() : "";
                if (tg.contains(ngayDangChon)) {
                    danhSachHienThi.add(ld);
                }
            }
        }
        if (tvSoBuoiDoc != null) {
            String hauTo = xemTatCa ? " · Tất cả" : " · Xem tất cả";
            tvSoBuoiDoc.setText(danhSachHienThi.size() + " buổi đọc" + hauTo);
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

        EditText edtNgay = new EditText(this);
        edtNgay.setHint("Ngày hẹn (dd/MM/yyyy)");
        edtNgay.setText(ngayDangChon);
        edtNgay.setFocusable(false);
        edtNgay.setClickable(true);
        edtNgay.setOnClickListener(v -> moChonNgay(edtNgay));
        layout.addView(edtNgay);

        EditText edtGio = new EditText(this);
        edtGio.setHint("Giờ nhắc (VD: 20:00)");
        edtGio.setText("20:00");
        layout.addView(edtGio);

        new AlertDialog.Builder(this)
                .setTitle("Đặt lịch đọc mới")
                .setView(layout)
                .setPositiveButton("Lưu", (d, w) -> {
                    String tieuDe = edtTieuDe.getText().toString().trim();
                    String ngay = edtNgay.getText().toString().trim();
                    String gio = edtGio.getText().toString().trim();
                    if (tieuDe.isEmpty()) tieuDe = "Buổi tự học EduTier";
                    if (ngay.isEmpty()) ngay = ngayDangChon;
                    if (gio.isEmpty()) gio = "20:00";

                    LichDoc ld = new LichDoc(
                            "LD" + System.currentTimeMillis(),
                            userId,
                            "",
                            tieuDe,
                            ngay + " · " + gio,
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

    private void moChonNgay(EditText edtNgay) {
        Calendar cal = Calendar.getInstance();
        String hienTai = edtNgay.getText().toString().trim();
        try {
            if (!hienTai.isEmpty()) {
                cal.setTime(dinhDangNgay.parse(hienTai));
            }
        } catch (Exception ignored) {
        }
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar chon = Calendar.getInstance();
                    chon.set(year, month, dayOfMonth);
                    edtNgay.setText(dinhDangNgay.format(chon.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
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
            LichDoc item = danhSachHienThi.get(position);
            String tg = item.getThoiGianNhac() != null ? item.getThoiGianNhac() : "20:00";
            String ngay = item.isDaHoanThanh() ? "Đã xong" : "Lịch hẹn";
            String gio = tg;
            if (tg.contains("·")) {
                String[] parts = tg.split("·");
                if (parts.length >= 2) {
                    ngay = parts[0].trim();
                    gio = parts[1].trim();
                }
            }

            h.tvNgay.setText(ngay);
            h.tvGio.setText(gio);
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
            return danhSachHienThi.size();
        }
    }
}
