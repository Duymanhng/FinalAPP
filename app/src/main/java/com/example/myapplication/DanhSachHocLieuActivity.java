package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myapplication.adapter.HocLieuAdapter;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.DieuHuongManHinh;

import java.util.HashMap;
import java.util.Map;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.example.myapplication.util.BaoCaoTienDoHelper;

public class DanhSachHocLieuActivity extends AppCompatActivity {

    public static final String PREFS_TIEN_DO = "edutier_tien_do_hoc_lieu";
    public static final String KEY_DS_HOAN_THANH = "ds_hoc_lieu_hoan_thanh";

    private ListView lvHocLieu;
    private HocLieuAdapter adapter;
    private DatabaseHelper db;
    private String userId = "khach";
    private final List<HocLieu> danhSachGoc = new ArrayList<>();
    private final List<HocLieu> danhSachHienThi = new ArrayList<>();

    private TextView tvChuThichSoLuong;
    private TextView tvLocTheLoai;
    private TextView tvSapXep;
    private EditText edtTimKiem;
    private FloatingActionButton fabThemHocLieu;

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";
    private boolean laQuanTri = false;
    private String linhVucLoc = null;
    private String mucDoLoc = null;
    private String theLoaiDangChon = "Tất cả";
    private boolean sapXepTheoDanhGia = true;

