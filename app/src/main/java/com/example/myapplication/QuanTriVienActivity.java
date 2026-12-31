package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.XuLyAnhDaiDien;
import com.facebook.login.LoginManager;
import com.google.firebase.auth.FirebaseAuth;

public class QuanTriVienActivity extends AppCompatActivity {

    private String vaiTro = "QUAN_TRI";
    private String email = "";
    private String hoTen = "";
    private DatabaseHelper db;
    private TextView tvSoHocLieu;
    private TextView tvSoNguoiDung;
    private TextView tvSoLuotTruyCap;
    private TextView tvTieuDeBangDieuKhien;
    private TextView tvAnhDaiDienQuanTri;
    private ImageView imgAnhDaiDienQuanTri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.quan_tri_vien);
        db = DatabaseHelper.getInstance(this);
        tvSoHocLieu = findViewById(R.id.sohoclieu);
        tvSoNguoiDung = findViewById(R.id.sosinhvien);
        tvSoLuotTruyCap = findViewById(R.id.soluotdoc);
        tvTieuDeBangDieuKhien = findViewById(R.id.tieudebangdieukhien);
        tvAnhDaiDienQuanTri = findViewById(R.id.anhdaidienquantri);
        imgAnhDaiDienQuanTri = findViewById(R.id.imgAnhDaiDienQuanTri);

        if (!com.example.myapplication.util.DieuHuongManHinh.laQuanTriVienHopLe(this)) {
            com.example.myapplication.util.DieuHuongManHinh.tuChoiTruyCapQuanTri(this);
            return;
        }
        SharedPreferences prefsSession = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        vaiTro = prefsSession.getString("VAI_TRO", "QUAN_TRI");
        email = prefsSession.getString("EMAIL", "").trim();
        hoTen = prefsSession.getString("HO_TEN", "").trim();

        View.OnClickListener moChinhSuaHoSoAdmin = v -> moChinhSuaHoSoAdmin();
        View khungAvatar = findViewById(R.id.khungAnhDaiDienQuanTri);
        if (khungAvatar != null) {
            khungAvatar.setOnClickListener(moChinhSuaHoSoAdmin);
        }
        View tvVaiTro = findViewById(R.id.vaitroquantri);
        if (tvVaiTro != null) {
            tvVaiTro.setOnClickListener(moChinhSuaHoSoAdmin);
        }
        if (tvTieuDeBangDieuKhien != null) {
            tvTieuDeBangDieuKhien.setOnClickListener(moChinhSuaHoSoAdmin);
        }

        ImageButton btnDangXuat = findViewById(R.id.nutdangxuat);
        btnDangXuat.setOnClickListener(v -> com.example.myapplication.util.DieuHuongManHinh.dangXuat(QuanTriVienActivity.this));

        findViewById(R.id.nutquanlyhoclieu).setOnClickListener(v -> moDanhSachHocLieuQuanTri());

        findViewById(R.id.nutthemhoclieu).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, ThemSuaHocLieuActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutquanlysinhvien).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, QuanLySinhVienActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.nutguithongbao).setOnClickListener(v -> {
            Intent intent = new Intent(QuanTriVienActivity.this, GuiThongBaoActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        View btnXemGiaoDienUser = findViewById(R.id.nutxemgiaodienuser);
        if (btnXemGiaoDienUser != null) {
            btnXemGiaoDienUser.setOnClickListener(v -> {
                Intent intent = new Intent(QuanTriVienActivity.this, MainActivity.class);
                intent.putExtra("VAI_TRO", vaiTro);
                intent.putExtra("EMAIL", email);
                intent.putExtra("HO_TEN", hoTen);
                intent.putExtra("CHE_DO_XEM_USER", true);
                startActivity(intent);
            });
        }

        capNhatThongTinAdmin();
        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!com.example.myapplication.util.DieuHuongManHinh.laQuanTriVienHopLe(this)) {
            com.example.myapplication.util.DieuHuongManHinh.tuChoiTruyCapQuanTri(this);
            return;
        }
        capNhatThongTinAdmin();
        capNhatSoLieu();
        dongBoSoLieuTuFirebase();
    }

    private void dongBoSoLieuTuFirebase() {
        DongBoFirebase.dongBoDuLieuQuanTriVeMay(this, () -> runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                capNhatThongTinAdmin();
                capNhatSoLieu();
            }
        }));
    }

    private void capNhatThongTinAdmin() {
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        String emailPref = prefs.getString("EMAIL", "").trim();
        String hoTenPref = prefs.getString("HO_TEN", "").trim();
        if (!emailPref.isEmpty()) {
            email = emailPref;
        }
        if (!hoTenPref.isEmpty()) {
            hoTen = hoTenPref;
        }

        String anhDaiDien = prefs.getString(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN, "");
        if (db != null && !email.isEmpty()) {
            TaiKhoan tk = db.layTaiKhoanTheoId(DongBoFirebase.chuanHoaUserId(email));
            if (tk != null) {
                if (tk.getHoTen() != null && !tk.getHoTen().trim().isEmpty()) {
                    hoTen = tk.getHoTen().trim();
                }
                if (tk.getAnhDaiDien() != null && !tk.getAnhDaiDien().trim().isEmpty()) {
                    anhDaiDien = tk.getAnhDaiDien().trim();
                }
            }
        }

        if (tvTieuDeBangDieuKhien != null) {
            String tenHienThi = !hoTen.isEmpty() ? hoTen : (!email.isEmpty() ? email : getString(R.string.admin_role));
            tvTieuDeBangDieuKhien.setText(tenHienThi);
        }

        String avatarHienThi = (anhDaiDien != null && !anhDaiDien.trim().isEmpty())
                ? anhDaiDien.trim()
                : XuLyAnhDaiDien.AVATAR_ADMIN_NAM;
        XuLyAnhDaiDien.hienThiAvatar(imgAnhDaiDienQuanTri, tvAnhDaiDienQuanTri, avatarHienThi);
    }

    private void moChinhSuaHoSoAdmin() {
        SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
        Intent intent = new Intent(QuanTriVienActivity.this, ChinhSuaTrangCaNhanActivity.class);
        intent.putExtra("IS_ADMIN", true);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        intent.putExtra("SO_DIEN_THOAI", prefs.getString("SO_DIEN_THOAI", ""));
        startActivity(intent);
    }

    private void capNhatSoLieu() {
        if (db == null) return;
        if (tvSoHocLieu != null) {
            tvSoHocLieu.setText(String.valueOf(db.layTatCaHocLieu().size()));
        }
        if (tvSoNguoiDung != null) {
            tvSoNguoiDung.setText(String.valueOf(db.demSoSinhVien()));
        }
        if (tvSoLuotTruyCap != null) {
            tvSoLuotTruyCap.setText(String.valueOf(db.demLuotDocTuan()));
        }
    }

    private void moDanhSachHocLieuQuanTri() {
        Intent intent = new Intent(QuanTriVienActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("EMAIL", email);
        intent.putExtra("HO_TEN", hoTen);
        startActivity(intent);
    }
}
