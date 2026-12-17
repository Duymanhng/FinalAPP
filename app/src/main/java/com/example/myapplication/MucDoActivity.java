package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.example.myapplication.models.HocLieu;
import com.example.myapplication.utils.KhoDuLieu;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MucDoActivity extends AppCompatActivity {

    private ImageButton nutQuayLai;
    private TextView tenLinhVuc;
    private ConstraintLayout theCoBan, theTrungBinh, theNangCao;
    private FloatingActionButton nutThemMucDo;
    private LinearLayout khungMucDoThemMoi;

    private String maLinhVuc = "CNTT";
    private String tenLinhVucDayDu = "Công nghệ thông tin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.muc_do_hoc);

        if (getIntent() != null) {
            if (getIntent().hasExtra("LINH_VUC")) maLinhVuc = getIntent().getStringExtra("LINH_VUC");
            if (getIntent().hasExtra("TEN_LINH_VUC_DAY_DU")) tenLinhVucDayDu = getIntent().getStringExtra("TEN_LINH_VUC_DAY_DU");
        }

        anhXaView();
        capNhatHienThiMucDo();
        thietLapSuKien();
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatHienThiMucDo();
    }

    private void anhXaView() {
        nutQuayLai = findViewById(R.id.nutquaylai);
        tenLinhVuc = findViewById(R.id.tenlinhvuc);
        theCoBan = findViewById(R.id.thecoban);
        theTrungBinh = findViewById(R.id.thetrungbinh);
        theNangCao = findViewById(R.id.thenangcao);
        nutThemMucDo = findViewById(R.id.nutthemmucdo);

        tenLinhVuc.setText(tenLinhVucDayDu);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void capNhatHienThiMucDo() {
        capNhatThongTinTong();

        ConstraintLayout[] cacTheCoDinh = {theCoBan, theTrungBinh, theNangCao};
        for (int i = 0; i < cacTheCoDinh.length; i++) {
            if (i < KhoDuLieu.dsMucDo.size()) {
                cacTheCoDinh[i].setVisibility(View.VISIBLE);
                capNhatThongTinTrenTheCoDinh(cacTheCoDinh[i], KhoDuLieu.dsMucDo.get(i), i);
            } else {
                cacTheCoDinh[i].setVisibility(View.GONE);
            }
        }

        if (khungMucDoThemMoi == null && theNangCao != null && theNangCao.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) theNangCao.getParent();
            khungMucDoThemMoi = new LinearLayout(this);
            khungMucDoThemMoi.setId(View.generateViewId());
            khungMucDoThemMoi.setOrientation(LinearLayout.VERTICAL);

            if (parent instanceof ConstraintLayout) {
                ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                        0,
                        ConstraintLayout.LayoutParams.WRAP_CONTENT
                );
                params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
                params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
                params.topToBottom = R.id.thenangcao;
                params.topMargin = 0;
                khungMucDoThemMoi.setLayoutParams(params);
                parent.addView(khungMucDoThemMoi);

                // Đẩy các thành phần bên dưới (nếu có) lùi xuống dưới khung mức độ mới
                int idNeoCuoi = khungMucDoThemMoi.getId();
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == khungMucDoThemMoi || child == theCoBan || child == theTrungBinh || child == theNangCao) {
                        continue;
                    }
                    ViewGroup.LayoutParams lp = child.getLayoutParams();
                    if (lp instanceof ConstraintLayout.LayoutParams) {
                        ConstraintLayout.LayoutParams clp = (ConstraintLayout.LayoutParams) lp;
                        if (clp.topToBottom == R.id.thenangcao) {
                            clp.topToBottom = idNeoCuoi;
                            child.setLayoutParams(clp);
                        }
                    }
                }
            } else {
                int viTriNangCao = parent.indexOfChild(theNangCao);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, 0, 0, 0);
                khungMucDoThemMoi.setLayoutParams(params);
                parent.addView(khungMucDoThemMoi, viTriNangCao + 1);
            }
        }

        if (khungMucDoThemMoi != null) {
            khungMucDoThemMoi.removeAllViews();
            khungMucDoThemMoi.setVisibility(KhoDuLieu.dsMucDo.size() > 3 ? View.VISIBLE : View.GONE);

            for (int i = 3; i < KhoDuLieu.dsMucDo.size(); i++) {
                final int index = i;
                KhoDuLieu.ThongTinMuc md = KhoDuLieu.dsMucDo.get(i);

                int tongHocLieu = KhoDuLieu.demHocLieuTheoLinhVucVaMucDo(maLinhVuc, md.ten);
                int daHoanThanh = demHocLieuDaLuuHoacHoanThanh(maLinhVuc, md.ten);
                int phanTram = tongHocLieu > 0 ? Math.round((daHoanThanh * 100f) / tongHocLieu) : 0;

                ConstraintLayout card = taoTheMucDoCoTienTrinh(
                        index,
                        md.ten,
                        md.moTa,
                        tongHocLieu,
                        daHoanThanh,
                        phanTram
                );

                // Chạm -> Mở Trang 3 (Danh sách học liệu)
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
                    intent.putExtra("LINH_VUC", maLinhVuc);
                    intent.putExtra("MUC_DO", md.ten);
                    startActivity(intent);
                });

                // Nhấn giữ -> Sửa / Xóa
                card.setOnLongClickListener(v -> {
                    moMenuSuaXoaMucDo(index);
                    return true;
                });

                khungMucDoThemMoi.addView(card);
            }
        }
    }

    private void capNhatThongTinTong() {
        ProgressBar vongtrontiendo = findViewById(R.id.vongtrontiendo);
        TextView phantramtong = findViewById(R.id.phantramtong);
        TextView motatongtiendo = findViewById(R.id.motatongtiendo);

        int tongHocLieu = 0;
        int daHoanThanh = 0;
        for (HocLieu hl : KhoDuLieu.dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(maLinhVuc)) {
                tongHocLieu++;
                if (hl.isYeuThich()) {
                    daHoanThanh++;
                }
            }
        }
        int phanTram = tongHocLieu > 0 ? Math.round((daHoanThanh * 100f) / tongHocLieu) : 0;
        if (vongtrontiendo != null) vongtrontiendo.setProgress(phanTram);
        if (phantramtong != null) phantramtong.setText(phanTram + "%");
        if (motatongtiendo != null) motatongtiendo.setText(daHoanThanh + " / " + tongHocLieu + " học liệu đã hoàn thành");
    }

    private int demHocLieuDaLuuHoacHoanThanh(String linhVuc, String mucDo) {
        int count = 0;
        for (HocLieu hl : KhoDuLieu.dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(linhVuc)
                    && hl.getMucDo().equalsIgnoreCase(mucDo)
                    && hl.isYeuThich()) {
                count++;
            }
        }
        return count;
    }

    private void capNhatThongTinTrenTheCoDinh(ViewGroup container, KhoDuLieu.ThongTinMuc info, int index) {
        int tongHocLieu = KhoDuLieu.demHocLieuTheoLinhVucVaMucDo(maLinhVuc, info.ten);
        int daHoanThanh = demHocLieuDaLuuHoacHoanThanh(maLinhVuc, info.ten);
        int phanTram = tongHocLieu > 0 ? Math.round((daHoanThanh * 100f) / tongHocLieu) : 0;

        int[] titleIds = {R.id.tieudecoban, R.id.tieudetrungbinh, R.id.tieudenangcao};
        int[] descIds = {R.id.motacoban, R.id.motatrungbinh, R.id.motanangcao};
        int[] percentIds = {R.id.phantramcoban, R.id.phantramtrungbinh, R.id.phantramnangcao};
        int[] pbIds = {R.id.thanhtiendocoban, R.id.thanhtiendotrungbinh, R.id.thanhtiendonangcao};
        int[] statusIds = {R.id.trangthaicoban, R.id.trangthaitrungbinh, R.id.trangthainangcao};

        if (index >= 0 && index < 3) {
            TextView tvTitle = container.findViewById(titleIds[index]);
            TextView tvMoTa = container.findViewById(descIds[index]);
            TextView tvPhanTram = container.findViewById(percentIds[index]);
            ProgressBar pb = container.findViewById(pbIds[index]);
            TextView tvStatus = container.findViewById(statusIds[index]);

            if (tvTitle != null) tvTitle.setText(info.ten);
            if (tvMoTa != null) tvMoTa.setText(tongHocLieu + " học liệu · " + info.moTa);
            if (tvPhanTram != null) tvPhanTram.setText(phanTram + "%");
            if (pb != null) pb.setProgress(phanTram);
            if (tvStatus != null) {
                if (phanTram == 100) {
                    tvStatus.setText("Hoàn thành");
                    tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.teal_soft)));
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.teal));
                } else if (phanTram > 0) {
                    tvStatus.setText("Đang học");
                    tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.amber_soft)));
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.amber));
                } else {
                    tvStatus.setText("Chưa bắt đầu");
                    tvStatus.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.neutral_soft)));
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
                }
            }
        }
    }

    // Vẽ thẻ Mức độ mới đồng bộ 100% kiểu dáng với các thẻ mặc định (Cơ bản, Trung bình, Nâng cao)
    private ConstraintLayout taoTheMucDoCoTienTrinh(int index, String tieuDe, String moTa, int tongHocLieu, int daHoanThanh, int phanTram) {
        ConstraintLayout card = new ConstraintLayout(this);
        card.setBackgroundResource(R.drawable.bg_card_rounded);
        card.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));
        card.setElevation(2f);
        card.setClickable(true);
        card.setFocusable(true);
        card.setLongClickable(true);

        TypedValue outValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        card.setForeground(ContextCompat.getDrawable(this, outValue.resourceId));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.bottomMargin = dpToPx(14);
        card.setLayoutParams(cardParams);

        // Bảng màu số thứ tự xoay vòng đồng bộ mẫu: Teal, Primary, Rose, Amber
        int[] colorSoftRes = {R.color.teal_soft, R.color.primary_soft, R.color.rose_soft, R.color.amber_soft};
        int[] colorMainRes = {R.color.teal, R.color.primary, R.color.rose, R.color.amber};

        int colorSoft = ContextCompat.getColor(this, colorSoftRes[index % 4]);
        int colorMain = ContextCompat.getColor(this, colorMainRes[index % 4]);

        // 1. Ô số thứ tự bước (36dp x 36dp bo tròn 12dp)
        TextView tvSoThuTu = new TextView(this);
        int soId = View.generateViewId();
        tvSoThuTu.setId(soId);
        tvSoThuTu.setText(String.valueOf(index + 1));
        tvSoThuTu.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvSoThuTu.setTypeface(null, Typeface.BOLD);
        tvSoThuTu.setGravity(Gravity.CENTER);
        tvSoThuTu.setBackgroundResource(R.drawable.bg_rounded_12);
        tvSoThuTu.setBackgroundTintList(ColorStateList.valueOf(colorSoft));
        tvSoThuTu.setTextColor(colorMain);

        ConstraintLayout.LayoutParams soParams = new ConstraintLayout.LayoutParams(dpToPx(36), dpToPx(36));
        soParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        soParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        tvSoThuTu.setLayoutParams(soParams);
        card.addView(tvSoThuTu);

        // 2. Nhãn trạng thái lộ trình góc trên bên phải (Pill)
        TextView tvTrangThai = new TextView(this);
        int ttId = View.generateViewId();
        tvTrangThai.setId(ttId);
        tvTrangThai.setBackgroundResource(R.drawable.bg_rounded_pill);
        tvTrangThai.setPadding(dpToPx(12), dpToPx(5), dpToPx(12), dpToPx(5));
        tvTrangThai.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvTrangThai.setTypeface(null, Typeface.BOLD);

        if (phanTram == 100) {
            tvTrangThai.setText("Hoàn thành");
            tvTrangThai.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.teal_soft)));
            tvTrangThai.setTextColor(ContextCompat.getColor(this, R.color.teal));
        } else if (phanTram > 0) {
            tvTrangThai.setText("Đang học");
            tvTrangThai.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.amber_soft)));
            tvTrangThai.setTextColor(ContextCompat.getColor(this, R.color.amber));
        } else {
            tvTrangThai.setText("Chưa bắt đầu");
            tvTrangThai.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.neutral_soft)));
            tvTrangThai.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }

        ConstraintLayout.LayoutParams ttParams = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        ttParams.topToTop = soId;
        ttParams.bottomToBottom = soId;
        ttParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        tvTrangThai.setLayoutParams(ttParams);
        card.addView(tvTrangThai);

        // 3. Tiêu đề mức độ học (17sp, đậm)
        TextView tvTitle = new TextView(this);
        int titleId = View.generateViewId();
        tvTitle.setId(titleId);
        tvTitle.setText(tieuDe);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvTitle.setMaxLines(1);
        tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);

        ConstraintLayout.LayoutParams titleParams = new ConstraintLayout.LayoutParams(
                0, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.startToEnd = soId;
        titleParams.endToStart = ttId;
        titleParams.topToTop = soId;
        titleParams.bottomToBottom = soId;
        titleParams.leftMargin = dpToPx(12);
        titleParams.rightMargin = dpToPx(12);
        tvTitle.setLayoutParams(titleParams);
        card.addView(tvTitle);

        // 4. Con số phần trăm tiến độ (13sp, đậm)
        TextView tvPercent = new TextView(this);
        int ptId = View.generateViewId();
        tvPercent.setId(ptId);
        tvPercent.setText(phanTram + "%");
        tvPercent.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvPercent.setTypeface(null, Typeface.BOLD);
        tvPercent.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        ConstraintLayout.LayoutParams ptParams = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        ptParams.topToBottom = soId;
        ptParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        ptParams.topMargin = dpToPx(14);
        tvPercent.setLayoutParams(ptParams);
        card.addView(tvPercent);

        // 5. Thanh tiến trình ngang (cao 8dp, marginTop 14dp)
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        int pbId = View.generateViewId();
        pb.setId(pbId);
        pb.setMax(100);
        pb.setProgress(phanTram);
        pb.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.progress_horizontal_primary));
        pb.setProgressTintList(ColorStateList.valueOf(colorMain));

        ConstraintLayout.LayoutParams pbParams = new ConstraintLayout.LayoutParams(
                0, dpToPx(8)
        );
        pbParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        pbParams.endToStart = ptId;
        pbParams.topToTop = ptId;
        pbParams.bottomToBottom = ptId;
        pbParams.rightMargin = dpToPx(14);
        pb.setLayoutParams(pbParams);
        card.addView(pb);

        // 6. Mô tả thông tin học liệu phía dưới cùng (13sp, màu phụ)
        TextView tvDesc = new TextView(this);
        tvDesc.setText(tongHocLieu + " học liệu · " + moTa);
        tvDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvDesc.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

        ConstraintLayout.LayoutParams descParams = new ConstraintLayout.LayoutParams(
                0, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        descParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        descParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        descParams.topToBottom = ptId;
        descParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        descParams.topMargin = dpToPx(10);
        tvDesc.setLayoutParams(descParams);
        card.addView(tvDesc);

        return card;
    }

    private void thietLapSuKien() {
        nutQuayLai.setOnClickListener(v -> finish());

        if (nutThemMucDo != null) {
            nutThemMucDo.setOnClickListener(v -> hienThiDialogThemSuaMucDo(-1));
        }

        ConstraintLayout[] cacThe = {theCoBan, theTrungBinh, theNangCao};
        for (int i = 0; i < cacThe.length; i++) {
            final int index = i;
            cacThe[i].setClickable(true);
            cacThe[i].setLongClickable(true);

            cacThe[i].setOnClickListener(v -> {
                if (index < KhoDuLieu.dsMucDo.size()) {
                    Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
                    intent.putExtra("LINH_VUC", maLinhVuc);
                    intent.putExtra("MUC_DO", KhoDuLieu.dsMucDo.get(index).ten);
                    startActivity(intent);
                }
            });

            cacThe[i].setOnLongClickListener(v -> {
                if (index < KhoDuLieu.dsMucDo.size()) {
                    moMenuSuaXoaMucDo(index);
                }
                return true;
            });
        }
    }

    private void moMenuSuaXoaMucDo(int index) {
        String tenCu = KhoDuLieu.dsMucDo.get(index).ten;
        String[] menu = {"Sửa thông tin mức độ", "Xóa mức độ"};
        new AlertDialog.Builder(this)
                .setTitle("Mức độ: " + tenCu)
                .setItems(menu, (dialog, which) -> {
                    if (which == 0) {
                        hienThiDialogThemSuaMucDo(index);
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Xác nhận xóa")
                                .setMessage("Bạn muốn xóa mức độ \"" + tenCu + "\"?")
                                .setPositiveButton("Xóa", (d, w) -> {
                                    KhoDuLieu.dsMucDo.remove(index);
                                    capNhatHienThiMucDo();
                                    Toast.makeText(this, "Đã xóa mức độ " + tenCu, Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("Hủy", null)
                                .show();
                    }
                })
                .show();
    }

    private void hienThiDialogThemSuaMucDo(int index) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        EditText edtTen = new EditText(this);
        edtTen.setHint("Tên mức độ (VD: Chuyên sâu)");
        layout.addView(edtTen);

        EditText edtMoTa = new EditText(this);
        edtMoTa.setHint("Mô tả lộ trình (VD: Dành cho nghiên cứu & thi Olympic)");
        layout.addView(edtMoTa);

        if (index >= 0) {
            edtTen.setText(KhoDuLieu.dsMucDo.get(index).ten);
            edtMoTa.setText(KhoDuLieu.dsMucDo.get(index).moTa);
        }

        new AlertDialog.Builder(this)
                .setTitle(index < 0 ? "Thêm mức độ học" : "Sửa thông tin mức độ")
                .setView(layout)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tenMoi = edtTen.getText().toString().trim();
                    String moTaMoi = edtMoTa.getText().toString().trim();
                    if (!tenMoi.isEmpty()) {
                        if (moTaMoi.isEmpty()) moTaMoi = "Lộ trình học tập & tài liệu chọn lọc";
                        if (index < 0) {
                            KhoDuLieu.dsMucDo.add(new KhoDuLieu.ThongTinMuc(tenMoi, moTaMoi));
                            Toast.makeText(this, "Đã thêm mức độ: " + tenMoi, Toast.LENGTH_SHORT).show();
                        } else {
                            String tenCu = KhoDuLieu.dsMucDo.get(index).ten;
                            KhoDuLieu.dsMucDo.get(index).ten = tenMoi;
                            KhoDuLieu.dsMucDo.get(index).moTa = moTaMoi;
                            KhoDuLieu.capNhatTenMucDoDongBo(tenCu, tenMoi);
                            Toast.makeText(this, "Đã sửa thành: " + tenMoi, Toast.LENGTH_SHORT).show();
                        }
                        capNhatHienThiMucDo();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