    private TextView tvTieuDePhu;
    private TextView tvTieuDeManHinh;
    private String linhVuc = "";
    private String mucDo = "";
    private String cheDoDanhSach = "";
    private String tuKhoaBanDau = "";
    private String dinhDangKey = "";
    private String dinhDangTen = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.danh_sach_hoc_lieu);
        apDungWindowInsets();

        Intent intent = getIntent();
        if (intent != null) {
            String extraVaiTro = intent.getStringExtra(DieuHuongManHinh.EXTRA_VAI_TRO);
            if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
                vaiTro = extraVaiTro.trim();
            }
            email = nonNull(intent.getStringExtra(DieuHuongManHinh.EXTRA_EMAIL));
            hoTen = nonNull(intent.getStringExtra(DieuHuongManHinh.EXTRA_HO_TEN));
            laQuanTri = "QUAN_TRI".equalsIgnoreCase(vaiTro);

            String extraLinhVuc = intent.getStringExtra(DieuHuongManHinh.EXTRA_LINH_VUC);
            if (extraLinhVuc != null) {
                linhVuc = extraLinhVuc.trim();
                linhVucLoc = linhVuc;
            }

            String extraMucDo = intent.getStringExtra(DieuHuongManHinh.EXTRA_MUC_DO);
            if (extraMucDo != null) {
                mucDo = extraMucDo.trim();
                mucDoLoc = mucDo;
            }

            String extraCheDo = intent.getStringExtra(DieuHuongManHinh.EXTRA_CHE_DO_DANH_SACH);
            if (extraCheDo != null) {
                cheDoDanhSach = extraCheDo.trim();
            }

            String extraTuKhoa = intent.getStringExtra(DieuHuongManHinh.EXTRA_TU_KHOA);
            if (extraTuKhoa != null) {
                tuKhoaBanDau = extraTuKhoa.trim();
            }
            String extraDinhDangKey = intent.getStringExtra("DINH_DANG_KEY");
            if (extraDinhDangKey != null) {
                dinhDangKey = extraDinhDangKey.trim();
            }
            String extraDinhDangTen = intent.getStringExtra("DINH_DANG_TEN");
            if (extraDinhDangTen != null) {
                dinhDangTen = extraDinhDangTen.trim();
            }
        }

        db = DatabaseHelper.getInstance(this);
        userId = DongBoFirebase.layUserIdHienTai(this);
        anhXaView();
        taiDuLieuTuSql();
        thietLapDanhSach();
        thietLapSuKien();

        String tuKhoa = getIntent().getStringExtra("TU_KHOA");
        if (tuKhoa != null && !tuKhoa.trim().isEmpty() && edtTimKiem != null) {
            edtTimKiem.setText(tuKhoa.trim());
        }
        if (!dinhDangKey.isEmpty() && !"ALL".equalsIgnoreCase(dinhDangKey)) {
            theLoaiDangChon = chuyenKeySangTheLoai(dinhDangKey);
            String nhanHienThi = !dinhDangTen.isEmpty() ? dinhDangTen : theLoaiDangChon;
            if (tvLocTheLoai != null) {
                tvLocTheLoai.setText("Thể loại: " + nhanHienThi);
            }
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText(nhanHienThi);
            }
        }

        apDungBoLoc();
    }

    @Override
    protected void onResume() {
        super.onResume();
        taiDuLieuTuSql();
        if (adapter != null) {
            adapter.setDsIdCuaToi(ThemSuaHocLieuActivity.layDanhSachIdCuaToi(this, userId));
        }
        apDungBoLoc();
    }

    private void moTrangCaNhan() {
        Intent intent = new Intent(DanhSachHocLieuActivity.this, TrangCaNhanActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        startActivity(intent);
    }

    private void anhXaView() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        if (btnQuayLai != null) {
            btnQuayLai.setOnClickListener(v -> finish());
        }

        ImageButton btnTuyChon = findViewById(R.id.nuttuychon);
        if (btnTuyChon != null) {
            btnTuyChon.setOnClickListener(v -> {
                PopupMenu menu = new PopupMenu(this, v);
                menu.getMenu().add("Trang cá nhân");
                menu.getMenu().add("Lịch đọc");
                menu.setOnMenuItemClickListener(item -> {
                    String title = item.getTitle() != null ? item.getTitle().toString() : "";
                    if ("Trang cá nhân".equals(title)) {
                        moTrangCaNhan();
                        return true;
                    } else if ("Lịch đọc".equals(title)) {
                        Intent intent = new Intent(DanhSachHocLieuActivity.this, LichDocActivity.class);
                        intent.putExtra("VAI_TRO", vaiTro);
                        intent.putExtra("EMAIL", email);
                        intent.putExtra("HO_TEN", hoTen);
                        startActivity(intent);
                        return true;
                    }
                    return false;
                });
                menu.show();
            });
        }

        tvTieuDePhu = findViewById(R.id.tieudephu);
        tvTieuDeManHinh = findViewById(R.id.tieudemanhinh);
        lvHocLieu = findViewById(R.id.danhsachhoclieu);
        tvChuThichSoLuong = findViewById(R.id.chuthichsoluong);
        tvLocTheLoai = findViewById(R.id.chuloctheloai);
        tvSapXep = findViewById(R.id.chusapxep);
        edtTimKiem = findViewById(R.id.onhaptimkiem);
        fabThemHocLieu = findViewById(R.id.nutthemhoclieu);

        if (fabThemHocLieu != null) {
            fabThemHocLieu.setVisibility(View.VISIBLE);
        }
        if (edtTimKiem != null && !tuKhoaBanDau.isEmpty()) {
            edtTimKiem.setText(tuKhoaBanDau);
        }
        capNhatTieuDeManHinh();
    }

    private void capNhatTieuDeManHinh() {
        if (DieuHuongManHinh.CHE_DO_DA_LUU.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText("");
                tvTieuDePhu.setVisibility(View.GONE);
            }
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Học liệu đã lưu");
        } else if (DieuHuongManHinh.CHE_DO_TAT_CA.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText("");
                tvTieuDePhu.setVisibility(View.GONE);
            }
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Tài liệu đọc");
        } else if (DieuHuongManHinh.CHE_DO_TIM_KIEM.equals(cheDoDanhSach)) {
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText("Kết quả tìm kiếm");
                tvTieuDePhu.setVisibility(View.VISIBLE);
            }
            if (tvTieuDeManHinh != null) tvTieuDeManHinh.setText("Tìm học liệu");
        } else if (!linhVuc.isEmpty() || !mucDo.isEmpty()) {
            String phu = linhVuc + (!linhVuc.isEmpty() && !mucDo.isEmpty() ? " · " : "") + mucDo;
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText(phu);
                tvTieuDePhu.setVisibility(View.VISIBLE);
            }
        } else {
            if (tvTieuDePhu != null) {
                tvTieuDePhu.setText("");
                tvTieuDePhu.setVisibility(View.GONE);
            }
        }
    }

    private void thietLapDanhSach() {
        adapter = new HocLieuAdapter(this, danhSachHienThi, laQuanTri, new HocLieuAdapter.OnHocLieuActionListener() {
            @Override
            public void onItemClick(HocLieu hocLieu, int position) {
                Intent intent = new Intent(DanhSachHocLieuActivity.this, ChiTietHocLieuActivity.class);
                intent.putExtra(DieuHuongManHinh.EXTRA_VAI_TRO, vaiTro);
                intent.putExtra(DieuHuongManHinh.EXTRA_EMAIL, email);
                intent.putExtra(DieuHuongManHinh.EXTRA_HO_TEN, hoTen);
                intent.putExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, hocLieu);
                startActivity(intent);
            }

            @Override
            public void onToggleYeuThich(HocLieu hocLieu, int position) {
                hocLieu.setYeuThich(!hocLieu.isYeuThich());
                TienDoCaNhan td = db.layTienDo(userId, hocLieu.getId());
                if (td == null) {
                    td = new TienDoCaNhan(userId, hocLieu.getId(), hocLieu.isYeuThich(), 0, "");
                } else {
                    td.setYeuThich(hocLieu.isYeuThich());
                }
                db.luuTienDo(td);
                DongBoFirebase.dayTienDoLenMay(DanhSachHocLieuActivity.this, td);
                if (DieuHuongManHinh.CHE_DO_DA_LUU.equals(cheDoDanhSach)) {
                    apDungBoLoc();
                } else {
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onSuaClick(HocLieu hocLieu, int position) {
                DieuHuongManHinh.moThemSuaHocLieu(DanhSachHocLieuActivity.this, hocLieu);
            }

            @Override
            public void onXoaClick(HocLieu hocLieu, int position) {
                new AlertDialog.Builder(DanhSachHocLieuActivity.this)
                        .setTitle("Xóa học liệu")
                        .setMessage("Bạn có chắc muốn xóa \"" + hocLieu.getTieuDe() + "\"?")
                        .setPositiveButton("Xóa", (d, w) -> {
                            db.xoaHocLieu(hocLieu.getId());
                            DongBoFirebase.xoaHocLieuTrenMay(DanhSachHocLieuActivity.this, hocLieu.getId());
                            danhSachGoc.remove(hocLieu);
                            apDungBoLoc();
                            capNhatVaLuuTienDoTheoMucDo(hocLieu.getLinhVuc(), hocLieu.getMucDo());
                            Toast.makeText(DanhSachHocLieuActivity.this, "Đã xóa học liệu", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });

        lvHocLieu.setAdapter(adapter);
        adapter.setDsIdCuaToi(ThemSuaHocLieuActivity.layDanhSachIdCuaToi(this, userId));
    }

    private void thietLapSuKien() {
        if (edtTimKiem != null) {
            edtTimKiem.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    apDungBoLoc();
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        View nutLoc = findViewById(R.id.nutloctheloai);
        if (nutLoc != null) {
            nutLoc.setOnClickListener(v -> {
                PopupMenu menu = new PopupMenu(this, v);
                String[] loaiOptions = {
                        "Tất cả",
                        "Giáo trình PDF",
                        "Slide bài giảng",
                        "Đề thi mẫu",
                        "Video",
                        "Source code"
                };
                for (String loai : loaiOptions) {
                    menu.getMenu().add(loai);
                }
                menu.setOnMenuItemClickListener(item -> {
                    String nhanChon = item.getTitle() != null ? item.getTitle().toString() : "Tất cả";
                    theLoaiDangChon = chuyenNhanSangTheLoaiHocLieu(nhanChon);
                    if (tvLocTheLoai != null) {
                        tvLocTheLoai.setText("Thể loại: " + nhanChon);
                    }
                    apDungBoLoc();
                    return true;
                });
                menu.show();
            });
        }

        View nutSapXep = findViewById(R.id.nutsapxep);
        if (nutSapXep != null) {
            nutSapXep.setOnClickListener(v -> {
                sapXepTheoDanhGia = !sapXepTheoDanhGia;
                if (tvSapXep != null) {
                    tvSapXep.setText(sapXepTheoDanhGia ? "Sắp xếp: Đánh giá" : "Sắp xếp: Tên A-Z");
                }
                apDungBoLoc();
            });
        }

        if (fabThemHocLieu != null) {
            fabThemHocLieu.setOnClickListener(v ->
                    DieuHuongManHinh.moThemSuaHocLieu(DanhSachHocLieuActivity.this, null)
            );
        }
    }

    private void apDungBoLoc() {
        String tuKhoa = edtTimKiem != null
                ? edtTimKiem.getText().toString().trim().toLowerCase(Locale.ROOT)
                : "";
        List<HocLieu> ketQua = new ArrayList<>();

        for (HocLieu hl : danhSachGoc) {
            boolean khopLinhVuc = linhVuc.isEmpty() || khopLinhVuc(hl.getLinhVuc(), linhVuc);
            boolean khopMucDo = mucDo.isEmpty()
                    || (hl.getMucDo() != null && hl.getMucDo().trim().equalsIgnoreCase(mucDo.trim()));
            boolean khopDaLuu = !DieuHuongManHinh.CHE_DO_DA_LUU.equals(cheDoDanhSach)
                    || hl.isYeuThich();
            boolean khopLoai = khopTheLoai(hl.getTheLoai(), theLoaiDangChon);
            boolean khopTuKhoa = tuKhoa.isEmpty()
                    || (hl.getTieuDe() != null && hl.getTieuDe().toLowerCase(Locale.ROOT).contains(tuKhoa));

            if (khopLinhVuc && khopMucDo && khopDaLuu && khopLoai && khopTuKhoa) {
                ketQua.add(hl);
            }
        }

        if (sapXepTheoDanhGia) {
            Collections.sort(ketQua, (a, b) -> Double.compare(b.getDiemDanhGia(), a.getDiemDanhGia()));
        } else {
            Collections.sort(ketQua, (a, b) -> {
                String tenA = a.getTieuDe() != null ? a.getTieuDe() : "";
                String tenB = b.getTieuDe() != null ? b.getTieuDe() : "";
                return tenA.compareToIgnoreCase(tenB);
            });
        }

        adapter.capNhatDanhSach(ketQua);
        StringBuilder moTa = new StringBuilder();
        moTa.append(ketQua.size()).append(" học liệu");
        if (linhVucLoc != null && !linhVucLoc.trim().isEmpty()) {
            moTa.append(" · ").append(linhVucLoc.trim());
        }
        if (mucDoLoc != null && !mucDoLoc.trim().isEmpty()) {
            moTa.append(" (").append(mucDoLoc.trim()).append(")");
        }
        if (laQuanTri) {
            moTa.append(" · Chế độ Quản trị viên");
        }
        if (tvChuThichSoLuong != null) {
            tvChuThichSoLuong.setText(moTa.toString());
        }
    }

    private void apDungWindowInsets() {
        View root = findViewById(R.id.danhSachRoot);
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

    private boolean khopLinhVuc(String itemLv, String targetLv) {
        if (targetLv == null || targetLv.trim().isEmpty()) return true;
        if (itemLv == null) return false;
        String item = itemLv.trim();
        String target = targetLv.trim();
        if (item.equalsIgnoreCase(target)) return true;
        return laNhomToan(item) && laNhomToan(target);
    }

    private boolean laNhomToan(String lv) {
        return "Toán".equalsIgnoreCase(lv)
                || "Toán học".equalsIgnoreCase(lv)
                || "Toán ứng dụng".equalsIgnoreCase(lv);
    }

    private boolean khopTheLoai(String theLoaiItem, String boLoc) {
        if ("Tất cả".equals(boLoc)) return true;
        if (theLoaiItem == null) return false;
        String item = theLoaiItem.trim().toLowerCase(Locale.ROOT);
        String loc = boLoc.trim().toLowerCase(Locale.ROOT);
        if (item.equals(loc)) return true;
        if ("pdf".equals(loc) && item.contains("pdf")) return true;
        return "slide".equals(loc) && (item.contains("slide") || item.contains("bài giảng"));
    }

    private void taiDuLieuTuSql() {
        danhSachGoc.clear();
        List<HocLieu> raw = (!linhVuc.isEmpty() || !mucDo.isEmpty())
                ? db.layDanhSachTheoLinhVucVaMucDo(linhVuc, mucDo)
                : db.layTatCaHocLieu();
        boolean laAdmin = "QUAN_TRI".equalsIgnoreCase(vaiTro != null ? vaiTro.trim() : "");
        Set<String> ownedIds = ThemSuaHocLieuActivity.layDanhSachIdCuaToi(this, userId);
        for (HocLieu hl : raw) {
            if (hl.getCongKhai() == 0 && !laAdmin) {
                boolean laCuaToi = (userId != null && !userId.isEmpty() && userId.equals(hl.getNguoiTaoId()))
                        || ownedIds.contains(hl.getId());
                if (!laCuaToi) continue;
            }
            danhSachGoc.add(hl);
        }
        Map<String, TienDoCaNhan> mapTienDo = new HashMap<>();
        for (TienDoCaNhan td : db.layTienDoTheoUser(userId)) {
            if (td.getHocLieuId() != null) {
                mapTienDo.put(td.getHocLieuId(), td);
            }
        }
        for (HocLieu hl : danhSachGoc) {
            TienDoCaNhan td = mapTienDo.get(hl.getId());
            if (td != null) {
                hl.setYeuThich(td.isYeuThich());
            } else {
                hl.setYeuThich(false);
            }
        }
    }

    private void capNhatVaLuuTienDoTheoMucDo(String targetLinhVuc, String targetMucDo) {
        if (targetLinhVuc == null || targetLinhVuc.trim().isEmpty()
                || targetMucDo == null || targetMucDo.trim().isEmpty()) {
            return;
        }

        String currentUserId = (userId != null && !userId.trim().isEmpty())
                ? userId.trim()
                : DongBoFirebase.layUserIdHienTai(this);

        SharedPreferences prefs = BaoCaoTienDoHelper.layPrefsHoanThanhTheoUser(this, currentUserId);
        String keyHoanThanh = BaoCaoTienDoHelper.layKeyHoanThanhTheoUser(currentUserId);
        Set<String> dsMaHoanThanh = new HashSet<>(
                prefs.getStringSet(keyHoanThanh, Collections.emptySet())
        );

        int tongSoBai = 0;
        int soBaiDaHoanThanh = 0;

        for (HocLieu hl : danhSachGoc) {
            boolean khopLv = khopLinhVuc(hl.getLinhVuc(), targetLinhVuc);
            boolean khopMd = hl.getMucDo() != null
                    && hl.getMucDo().trim().equalsIgnoreCase(targetMucDo.trim());
            if (khopLv && khopMd) {
                tongSoBai++;
                if (hl.getId() != null && dsMaHoanThanh.contains(hl.getId().trim())) {
                    soBaiDaHoanThanh++;
                }
            }
        }

        if (tongSoBai > 0) {
            MucDoActivity.luuTienDoHocLieu(
                    this,
                    targetLinhVuc.trim(),
                    targetMucDo.trim(),
                    soBaiDaHoanThanh,
                    tongSoBai
            );
        }
    }

    public static void chuyenTrangThaiHoanThanhHocLieu(
            Context context,
            HocLieu hocLieu,
            int tongSoBaiCuaMucDo,
            int soBaiDaHoanThanhHienTai
    ) {
        if (context == null || hocLieu == null
                || hocLieu.getId() == null || hocLieu.getId().trim().isEmpty()) {
            return;
        }

        String currentUserId = DongBoFirebase.layUserIdHienTai(context);
        SharedPreferences prefs = BaoCaoTienDoHelper.layPrefsHoanThanhTheoUser(context, currentUserId);
        String keyHoanThanh = BaoCaoTienDoHelper.layKeyHoanThanhTheoUser(currentUserId);
        Set<String> dsMaHoanThanh = new HashSet<>(
                prefs.getStringSet(keyHoanThanh, Collections.emptySet())
        );

        String ma = hocLieu.getId().trim();
        boolean daHoanThanh = dsMaHoanThanh.contains(ma);
        int soBaiMoi;

        if (daHoanThanh) {
            dsMaHoanThanh.remove(ma);
            soBaiMoi = Math.max(0, soBaiDaHoanThanhHienTai - 1);
            Toast.makeText(context, "Đã bỏ đánh dấu hoàn thành", Toast.LENGTH_SHORT).show();
        } else {
            dsMaHoanThanh.add(ma);
            soBaiMoi = soBaiDaHoanThanhHienTai + 1;
            Toast.makeText(context, "Đã đánh dấu hoàn thành học liệu", Toast.LENGTH_SHORT).show();
        }

        prefs.edit().putStringSet(keyHoanThanh, new HashSet<>(dsMaHoanThanh)).apply();

        if (hocLieu.getLinhVuc() != null && !hocLieu.getLinhVuc().trim().isEmpty()
                && hocLieu.getMucDo() != null && !hocLieu.getMucDo().trim().isEmpty()
                && tongSoBaiCuaMucDo > 0) {
            MucDoActivity.luuTienDoHocLieu(
                    context,
                    hocLieu.getLinhVuc().trim(),
                    hocLieu.getMucDo().trim(),
                    soBaiMoi,
                    tongSoBaiCuaMucDo
            );
        }
    }

    private String chuyenKeySangTheLoai(String key) {
        if (key == null || key.trim().isEmpty() || "ALL".equalsIgnoreCase(key.trim())) {
            return "Tất cả";
        }
        switch (key.trim().toUpperCase(Locale.ROOT)) {
            case "PDF":
                return "PDF";
            case "SLIDE":
                return "Slide";
            case "EXAM":
                return "Đề thi";
            case "VIDEO":
                return "Video";
            case "SOURCE_CODE":
                return "Mã nguồn";
            default:
                return "Tất cả";
        }
    }

    private String chuyenNhanSangTheLoaiHocLieu(String nhan) {
        if (nhan == null || nhan.trim().isEmpty() || "Tất cả".equalsIgnoreCase(nhan.trim())) {
            return "Tất cả";
        }
        switch (nhan.trim()) {
            case "Giáo trình PDF":
                return "PDF";
            case "Slide bài giảng":
                return "Slide";
            case "Đề thi mẫu":
                return "Đề thi";
            case "Video":
                return "Video";
            case "Source code":
                return "Mã nguồn";
            default:
                return nhan.trim();
        }
    }

    private static String nonNull(String value) {
        return value == null ? "" : value.trim();
    }
}