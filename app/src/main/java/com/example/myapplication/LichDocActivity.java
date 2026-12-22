package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.SparseArray;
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
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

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
    private TextView tvSoBuoiDoc;
    private ViewPager2 viewPagerLichThang;
    private ImageButton nutThangTruoc, nutThangSau;
    private RecyclerView rvLichDoc;
    private final List<LichDoc> danhSachGoc = new ArrayList<>();
    private final List<LichDoc> danhSachHienThi = new ArrayList<>();
    private LichDocAdapter adapter;
    private LichThangAdapter thangAdapter;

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

        tvSoBuoiDoc = findViewById(R.id.sobuoidoc);
        viewPagerLichThang = findViewById(R.id.viewPagerLichThang);
        nutThangTruoc = findViewById(R.id.nutThangTruoc);
        nutThangSau = findViewById(R.id.nutThangSau);
        rvLichDoc = findViewById(R.id.danhsachlichdoc);

        rvLichDoc.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LichDocAdapter();
        rvLichDoc.setAdapter(adapter);

        Calendar homNay = Calendar.getInstance();
        ngayDangChon = dinhDangNgay.format(homNay.getTime());

        thangAdapter = new LichThangAdapter();
        viewPagerLichThang.setAdapter(thangAdapter);
        viewPagerLichThang.setCurrentItem(6, false);

        if (nutThangTruoc != null) {
            nutThangTruoc.setOnClickListener(v -> {
                int cur = viewPagerLichThang.getCurrentItem();
                if (cur > 0) {
                    viewPagerLichThang.setCurrentItem(cur - 1, true);
                }
            });
        }

        if (nutThangSau != null) {
            nutThangSau.setOnClickListener(v -> {
                int cur = viewPagerLichThang.getCurrentItem();
                if (cur < thangAdapter.getItemCount() - 1) {
                    viewPagerLichThang.setCurrentItem(cur + 1, true);
                }
            });
        }

        viewPagerLichThang.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                Calendar monthCal = thangAdapter.danhSachThang.get(position);
                Calendar homNayCal = Calendar.getInstance();
                boolean isCurrentMonth = (monthCal.get(Calendar.YEAR) == homNayCal.get(Calendar.YEAR) &&
                        monthCal.get(Calendar.MONTH) == homNayCal.get(Calendar.MONTH));
                if (isCurrentMonth) {
                    ngayDangChon = dinhDangNgay.format(homNayCal.getTime());
                } else {
                    Calendar firstDay = (Calendar) monthCal.clone();
                    firstDay.set(Calendar.DAY_OF_MONTH, 1);
                    ngayDangChon = dinhDangNgay.format(firstDay.getTime());
                }
                xemTatCa = false;
                apDungLocNgay();
                thangAdapter.capNhatTrang(position);
            }
        });

        if (tvSoBuoiDoc != null) {
            tvSoBuoiDoc.setOnClickListener(v -> {
                xemTatCa = !xemTatCa;
                apDungLocNgay();
                if (thangAdapter != null) {
                    thangAdapter.capNhatTrang(viewPagerLichThang.getCurrentItem());
                }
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

    private void taiDanhSach() {
        danhSachGoc.clear();
        List<LichDoc> ds = db.layLichDocTheoUser(userId);
        if (ds != null) {
            danhSachGoc.addAll(ds);
        }
        apDungLocNgay();
        if (thangAdapter != null && viewPagerLichThang != null) {
            thangAdapter.capNhatTrang(viewPagerLichThang.getCurrentItem());
        }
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

    private class LichThangAdapter extends RecyclerView.Adapter<LichThangAdapter.MonthVH> {
        final List<Calendar> danhSachThang = new ArrayList<>();
        private final SparseArray<NgayThangAdapter> dayAdapters = new SparseArray<>();

        public LichThangAdapter() {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -6);
            for (int i = 0; i < 13; i++) {
                danhSachThang.add((Calendar) cal.clone());
                cal.add(Calendar.MONTH, 1);
            }
        }

        void capNhatTrang(int position) {
            NgayThangAdapter dayAdapter = dayAdapters.get(position);
            if (dayAdapter != null) {
                dayAdapter.notifyDataSetChanged();
            }
        }

        class MonthVH extends RecyclerView.ViewHolder {
            final TextView tvTieuDeThang;
            final RecyclerView rvNgayTrongThang;

            MonthVH(@NonNull View itemView) {
                super(itemView);
                tvTieuDeThang = itemView.findViewById(R.id.tvTieuDeThang);
                rvNgayTrongThang = itemView.findViewById(R.id.rvNgayTrongThang);
            }
        }

        @NonNull
        @Override
        public MonthVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lich_thang, parent, false);
            v.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            return new MonthVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull MonthVH holder, int position) {
            Calendar monthCal = danhSachThang.get(position);
            int thang = monthCal.get(Calendar.MONTH) + 1;
            int nam = monthCal.get(Calendar.YEAR);
            holder.tvTieuDeThang.setText("Tháng " + thang + ", " + nam);

            List<Calendar> ngayTrongThang = new ArrayList<>();
            Calendar c = (Calendar) monthCal.clone();
            c.set(Calendar.DAY_OF_MONTH, 1);
            int maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            int dayOfWeek = c.get(Calendar.DAY_OF_WEEK);
            int lech = (dayOfWeek == Calendar.SUNDAY) ? 6 : (dayOfWeek - Calendar.MONDAY);

            for (int i = 0; i < lech; i++) {
                ngayTrongThang.add(null);
            }
            for (int i = 1; i <= maxDay; i++) {
                Calendar dayC = (Calendar) c.clone();
                dayC.set(Calendar.DAY_OF_MONTH, i);
                ngayTrongThang.add(dayC);
            }

            if (holder.rvNgayTrongThang.getLayoutManager() == null) {
                holder.rvNgayTrongThang.setLayoutManager(new GridLayoutManager(LichDocActivity.this, 7));
            }
            holder.rvNgayTrongThang.setItemAnimator(null);
            NgayThangAdapter dayAdapter = new NgayThangAdapter(ngayTrongThang);
            dayAdapters.put(position, dayAdapter);
            holder.rvNgayTrongThang.setAdapter(dayAdapter);
        }

        @Override
        public int getItemCount() {
            return danhSachThang.size();
        }
    }

    private class NgayThangAdapter extends RecyclerView.Adapter<NgayThangAdapter.DayVH> {
        private final List<Calendar> ngayList;
        private int selectedPos = RecyclerView.NO_POSITION;

        public NgayThangAdapter(List<Calendar> ngayList) {
            this.ngayList = ngayList;
            this.selectedPos = timViTriNgay(ngayDangChon);
        }

        private int timViTriNgay(String dateStr) {
            if (dateStr == null || dateStr.isEmpty()) return RecyclerView.NO_POSITION;
            for (int i = 0; i < ngayList.size(); i++) {
                Calendar c = ngayList.get(i);
                if (c != null && dateStr.equals(dinhDangNgay.format(c.getTime()))) {
                    return i;
                }
            }
            return RecyclerView.NO_POSITION;
        }

        class DayVH extends RecyclerView.ViewHolder {
            final TextView tvNgayThang;
            final View dotLichDoc;

            DayVH(@NonNull View itemView) {
                super(itemView);
                tvNgayThang = itemView.findViewById(R.id.tvNgayThang);
                dotLichDoc = itemView.findViewById(R.id.dotLichDoc);
            }
        }

        @NonNull
        @Override
        public DayVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ngay_thang, parent, false);
            return new DayVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull DayVH holder, int position) {
            Calendar cal = ngayList.get(position);
            if (cal == null) {
                holder.tvNgayThang.setText("");
                holder.tvNgayThang.setVisibility(View.INVISIBLE);
                holder.dotLichDoc.setVisibility(View.GONE);
                holder.itemView.setSelected(false);
                holder.itemView.setClickable(false);
                holder.itemView.setOnClickListener(null);
                holder.itemView.setOnLongClickListener(null);
                return;
            }

            holder.itemView.setClickable(true);
            holder.tvNgayThang.setVisibility(View.VISIBLE);
            int dayNum = cal.get(Calendar.DAY_OF_MONTH);
            holder.tvNgayThang.setText(String.valueOf(dayNum));

            String dateStr = dinhDangNgay.format(cal.getTime());
            boolean isSelected = !xemTatCa && ngayDangChon.equals(dateStr);
            if (isSelected) {
                selectedPos = holder.getAdapterPosition();
            }
            boolean isToday = dinhDangNgay.format(Calendar.getInstance().getTime()).equals(dateStr);

            holder.itemView.setSelected(isSelected);

            int mauChinh = ContextCompat.getColor(LichDocActivity.this, R.color.primary);
            int mauTrang = ContextCompat.getColor(LichDocActivity.this, R.color.text_white);
            int mauChu = ContextCompat.getColor(LichDocActivity.this, R.color.text_primary);

            if (isSelected) {
                holder.tvNgayThang.setBackgroundResource(R.drawable.bg_rounded_12);
                holder.tvNgayThang.setBackgroundTintList(ColorStateList.valueOf(mauChinh));
                holder.tvNgayThang.setTextColor(mauTrang);
            } else if (isToday) {
                holder.tvNgayThang.setBackgroundResource(R.drawable.bg_rounded_12);
                holder.tvNgayThang.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(LichDocActivity.this, R.color.primary_soft)));
                holder.tvNgayThang.setTextColor(mauChinh);
            } else {
                holder.tvNgayThang.setBackgroundResource(R.drawable.bg_icon_button);
                holder.tvNgayThang.setBackgroundTintList(null);
                holder.tvNgayThang.setTextColor(mauChu);
            }

            boolean hasSched = false;
            for (LichDoc ld : danhSachGoc) {
                String tg = ld.getThoiGianNhac() != null ? ld.getThoiGianNhac() : "";
                if (tg.contains(dateStr)) {
                    hasSched = true;
                    break;
                }
            }
            holder.dotLichDoc.setVisibility(hasSched ? View.VISIBLE : View.GONE);

            holder.itemView.setOnClickListener(v -> {
                int newPos = holder.getAdapterPosition();
                if (newPos == RecyclerView.NO_POSITION) return;
                int oldPos = selectedPos != RecyclerView.NO_POSITION ? selectedPos : timViTriNgay(ngayDangChon);
                xemTatCa = false;
                ngayDangChon = dateStr;
                selectedPos = newPos;
                if (oldPos != RecyclerView.NO_POSITION && oldPos != newPos) {
                    notifyItemChanged(oldPos);
                }
                notifyItemChanged(newPos);
                apDungLocNgay();
            });

            holder.itemView.setOnLongClickListener(v -> {
                ngayDangChon = dateStr;
                hienHopThoaiDatLich();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return ngayList.size();
        }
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
