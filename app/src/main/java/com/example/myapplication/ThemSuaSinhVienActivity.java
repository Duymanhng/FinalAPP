package com.example.myapplication;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.DieuHuongManHinh;

public class ThemSuaSinhVienActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private String editingUserId = "";
    private EditText edtHoTen;
    private EditText edtMssv;
    private EditText edtEmail;
    private EditText edtKhoaHoc;
    private EditText edtSdt;
    private TextView tvNganhDangChon;
    private TextView btnTrangThaiHoatDong;
    private TextView btnTrangThaiKhoa;
    private boolean dangHoatDong = true;
    private String vaiTroDangChon = "SINH_VIEN";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!DieuHuongManHinh.laQuanTriVienHopLe(this)) {
            DieuHuongManHinh.tuChoiTruyCapQuanTri(this);
            return;
        }
        setContentView(R.layout.qtv_them_sua_sv);

        db = DatabaseHelper.getInstance(this);

        TextView tvTieuDe = findViewById(R.id.tieudebieumau);
        edtHoTen = findViewById(R.id.edtHoTenSv);
        edtMssv = findViewById(R.id.edtMssv);
        edtEmail = findViewById(R.id.edtEmailSv);
        edtKhoaHoc = findViewById(R.id.edtKhoaHocSv);
        edtSdt = findViewById(R.id.edtSdtSv);
        tvNganhDangChon = findViewById(R.id.tvNganhDangChon);
        btnTrangThaiHoatDong = findViewById(R.id.nutTrangThaiHoatDong);
        btnTrangThaiKhoa = findViewById(R.id.nutTrangThaiKhoa);

        String extraUserId = getIntent().getStringExtra("USER_ID");
        if (extraUserId != null) editingUserId = extraUserId.trim();
        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTroDangChon = extraVaiTro.trim();
        }

        String hoTen = getIntent().getStringExtra("HO_TEN");
        if (hoTen != null && !hoTen.trim().isEmpty()) {
            tvTieuDe.setText("Chỉnh sửa người dùng");
            edtHoTen.setText(hoTen);
            edtMssv.setText(nonNull(getIntent().getStringExtra("MSSV")));
            edtEmail.setText(nonNull(getIntent().getStringExtra("EMAIL")));
            edtKhoaHoc.setText(nonNull(getIntent().getStringExtra("KHOA_HOC")));
            edtSdt.setText(nonNull(getIntent().getStringExtra("SDT")));
            String nganh = getIntent().getStringExtra("NGANH");
            if (nganh != null && !nganh.isEmpty()) {
                tvNganhDangChon.setText(nganh);
            }
            dangHoatDong = getIntent().getBooleanExtra("HOAT_DONG", true);
        } else {
            tvTieuDe.setText("Thêm người dùng mới");
        }
        capNhatTrangThai();

        findViewById(R.id.nutquaylai).setOnClickListener(v -> finish());
        findViewById(R.id.nuthuy).setOnClickListener(v -> finish());

        findViewById(R.id.btnChonNganh).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] dsNganh = {"CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
            for (String nganh : dsNganh) {
                menu.getMenu().add(nganh);
            }
            menu.setOnMenuItemClickListener(item -> {
                tvNganhDangChon.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        btnTrangThaiHoatDong.setOnClickListener(v -> {
            dangHoatDong = true;
            capNhatTrangThai();
        });
        btnTrangThaiKhoa.setOnClickListener(v -> {
            dangHoatDong = false;
            capNhatTrangThai();
        });

        findViewById(R.id.nutluusv).setOnClickListener(v -> luuNguoiDung());
    }

    private void luuNguoiDung() {
        String ten = edtHoTen.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String khoaHoc = edtKhoaHoc.getText().toString().trim();
        String truong = tvNganhDangChon != null ? tvNganhDangChon.getText().toString().trim() : "";

        if (ten.isEmpty()) {
            edtHoTen.setError("Vui lòng nhập họ và tên");
            edtHoTen.requestFocus();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Vui lòng nhập email hợp lệ");
            edtEmail.requestFocus();
            return;
        }

        String uid = !editingUserId.isEmpty() ? editingUserId : DongBoFirebase.chuanHoaUserId(email);
        TaiKhoan cu = db.layTaiKhoanTheoId(uid);
        TaiKhoan tk;
        if (cu != null) {
            tk = cu;
            tk.setHoTen(ten);
            tk.setEmail(email);
            tk.setLop(khoaHoc);
            tk.setTruong(truong);
            if (tk.getVaiTro() == null || tk.getVaiTro().trim().isEmpty()) {
                tk.setVaiTro(vaiTroDangChon);
            }
        } else {
            tk = new TaiKhoan(uid, ten, email, "", vaiTroDangChon, khoaHoc, truong);
        }
        tk.setDaXoa(dangHoatDong ? 0 : 1);
        tk.setCapNhatLuc(System.currentTimeMillis());

        db.luuTaiKhoan(tk);
        DongBoFirebase.dayTaiKhoanLenMay(this, tk);

        Toast.makeText(this, "Đã lưu người dùng và đồng bộ Firebase", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }

    private void capNhatTrangThai() {
        btnTrangThaiHoatDong.setBackgroundResource(
                dangHoatDong ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive
        );
        btnTrangThaiHoatDong.setTextColor(ContextCompat.getColor(
                this,
                dangHoatDong ? R.color.primary : R.color.text_secondary
        ));

        btnTrangThaiKhoa.setBackgroundResource(
                !dangHoatDong ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive
        );
        btnTrangThaiKhoa.setTextColor(ContextCompat.getColor(
                this,
                !dangHoatDong ? R.color.rose : R.color.text_secondary
        ));
    }

    private String nonNull(String value) {
        return value == null ? "" : value;
    }
}
