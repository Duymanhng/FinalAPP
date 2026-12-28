package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.XuLyAnhDaiDien;

import java.util.Locale;

public class ChinhSuaTrangCaNhanActivity extends AppCompatActivity {

    private EditText edtHoTen;
    private EditText edtEmail;
    private EditText edtSoDienThoai;
    private EditText edtMaSinhVien;
    private EditText edtKhoaHoc;
    private TextView tvAvatarChuCai;
    private ImageView imgAvatarCaNhan;
    private TextView tvChuyenNganhChon;
    private TextView tvGiaTriMucTieu;
    private SeekBar seekBarMucTieu;
    private TextView[] chipMucTieus;
    private TextView tvGiaTriGioNhac;
    private SeekBar seekBarGioNhac;
    private SwitchCompat swNhacHoc;
    private TextView[] chipGioNhacs;
    private CardView[] cardAvatarMacDinhs;
    private String[] keyAvatarMacDinhs;
    private boolean isAdmin = false;
    private String anhDaiDienBase64 = "";
    private float mucTieuTuanGio = 7.0f;
    private int gioNhacHoc = 20;
    private boolean nhacHocBatTat = true;

    private final ActivityResultLauncher<String> chonAnhLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                String base64 = XuLyAnhDaiDien.chuyenUriSangBase64(this, uri);
                if (!base64.isEmpty()) {
                    anhDaiDienBase64 = base64;
                    XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDienBase64);
                    capNhatVienChonAvatar(anhDaiDienBase64);
                } else {
                    Toast.makeText(this, "Không thể đọc ảnh đã chọn", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chinh_sua_trang_ca_nhan);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtEmail = findViewById(R.id.edtEmail);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtMaSinhVien = findViewById(R.id.edtMaSinhVien);
        edtKhoaHoc = findViewById(R.id.edtKhoaHoc);
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        imgAvatarCaNhan = findViewById(R.id.imgAvatarCaNhan);
        tvChuyenNganhChon = findViewById(R.id.tvChuyenNganhChon);
        tvGiaTriMucTieu = findViewById(R.id.tvGiaTriMucTieu);
        seekBarMucTieu = findViewById(R.id.seekBarMucTieu);
        tvGiaTriGioNhac = findViewById(R.id.tvGiaTriGioNhac);
        seekBarGioNhac = findViewById(R.id.seekBarGioNhac);
        swNhacHoc = findViewById(R.id.swNhacHoc);

        chipMucTieus = new TextView[]{
                findViewById(R.id.chipMucTieu3h),
                findViewById(R.id.chipMucTieu5h),
                findViewById(R.id.chipMucTieu7h),
                findViewById(R.id.chipMucTieu10h)
        };

        chipGioNhacs = new TextView[]{
                findViewById(R.id.chipGioNhac07h),
                findViewById(R.id.chipGioNhac12h),
                findViewById(R.id.chipGioNhac18h),
                findViewById(R.id.chipGioNhac20h)
        };

        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        isAdmin = getIntent().getBooleanExtra("IS_ADMIN", false)
                || "QUAN_TRI".equalsIgnoreCase(getIntent().getStringExtra("VAI_TRO"))
                || "QUAN_TRI".equalsIgnoreCase(prefs.getString("VAI_TRO", ""));

        String hoTen = nonEmpty(getIntent().getStringExtra("HO_TEN"), prefs.getString("HO_TEN", ""));
        String email = nonEmpty(getIntent().getStringExtra("EMAIL"), prefs.getString("EMAIL", ""));
        String soDienThoai = nonEmpty(getIntent().getStringExtra("SO_DIEN_THOAI"), prefs.getString("SO_DIEN_THOAI", ""));
        String maSinhVien = nonEmpty(getIntent().getStringExtra("MA_SINH_VIEN"), prefs.getString("MA_SINH_VIEN", ""));
        String khoaHoc = nonEmpty(getIntent().getStringExtra("KHOA_HOC"), prefs.getString("KHOA_HOC", ""));
        String chuyenNganh = nonEmpty(getIntent().getStringExtra("CHUYEN_NGANH"), prefs.getString("CHUYEN_NGANH", ""));

        edtHoTen.setText(hoTen);
        edtEmail.setText(email);
        edtEmail.setEnabled(false);
        edtSoDienThoai.setText(soDienThoai);
        edtMaSinhVien.setText(maSinhVien);
        edtKhoaHoc.setText(khoaHoc);
        tvChuyenNganhChon.setText(chuyenNganh);
        tvAvatarChuCai.setText(!hoTen.isEmpty() ? hoTen.substring(0, 1).toUpperCase(Locale.ROOT) : (isAdmin ? "QT" : "M"));

        CardView cardDefault = findViewById(R.id.cardAvatarMacDinh);
        CardView cardBear = findViewById(R.id.cardAvatarBear);
        CardView cardCat = findViewById(R.id.cardAvatarCat);
        CardView cardDog = findViewById(R.id.cardAvatarDog);
        CardView cardFox = findViewById(R.id.cardAvatarFox);
        CardView cardPo = findViewById(R.id.cardAvatarPo);
        CardView cardRabbit = findViewById(R.id.cardAvatarRabbit);
        CardView cardAdminNam = findViewById(R.id.cardAvatarAdminNam);
        CardView cardAdminNu = findViewById(R.id.cardAvatarAdminNu);
        CardView cardAdminDoctor = findViewById(R.id.cardAvatarAdminDoctor);
        CardView cardAdminFarmer = findViewById(R.id.cardAvatarAdminFarmer);
        CardView cardAdminFireman = findViewById(R.id.cardAvatarAdminFireman);
        CardView cardAdminPolice = findViewById(R.id.cardAvatarAdminPolice);
        CardView cardAdminTeacher = findViewById(R.id.cardAvatarAdminTeacher);
        CardView cardAdminWorker = findViewById(R.id.cardAvatarAdminWorker);

        if (isAdmin) {
            TextView tvTieuDe = findViewById(R.id.tvTieuDeChinhSua);
            if (tvTieuDe != null) tvTieuDe.setText("Chỉnh sửa hồ sơ QTV");

            View tvTieuDeSv = findViewById(R.id.tvTieuDeThongTinHocVien);
            View khungSv = findViewById(R.id.khungThongTinHocVien);
            View tvMucTieu = findViewById(R.id.khungMucTieuHocTap);
            View cardMucTieu = findViewById(R.id.cardMucTieuHocTap);
            View khungBaoMatAdmin = findViewById(R.id.khungBaoMatAdmin);
            View rowDoiMatKhauAdmin = findViewById(R.id.rowDoiMatKhauAdmin);

            if (tvTieuDeSv != null) tvTieuDeSv.setVisibility(View.GONE);
            if (khungSv != null) khungSv.setVisibility(View.GONE);
            if (tvMucTieu != null) tvMucTieu.setVisibility(View.GONE);
            if (cardMucTieu != null) cardMucTieu.setVisibility(View.GONE);
            if (khungBaoMatAdmin != null) khungBaoMatAdmin.setVisibility(View.VISIBLE);
            if (rowDoiMatKhauAdmin != null) {
                rowDoiMatKhauAdmin.setOnClickListener(v -> {
                    Intent intent = new Intent(ChinhSuaTrangCaNhanActivity.this, QuenMatKhauActivity.class);
                    intent.putExtra("EMAIL", edtEmail.getText().toString().trim());
                    intent.putExtra("CHE_DO_DOI_MAT_KHAU", true);
                    startActivity(intent);
                });
            }

            if (cardDefault != null) cardDefault.setVisibility(View.GONE);
            if (cardBear != null) cardBear.setVisibility(View.GONE);
            if (cardCat != null) cardCat.setVisibility(View.GONE);
            if (cardDog != null) cardDog.setVisibility(View.GONE);
            if (cardFox != null) cardFox.setVisibility(View.GONE);
            if (cardPo != null) cardPo.setVisibility(View.GONE);
            if (cardRabbit != null) cardRabbit.setVisibility(View.GONE);
            CardView[] cardAdmins = new CardView[]{
                    cardAdminNam, cardAdminNu, cardAdminDoctor, cardAdminFarmer,
                    cardAdminFireman, cardAdminPolice, cardAdminTeacher, cardAdminWorker
            };
            ImageView[] imgAdmins = new ImageView[]{
                    findViewById(R.id.imgAvatarAdminNam),
                    findViewById(R.id.imgAvatarAdminNu),
                    findViewById(R.id.imgAvatarAdminDoctor),
                    findViewById(R.id.imgAvatarAdminFarmer),
                    findViewById(R.id.imgAvatarAdminFireman),
                    findViewById(R.id.imgAvatarAdminPolice),
                    findViewById(R.id.imgAvatarAdminTeacher),
                    findViewById(R.id.imgAvatarAdminWorker)
            };
            int[] resAdmins = new int[]{
                    R.drawable.avatar_admin_nam,
                    R.drawable.avatar_admin_nu,
                    R.drawable.avatar_admin_doctor,
                    R.drawable.avatar_admin_farmer,
                    R.drawable.avatar_admin_fireman,
                    R.drawable.avatar_admin_police,
                    R.drawable.avatar_admin_teacher,
                    R.drawable.avatar_admin_worker
            };
            for (CardView card : cardAdmins) {
                if (card != null) card.setVisibility(View.VISIBLE);
            }
            napThumbnailAvatarAdmin(imgAdmins, resAdmins);

            cardAvatarMacDinhs = cardAdmins;
            keyAvatarMacDinhs = new String[]{
                    XuLyAnhDaiDien.AVATAR_ADMIN_NAM,
                    XuLyAnhDaiDien.AVATAR_ADMIN_NU,
                    XuLyAnhDaiDien.AVATAR_ADMIN_DOCTOR,
                    XuLyAnhDaiDien.AVATAR_ADMIN_FARMER,
                    XuLyAnhDaiDien.AVATAR_ADMIN_FIREMAN,
                    XuLyAnhDaiDien.AVATAR_ADMIN_POLICE,
                    XuLyAnhDaiDien.AVATAR_ADMIN_TEACHER,
                    XuLyAnhDaiDien.AVATAR_ADMIN_WORKER
            };
        } else {
            cardAvatarMacDinhs = new CardView[]{
                    cardDefault, cardBear, cardCat, cardDog, cardFox, cardPo, cardRabbit
            };
            keyAvatarMacDinhs = new String[]{
                    XuLyAnhDaiDien.AVATAR_DEFAULT,
                    XuLyAnhDaiDien.AVATAR_BEAR,
                    XuLyAnhDaiDien.AVATAR_CAT,
                    XuLyAnhDaiDien.AVATAR_DOG,
                    XuLyAnhDaiDien.AVATAR_FOX,
                    XuLyAnhDaiDien.AVATAR_PO,
                    XuLyAnhDaiDien.AVATAR_RABBIT
            };
        }

        TaiKhoan tkHienTai = DatabaseHelper.getInstance(this).layTaiKhoanTheoId(DongBoFirebase.chuanHoaUserId(email));
        if (tkHienTai != null && tkHienTai.getAnhDaiDien() != null && !tkHienTai.getAnhDaiDien().isEmpty()) {
            anhDaiDienBase64 = tkHienTai.getAnhDaiDien();
        } else {
            anhDaiDienBase64 = prefs.getString(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN, "");
        }
        if (isAdmin && (anhDaiDienBase64 == null || anhDaiDienBase64.trim().isEmpty())) {
            anhDaiDienBase64 = XuLyAnhDaiDien.AVATAR_ADMIN_NAM;
        }
        XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDienBase64);
        thietLapChonAvatarMacDinh();
        capNhatVienChonAvatar(anhDaiDienBase64);

        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());
        findViewById(R.id.btnHuy).setOnClickListener(v -> finish());

        View.OnClickListener moBoChonAnh = v -> chonAnhLauncher.launch("image/*");
        findViewById(R.id.btnDoiAnhDaiDien).setOnClickListener(moBoChonAnh);
        View khungDoiAvatar = findViewById(R.id.khungDoiAvatar);
        if (khungDoiAvatar != null) {
            khungDoiAvatar.setOnClickListener(moBoChonAnh);
        }

        findViewById(R.id.btnChonChuyenNganh).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] dsNganh = {"Công nghệ thông tin", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
            for (String nganh : dsNganh) {
                menu.getMenu().add(nganh);
            }
            menu.setOnMenuItemClickListener(item -> {
                tvChuyenNganhChon.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        findViewById(R.id.chipMucTieu3h).setOnClickListener(v -> capNhatMucTieuTuDo(3.0f, true));
        findViewById(R.id.chipMucTieu5h).setOnClickListener(v -> capNhatMucTieuTuDo(5.0f, true));
        findViewById(R.id.chipMucTieu7h).setOnClickListener(v -> capNhatMucTieuTuDo(7.0f, true));
        findViewById(R.id.chipMucTieu10h).setOnClickListener(v -> capNhatMucTieuTuDo(10.0f, true));

        findViewById(R.id.chipGioNhac07h).setOnClickListener(v -> capNhatGioNhacTuDo(7, true));
        findViewById(R.id.chipGioNhac12h).setOnClickListener(v -> capNhatGioNhacTuDo(12, true));
        findViewById(R.id.chipGioNhac18h).setOnClickListener(v -> capNhatGioNhacTuDo(18, true));
        findViewById(R.id.chipGioNhac20h).setOnClickListener(v -> capNhatGioNhacTuDo(20, true));

        if (seekBarGioNhac != null) {
            seekBarGioNhac.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        int gio = progress + 1;
                        capNhatGioNhacTuDo(gio, false);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        if (seekBarMucTieu != null) {
            seekBarMucTieu.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        float gio = 1.0f + progress * 0.5f;
                        capNhatMucTieuTuDo(gio, false);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });
        }

        try {
            mucTieuTuanGio = prefs.getFloat("MUC_TIEU_TUAN_GIO", 7.0f);
        } catch (ClassCastException e) {
            mucTieuTuanGio = (float) prefs.getInt("MUC_TIEU_TUAN_GIO", 7);
        }
        capNhatMucTieuTuDo(mucTieuTuanGio, true);

        gioNhacHoc = prefs.getInt("GIO_NHAC_HOC", 20);
        nhacHocBatTat = prefs.getBoolean("NHAC_HOC_BAT_TAT", true);
        capNhatGioNhacTuDo(gioNhacHoc, true);
        if (swNhacHoc != null) {
            swNhacHoc.setChecked(nhacHocBatTat);
        }

        if (getIntent().getBooleanExtra("SCROLL_TO_MUC_TIEU", false)) {
            android.widget.ScrollView scrollView = findViewById(R.id.scrollChinhSua);
            View targetView = findViewById(R.id.khungMucTieuHocTap);
            if (scrollView != null && targetView != null) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, targetView.getTop()));
            }
        }

        if (getIntent().getBooleanExtra("SCROLL_TO_NHAC_HOC", false)) {
            android.widget.ScrollView scrollView = findViewById(R.id.scrollChinhSua);
            View targetView = findViewById(R.id.khungThongBaoNhacHoc);
            if (scrollView != null && targetView != null) {
                scrollView.post(() -> scrollView.smoothScrollTo(0, targetView.getTop()));
            }
        }

        findViewById(R.id.btnLuuThayDoi).setOnClickListener(v -> {
            String tenMoi = edtHoTen.getText().toString().trim();
            String emailMoi = edtEmail.getText().toString().trim();
            String sdtMoi = edtSoDienThoai.getText().toString().trim();
            String msvMoi = edtMaSinhVien.getText().toString().trim();
            String khoaHocMoi = edtKhoaHoc.getText().toString().trim();
            String chuyenNganhMoi = tvChuyenNganhChon.getText().toString().trim();

            if (tenMoi.isEmpty()) {
                edtHoTen.setError("Vui lòng nhập họ và tên");
                edtHoTen.requestFocus();
                return;
            }
            if (emailMoi.isEmpty()) {
                edtEmail.setError("Vui lòng nhập email");
                edtEmail.requestFocus();
                return;
            }

            String userId = DongBoFirebase.chuanHoaUserId(emailMoi);

            DatabaseHelper db = DatabaseHelper.getInstance(this);
            TaiKhoan tk = db.layTaiKhoanTheoId(userId);
            String vaiTroLuu = isAdmin ? "QUAN_TRI" : prefs.getString("VAI_TRO", "SINH_VIEN");
            if (tk == null) {
                tk = new TaiKhoan(userId, tenMoi, emailMoi, "", vaiTroLuu,
                        isAdmin ? "" : khoaHocMoi, isAdmin ? "" : chuyenNganhMoi);
            } else {
                tk.setHoTen(tenMoi);
                tk.setEmail(emailMoi);
                if (!isAdmin) {
                    tk.setLop(khoaHocMoi);
                    tk.setTruong(chuyenNganhMoi);
                }
            }
            if (!anhDaiDienBase64.isEmpty()) {
                tk.setAnhDaiDien(anhDaiDienBase64);
            }
            tk.setCapNhatLuc(System.currentTimeMillis());
            db.luuTaiKhoan(tk);
            DongBoFirebase.dayTaiKhoanLenMay(this, tk);

            nhacHocBatTat = swNhacHoc != null && swNhacHoc.isChecked();

            SharedPreferences.Editor editor = prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("HO_TEN", tenMoi)
                    .putString("EMAIL", emailMoi)
                    .putString("SO_DIEN_THOAI", sdtMoi);
            if (!isAdmin) {
                editor.putString("MA_SINH_VIEN", msvMoi)
                        .putString("KHOA_HOC", khoaHocMoi)
                        .putString("CHUYEN_NGANH", chuyenNganhMoi)
                        .putFloat("MUC_TIEU_TUAN_GIO", mucTieuTuanGio)
                        .putInt("GIO_NHAC_HOC", gioNhacHoc)
                        .putBoolean("NHAC_HOC_BAT_TAT", nhacHocBatTat)
                        .putBoolean("DA_CHINH_MUC_TIEU_TUAN", true);
            }
            if (!anhDaiDienBase64.isEmpty()) {
                editor.putString(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN, anhDaiDienBase64);
            }
            editor.apply();

            Intent resultIntent = new Intent();
            resultIntent.putExtra("HO_TEN", tenMoi);
            resultIntent.putExtra("EMAIL", emailMoi);
            resultIntent.putExtra("MA_SINH_VIEN", msvMoi);
            resultIntent.putExtra("SO_DIEN_THOAI", sdtMoi);
            resultIntent.putExtra("KHOA_HOC", khoaHocMoi);
            resultIntent.putExtra("CHUYEN_NGANH", chuyenNganhMoi);
            if (!anhDaiDienBase64.isEmpty()) {
                resultIntent.putExtra(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN, anhDaiDienBase64);
            }
            setResult(RESULT_OK, resultIntent);

            Toast.makeText(this, "Đã lưu thay đổi hồ sơ", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void capNhatMucTieuTuDo(float gio, boolean updateSeekBar) {
        if (gio < 1.0f) gio = 1.0f;
        if (gio > 20.0f) gio = 20.0f;
        mucTieuTuanGio = gio;
        if (tvGiaTriMucTieu != null) {
            String text = String.format(Locale.ROOT, "%.1f giờ", gio).replace(".0", "");
            tvGiaTriMucTieu.setText(text);
        }
        if (updateSeekBar && seekBarMucTieu != null) {
            int progress = Math.round((gio - 1.0f) / 0.5f);
            seekBarMucTieu.setProgress(progress);
        }

        TextView matchingChip = null;
        if (gio == 3.0f) matchingChip = findViewById(R.id.chipMucTieu3h);
        else if (gio == 5.0f) matchingChip = findViewById(R.id.chipMucTieu5h);
        else if (gio == 7.0f) matchingChip = findViewById(R.id.chipMucTieu7h);
        else if (gio == 10.0f) matchingChip = findViewById(R.id.chipMucTieu10h);

        for (TextView chip : chipMucTieus) {
            boolean dangChon = chip == matchingChip;
            chip.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
            chip.setTextColor(ContextCompat.getColor(
                    this,
                    dangChon ? R.color.primary : R.color.text_body
            ));
        }
    }

    private void capNhatGioNhacTuDo(int gio, boolean updateSeekBar) {
        if (gio < 1) gio = 1;
        if (gio > 24) gio = 24;
        gioNhacHoc = gio;
        if (tvGiaTriGioNhac != null) {
            tvGiaTriGioNhac.setText(String.format(Locale.ROOT, "%02d:00", gio));
        }
        if (updateSeekBar && seekBarGioNhac != null) {
            seekBarGioNhac.setProgress(gio - 1);
        }

        TextView matchingChip = null;
        if (gio == 7) matchingChip = findViewById(R.id.chipGioNhac07h);
        else if (gio == 12) matchingChip = findViewById(R.id.chipGioNhac12h);
        else if (gio == 18) matchingChip = findViewById(R.id.chipGioNhac18h);
        else if (gio == 20) matchingChip = findViewById(R.id.chipGioNhac20h);

        if (chipGioNhacs != null) {
            for (TextView chip : chipGioNhacs) {
                if (chip == null) continue;
                boolean dangChon = chip == matchingChip;
                chip.setBackgroundResource(dangChon ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
                chip.setTextColor(ContextCompat.getColor(
                        this,
                        dangChon ? R.color.primary : R.color.text_body
                ));
            }
        }
    }

    private void napThumbnailAvatarAdmin(ImageView[] imgViews, int[] resIds) {
        if (imgViews == null || resIds == null) return;
        int thumbPx = Math.max(96, Math.round(54 * getResources().getDisplayMetrics().density));
        android.content.res.Resources res = getResources();
        new Thread(() -> {
            for (int i = 0; i < imgViews.length && i < resIds.length; i++) {
                ImageView iv = imgViews[i];
                int resId = resIds[i];
                if (iv == null || resId == 0) continue;
                android.graphics.Bitmap bm = XuLyAnhDaiDien.giaiMaDrawableThuNho(res, resId, thumbPx);
                if (bm == null) continue;
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        iv.setImageBitmap(bm);
                    }
                });
            }
        }).start();
    }

    private void thietLapChonAvatarMacDinh() {
        if (cardAvatarMacDinhs == null) return;
        for (int i = 0; i < cardAvatarMacDinhs.length && i < keyAvatarMacDinhs.length; i++) {
            CardView card = cardAvatarMacDinhs[i];
            String key = keyAvatarMacDinhs[i];
            if (card != null) {
                card.setOnClickListener(v -> {
                    anhDaiDienBase64 = key;
                    XuLyAnhDaiDien.hienThiAvatar(imgAvatarCaNhan, tvAvatarChuCai, anhDaiDienBase64);
                    capNhatVienChonAvatar(anhDaiDienBase64);
                });
            }
        }
    }

    private void capNhatVienChonAvatar(String avatarHienTai) {
        if (cardAvatarMacDinhs == null) return;
        String keyDangChon = "";
        if (avatarHienTai == null || avatarHienTai.trim().isEmpty()) {
            keyDangChon = isAdmin ? XuLyAnhDaiDien.AVATAR_ADMIN_NAM : XuLyAnhDaiDien.AVATAR_DEFAULT;
        } else {
            keyDangChon = XuLyAnhDaiDien.chuanHoaKeyAvatarMacDinh(avatarHienTai);
        }
        int mauVienChon = ContextCompat.getColor(this, R.color.primary);
        int mauVienMacDinh = ContextCompat.getColor(this, R.color.border_subtle);
        for (int i = 0; i < cardAvatarMacDinhs.length && i < keyAvatarMacDinhs.length; i++) {
            CardView card = cardAvatarMacDinhs[i];
            if (card != null) {
                boolean dangChon = keyAvatarMacDinhs[i].equals(keyDangChon);
                card.setCardBackgroundColor(dangChon ? mauVienChon : mauVienMacDinh);
            }
        }
    }

    private static String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}
