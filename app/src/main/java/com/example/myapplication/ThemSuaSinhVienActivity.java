package com.example.myapplication;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class ThemSuaSinhVienActivity extends AppCompatActivity {

    private EditText edtHoTen;
    private EditText edtMssv;
    private EditText edtEmail;
    private EditText edtKhoaHoc;
    private EditText edtSdt;
    private TextView tvNganhDangChon;
    private TextView btnTrangThaiHoatDong;
    private TextView btnTrangThaiKhoa;
    private boolean dangHoatDong = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qtv_them_sua_sv);

        TextView tvTieuDe = findViewById(R.id.tieudebieumau);
        edtHoTen = findViewById(R.id.edtHoTenSv);
        edtMssv = findViewById(R.id.edtMssv);
        edtEmail = findViewById(R.id.edtEmailSv);
        edtKhoaHoc = findViewById(R.id.edtKhoaHocSv);
        edtSdt = findViewById(R.id.edtSdtSv);
        tvNganhDangChon = findViewById(R.id.tvNganhDangChon);
        btnTrangThaiHoatDong = findViewById(R.id.nutTrangThaiHoatDong);
        btnTrangThaiKhoa = findViewById(R.id.nutTrangThaiKhoa);

        String hoTen = getIntent().getStringExtra("HO_TEN");
        if (hoTen != null && !hoTen.trim().isEmpty()) {
            tvTieuDe.setText("Chỉnh sửa sinh viên");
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
            tvTieuDe.setText("Thêm sinh viên mới");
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

        findViewById(R.id.nutluusv).setOnClickListener(v -> {
            String ten = edtHoTen.getText().toString().trim();
            String mssv = edtMssv.getText().toString().trim();
            if (ten.isEmpty()) {
                edtHoTen.setError("Vui lòng nhập họ và tên");
                edtHoTen.requestFocus();
                return;
            }
            if (mssv.isEmpty()) {
                edtMssv.setError("Vui lòng nhập MSSV");
                edtMssv.requestFocus();
                return;
            }
            Toast.makeText(this, "Đã lưu thông tin sinh viên", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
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

    private static String nonNull(String value) {
        return value == null ? "" : value;
    }
}
