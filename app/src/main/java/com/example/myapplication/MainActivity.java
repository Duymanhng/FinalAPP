package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

import com.example.myapplication.utils.KhoDuLieu;
import com.example.myapplication.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FrameLayout btnAvatar;
    private TextView tvAvatarChuCai, tvTen;
    private ImageButton btnThongBao, btnQr;
    private EditText edtTimKiem;
    private ConstraintLayout thanhTienDo, theCntt, theToan, theNgoaiNgu, theKinhTe;
    private LinearLayout mucTongQuan, mucHocLieu, mucLichDoc, mucDaLuu;
    private FloatingActionButton nutThemLinhVuc;
    private LinearLayout khungLinhVucThemMoi;

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        anhXaView();
        capNhatHienThiLinhVuc();
        thietLapSuKien();

        hienThiDialogChonDangNhap();
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatHienThiLinhVuc();
    }

    private void anhXaView() {
        btnAvatar = findViewById(R.id.btnAvatar);
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        tvTen = findViewById(R.id.tvten);
        btnThongBao = findViewById(R.id.btnthongbao);
        btnQr = findViewById(R.id.btnqr);
        edtTimKiem = findViewById(R.id.edttimkiem);

        thanhTienDo = findViewById(R.id.thanhtiendo);
        theCntt = findViewById(R.id.thecntt);
        theToan = findViewById(R.id.thetoan);
        theNgoaiNgu = findViewById(R.id.thengoaingu);
        theKinhTe = findViewById(R.id.thekinhte);

        mucTongQuan = findViewById(R.id.muctongquan);
        mucHocLieu = findViewById(R.id.muchoclieu);
        mucLichDoc = findViewById(R.id.muclichdoc);
        mucDaLuu = findViewById(R.id.mucdaluu);

        nutThemLinhVuc = findViewById(R.id.nutthemlinhvuc);
    }

    private void hienThiDialogChonDangNhap() {
        String[] vaiTro = {
                "Đăng nhập quyền Quản trị viên (ADMIN)",
                "Đăng nhập quyền Sinh viên (USER)"
        };
        new AlertDialog.Builder(this)
                .setTitle("Đăng nhập hệ thống EduTier")
                .setCancelable(false)
                .setItems(vaiTro, (dialog, which) -> {
                    if (which == 0) {
                        session.createLoginSession("admin_01", "ADMIN");
                        Toast.makeText(this, "Đã đăng nhập quyền ADMIN", Toast.LENGTH_SHORT).show();
                    } else {
                        session.createLoginSession("user_01", "USER");
                        Toast.makeText(this, "Đã đăng nhập quyền USER", Toast.LENGTH_SHORT).show();
                    }
                    capNhatGiaoDienNguoiDung();
                })
                .show();
    }

    private void capNhatGiaoDienNguoiDung() {
        if (session.isAdmin()) {
            tvTen.setText("Quản trị viên (Admin)");
            tvAvatarChuCai.setText("A");
        } else {
            tvTen.setText("Sinh viên (User)");
            tvAvatarChuCai.setText("U");
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void capNhatHienThiLinhVuc() {
        TextView tvtonglinhvuc = findViewById(R.id.tvtonglinhvuc);
        if (tvtonglinhvuc != null) {
            tvtonglinhvuc.setText(KhoDuLieu.dsLinhVuc.size() + " lĩnh vực");
        }

        ConstraintLayout[] cacTheCoDinh = {theCntt, theToan, theNgoaiNgu, theKinhTe};
        for (int i = 0; i < cacTheCoDinh.length; i++) {
            if (i < KhoDuLieu.dsLinhVuc.size()) {
                cacTheCoDinh[i].setVisibility(View.VISIBLE);
                capNhatThongTinTrenTheCoDinh(cacTheCoDinh[i], KhoDuLieu.dsLinhVuc.get(i));
            } else {
                cacTheCoDinh[i].setVisibility(View.GONE);
            }
        }

        if (khungLinhVucThemMoi == null && theKinhTe != null && theKinhTe.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) theKinhTe.getParent();
            khungLinhVucThemMoi = new LinearLayout(this);
            khungLinhVucThemMoi.setId(View.generateViewId());
            khungLinhVucThemMoi.setOrientation(LinearLayout.VERTICAL);

            if (parent instanceof ConstraintLayout) {
                ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                        0,
                        ConstraintLayout.LayoutParams.WRAP_CONTENT
                );
                params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
                params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
                params.topToBottom = R.id.thekinhte;
                params.topMargin = dpToPx(12);
                khungLinhVucThemMoi.setLayoutParams(params);
                parent.addView(khungLinhVucThemMoi);

                // Đẩy toàn bộ bảng Lịch học bên dưới xuống dưới khung mới
                int idNeoCuoi = khungLinhVucThemMoi.getId();
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == khungLinhVucThemMoi || child == theKinhTe || child == theNgoaiNgu || child == theToan || child == theCntt) {
                        continue;
                    }
                    ViewGroup.LayoutParams lp = child.getLayoutParams();
                    if (lp instanceof ConstraintLayout.LayoutParams) {
                        ConstraintLayout.LayoutParams clp = (ConstraintLayout.LayoutParams) lp;
                        if (clp.topToBottom == R.id.thekinhte || clp.topToBottom == R.id.thengoaingu) {
                            clp.topToBottom = idNeoCuoi;
                            child.setLayoutParams(clp);
                        }
                    }
                }
            } else {
                int viTriKinhTe = parent.indexOfChild(theKinhTe);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                params.setMargins(0, dpToPx(12), 0, dpToPx(4));
                khungLinhVucThemMoi.setLayoutParams(params);
                parent.addView(khungLinhVucThemMoi, viTriKinhTe + 1);
            }
        }

        if (khungLinhVucThemMoi != null) {
            khungLinhVucThemMoi.removeAllViews();
            if (KhoDuLieu.dsLinhVuc.size() <= 4) {
                khungLinhVucThemMoi.setVisibility(View.GONE);
            } else {
                khungLinhVucThemMoi.setVisibility(View.VISIBLE);
            }

            // Vẽ dạng lưới 2 cột (2 lĩnh vực / 1 hàng) từ phần tử thứ 5 trở đi
            for (int i = 4; i < KhoDuLieu.dsLinhVuc.size(); i += 2) {
                LinearLayout hangNgang = new LinearLayout(this);
                hangNgang.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                rowParams.bottomMargin = dpToPx(12);
                hangNgang.setLayoutParams(rowParams);

                // Cột 1 (bên trái)
                View theTrai = taoTheCotDoi(i, true);
                hangNgang.addView(theTrai);

                // Cột 2 (bên phải - nếu còn phần tử tiếp theo thì vẽ thẻ, nếu lẻ thì chèn ô trống giữ đúng 1/2 chiều rộng)
                if (i + 1 < KhoDuLieu.dsLinhVuc.size()) {
                    View thePhai = taoTheCotDoi(i + 1, false);
                    hangNgang.addView(thePhai);
                } else {
                    View oTrong = new View(this);
                    LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            1f
                    );
                    emptyParams.leftMargin = dpToPx(6);
                    oTrong.setLayoutParams(emptyParams);
                    hangNgang.addView(oTrong);
                }

                khungLinhVucThemMoi.addView(hangNgang);
            }
        }
    }

    // Tạo thẻ Lĩnh vực đồng bộ 100% kiểu dáng với các thẻ mặc định (CNTT, Toán, Ngoại ngữ, Kinh tế)
    private ConstraintLayout taoTheCotDoi(final int index, boolean laCotTrai) {
        KhoDuLieu.ThongTinMuc lv = KhoDuLieu.dsLinhVuc.get(index);
        int tongHocLieu = KhoDuLieu.demHocLieuTheoLinhVuc(lv.ten);
        int daLuu = 0;
        for (com.example.myapplication.models.HocLieu hl : KhoDuLieu.dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(lv.ten) && hl.isYeuThich()) {
                daLuu++;
            }
        }
        int phanTram = tongHocLieu > 0 ? Math.round((daLuu * 100f) / tongHocLieu) : 0;

        ConstraintLayout card = new ConstraintLayout(this);
        card.setBackgroundResource(R.drawable.bg_card_rounded);
        card.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
        card.setElevation(2f);
        card.setClickable(true);
        card.setFocusable(true);
        card.setLongClickable(true);

        TypedValue outValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, outValue, true);
        card.setForeground(ContextCompat.getDrawable(this, outValue.resourceId));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
        );
        if (laCotTrai) {
            cardParams.rightMargin = dpToPx(6);
        } else {
            cardParams.leftMargin = dpToPx(6);
        }
        card.setLayoutParams(cardParams);

        // Bảng màu & Icon xoay vòng đồng bộ giao diện mẫu (CNTT, Toán, Ngoại ngữ, Kinh tế)
        int[] colorSoftRes = {R.color.primary_soft, R.color.amber_soft, R.color.teal_soft, R.color.rose_soft};
        int[] colorMainRes = {R.color.primary, R.color.amber, R.color.teal, R.color.rose};
        int[] iconResList = {R.drawable.ic_code, R.drawable.ic_functions, R.drawable.ic_langue, R.drawable.ic_bar_chart};

        int colorSoft = ContextCompat.getColor(this, colorSoftRes[index % 4]);
        int colorMain = ContextCompat.getColor(this, colorMainRes[index % 4]);
        int iconRes = iconResList[index % 4];

        // 1. Icon đại diện trong khung bo tròn 12dp (40dp x 40dp)
        ImageView imgLogo = new ImageView(this);
        int imgId = View.generateViewId();
        imgLogo.setId(imgId);
        imgLogo.setImageResource(iconRes);
        imgLogo.setBackgroundResource(R.drawable.bg_rounded_12);
        imgLogo.setBackgroundTintList(ColorStateList.valueOf(colorSoft));
        imgLogo.setImageTintList(ColorStateList.valueOf(colorMain));
        imgLogo.setPadding(dpToPx(9), dpToPx(9), dpToPx(9), dpToPx(9));

        ConstraintLayout.LayoutParams logoParams = new ConstraintLayout.LayoutParams(dpToPx(40), dpToPx(40));
        logoParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        logoParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        imgLogo.setLayoutParams(logoParams);
        card.addView(imgLogo);

        // 2. Tiêu đề Lĩnh vực (15sp, đậm)
        TextView tvTitle = new TextView(this);
        int titleId = View.generateViewId();
        tvTitle.setId(titleId);
        tvTitle.setText(lv.ten);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvTitle.setMaxLines(1);
        tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);

        ConstraintLayout.LayoutParams titleParams = new ConstraintLayout.LayoutParams(
                0, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        titleParams.startToEnd = imgId;
        titleParams.topToTop = imgId;
        titleParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        titleParams.leftMargin = dpToPx(10);
        tvTitle.setLayoutParams(titleParams);
        card.addView(tvTitle);

        // 3. Mô tả phụ Lĩnh vực (12sp, màu phụ)
        TextView tvSub = new TextView(this);
        int subId = View.generateViewId();
        tvSub.setId(subId);
        tvSub.setText(lv.moTa);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvSub.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        tvSub.setMaxLines(1);
        tvSub.setEllipsize(android.text.TextUtils.TruncateAt.END);

        ConstraintLayout.LayoutParams subParams = new ConstraintLayout.LayoutParams(
                0, ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        subParams.startToEnd = imgId;
        subParams.topToBottom = titleId;
        subParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        subParams.leftMargin = dpToPx(10);
        subParams.topMargin = dpToPx(2);
        tvSub.setLayoutParams(subParams);
        card.addView(tvSub);

        // 4. Thanh tiến trình dưới đáy thẻ (cao 6dp, marginTop 14dp)
        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        pb.setProgress(phanTram);
        pb.setProgressDrawable(ContextCompat.getDrawable(this, R.drawable.progress_horizontal_primary));
        pb.setProgressTintList(ColorStateList.valueOf(colorMain));

        ConstraintLayout.LayoutParams pbParams = new ConstraintLayout.LayoutParams(
                0, dpToPx(6)
        );
        pbParams.topToBottom = imgId;
        pbParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        pbParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        pbParams.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        pbParams.topMargin = dpToPx(14);
        pb.setLayoutParams(pbParams);
        card.addView(pb);

        card.setOnClickListener(v -> {
            Intent intent = new Intent(this, MucDoActivity.class);
            intent.putExtra("LINH_VUC", lv.ten);
            intent.putExtra("TEN_LINH_VUC_DAY_DU", lv.ten);
            startActivity(intent);
        });

        card.setOnLongClickListener(v -> {
            moMenuSuaXoaLinhVuc(index);
            return true;
        });

        return card;
    }

    private void capNhatThongTinTrenTheCoDinh(ViewGroup container, KhoDuLieu.ThongTinMuc info) {
        List<TextView> allTextViews = new ArrayList<>();
        thuThapTextViewVaBoChanClick(container, allTextViews);
        if (allTextViews.size() == 1) {
            allTextViews.get(0).setText(info.ten);
        } else if (allTextViews.size() >= 2) {
            TextView tvTitle = allTextViews.get(0);
            for (TextView tv : allTextViews) {
                if (tv.getTextSize() > tvTitle.getTextSize()) {
                    tvTitle = tv;
                }
            }
            tvTitle.setText(info.ten);
            for (TextView tv : allTextViews) {
                if (tv != tvTitle) {
                    tv.setText(info.moTa);
                    break;
                }
            }
        }

        int tongHocLieu = KhoDuLieu.demHocLieuTheoLinhVuc(info.ten);
        int daLuu = 0;
        for (com.example.myapplication.models.HocLieu hl : KhoDuLieu.dsHocLieu) {
            if (hl.getLinhVuc().equalsIgnoreCase(info.ten) && hl.isYeuThich()) {
                daLuu++;
            }
        }
        int phanTram = tongHocLieu > 0 ? Math.round((daLuu * 100f) / tongHocLieu) : 0;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child instanceof ProgressBar) {
                ((ProgressBar) child).setProgress(phanTram);
            }
        }
    }

    private void thuThapTextViewVaBoChanClick(ViewGroup group, List<TextView> outList) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            child.setClickable(false);
            child.setLongClickable(false);
            if (child instanceof TextView) {
                outList.add((TextView) child);
            } else if (child instanceof ViewGroup) {
                thuThapTextViewVaBoChanClick((ViewGroup) child, outList);
            }
        }
    }

    private void thietLapSuKien() {
        if (nutThemLinhVuc != null) {
            nutThemLinhVuc.setOnClickListener(v -> hienThiDialogThemSuaLinhVuc(-1));
        }

        ConstraintLayout[] cacThe = {theCntt, theToan, theNgoaiNgu, theKinhTe};
        for (int i = 0; i < cacThe.length; i++) {
            final int index = i;
            cacThe[i].setClickable(true);
            cacThe[i].setLongClickable(true);

            cacThe[i].setOnClickListener(v -> {
                if (index < KhoDuLieu.dsLinhVuc.size()) {
                    String tenLv = KhoDuLieu.dsLinhVuc.get(index).ten;
                    Intent intent = new Intent(this, MucDoActivity.class);
                    intent.putExtra("LINH_VUC", tenLv);
                    intent.putExtra("TEN_LINH_VUC_DAY_DU", tenLv);
                    startActivity(intent);
                }
            });

            cacThe[i].setOnLongClickListener(v -> {
                if (index < KhoDuLieu.dsLinhVuc.size()) {
                    moMenuSuaXoaLinhVuc(index);
                }
                return true;
            });
        }

        btnThongBao.setOnClickListener(v -> hienThiDialogThemSuaLinhVuc(-1));
        btnAvatar.setOnClickListener(v -> {
            String[] tuyChon = {
                    "Thêm lĩnh vực mới (Trang 1)",
                    "Đổi tài khoản / Đăng nhập lại (User / Admin)"
            };
            new AlertDialog.Builder(this)
                    .setTitle("Tùy chọn tài khoản & quản lý")
                    .setItems(tuyChon, (dialog, which) -> {
                        if (which == 0) hienThiDialogThemSuaLinhVuc(-1);
                        else hienThiDialogChonDangNhap();
                    })
                    .show();
        });

        thanhTienDo.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("LINH_VUC", "CNTT");
            intent.putExtra("MUC_DO", "Trung bình");
            startActivity(intent);
        });

        edtTimKiem.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
                intent.putExtra("LINH_VUC", "Tất cả");
                intent.putExtra("MUC_DO", "Tất cả");
                intent.putExtra("TU_KHOA_TIM_KIEM", edtTimKiem.getText().toString().trim());
                startActivity(intent);
                return true;
            }
            return false;
        });

        mucHocLieu.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("LINH_VUC", "Tất cả");
            intent.putExtra("MUC_DO", "Tất cả");
            startActivity(intent);
        });

        mucDaLuu.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("CHI_XEM_YEU_THICH", true);
            startActivity(intent);
        });
    }

    private void moMenuSuaXoaLinhVuc(int index) {
        String tenCu = KhoDuLieu.dsLinhVuc.get(index).ten;
        String[] menu = {"Sửa thông tin lĩnh vực", "Xóa lĩnh vực"};
        new AlertDialog.Builder(this)
                .setTitle("Lĩnh vực: " + tenCu)
                .setItems(menu, (dialog, which) -> {
                    if (which == 0) {
                        hienThiDialogThemSuaLinhVuc(index);
                    } else {
                        new AlertDialog.Builder(this)
                                .setTitle("Xác nhận xóa")
                                .setMessage("Bạn muốn xóa lĩnh vực \"" + tenCu + "\"?")
                                .setPositiveButton("Xóa", (d, w) -> {
                                    KhoDuLieu.dsLinhVuc.remove(index);
                                    capNhatHienThiLinhVuc();
                                    Toast.makeText(this, "Đã xóa lĩnh vực " + tenCu, Toast.LENGTH_SHORT).show();
                                })
                                .setNegativeButton("Hủy", null)
                                .show();
                    }
                })
                .show();
    }

    private void hienThiDialogThemSuaLinhVuc(int index) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        EditText edtTen = new EditText(this);
        edtTen.setHint("Tên lĩnh vực (VD: Thiết kế đồ họa)");
        layout.addView(edtTen);

        EditText edtMoTa = new EditText(this);
        edtMoTa.setHint("Mô tả ngắn (VD: UI/UX, Photoshop, Illustrator)");
        layout.addView(edtMoTa);

        if (index >= 0) {
            edtTen.setText(KhoDuLieu.dsLinhVuc.get(index).ten);
            edtMoTa.setText(KhoDuLieu.dsLinhVuc.get(index).moTa);
        }

        new AlertDialog.Builder(this)
                .setTitle(index < 0 ? "Thêm lĩnh vực đào tạo" : "Sửa thông tin lĩnh vực")
                .setView(layout)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String tenMoi = edtTen.getText().toString().trim();
                    String moTaMoi = edtMoTa.getText().toString().trim();
                    if (!tenMoi.isEmpty()) {
                        if (moTaMoi.isEmpty()) moTaMoi = "Chuyên ngành đào tạo & tài liệu tổng hợp";
                        if (index < 0) {
                            KhoDuLieu.dsLinhVuc.add(new KhoDuLieu.ThongTinMuc(tenMoi, moTaMoi));
                            Toast.makeText(this, "Đã thêm lĩnh vực: " + tenMoi, Toast.LENGTH_SHORT).show();
                        } else {
                            String tenCu = KhoDuLieu.dsLinhVuc.get(index).ten;
                            KhoDuLieu.dsLinhVuc.get(index).ten = tenMoi;
                            KhoDuLieu.dsLinhVuc.get(index).moTa = moTaMoi;
                            KhoDuLieu.capNhatTenLinhVucDongBo(tenCu, tenMoi);
                            Toast.makeText(this, "Đã sửa thành: " + tenMoi, Toast.LENGTH_SHORT).show();
                        }
                        capNhatHienThiLinhVuc();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
