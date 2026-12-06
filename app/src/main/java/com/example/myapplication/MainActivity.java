package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private String vaiTro = "SINH_VIEN";
    private String email = "";
    private String hoTen = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String extraVaiTro = getIntent().getStringExtra("VAI_TRO");
        if (extraVaiTro != null && !extraVaiTro.trim().isEmpty()) {
            vaiTro = extraVaiTro.trim();
        }
        email = nonNull(getIntent().getStringExtra("EMAIL"), "");
        hoTen = nonNull(getIntent().getStringExtra("HO_TEN"), "");

        if ("QUAN_TRI".equalsIgnoreCase(vaiTro)) {
            Intent adminIntent = new Intent(MainActivity.this, QuanTriVienActivity.class);
            adminIntent.putExtra("VAI_TRO", vaiTro);
            adminIntent.putExtra("EMAIL", email);
            adminIntent.putExtra("HO_TEN", hoTen);
            startActivity(adminIntent);
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        hienThiThongTinNguoiDung();
        thietLapDieuHuong();
    }

    private void hienThiThongTinNguoiDung() {
        TextView tvLoiChao = findViewById(R.id.tvloichao);
        TextView tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);

        String tenHienThi = !hoTen.isEmpty() ? hoTen : (!email.isEmpty() ? email.split("@")[0] : "");
        if (!tenHienThi.isEmpty()) {
            tvLoiChao.setText("Xin chào, " + tenHienThi);
            tvAvatarChuCai.setText(tenHienThi.substring(0, 1).toUpperCase(Locale.ROOT));
        }
    }

    private void thietLapDieuHuong() {
        findViewById(R.id.btnAvatar).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TrangCaNhanActivity.class);
            intent.putExtra("VAI_TRO", vaiTro);
            intent.putExtra("EMAIL", email);
            intent.putExtra("HO_TEN", hoTen);
            startActivity(intent);
        });

        findViewById(R.id.btnthongbao).setOnClickListener(v ->
                Toast.makeText(this, "Chưa có thông báo mới", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnqr).setOnClickListener(v ->
                Toast.makeText(this, "Chức năng quét mã QR đang được cập nhật", Toast.LENGTH_SHORT).show()
        );

        EditText edtTimKiem = findViewById(R.id.edttimkiem);
        edtTimKiem.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                moDanhSachHocLieu(null, edtTimKiem.getText().toString().trim());
                return true;
            }
            return false;
        });

        findViewById(R.id.thanhtiendo).setOnClickListener(v -> moDanhSachHocLieu("CNTT", null));
        findViewById(R.id.thecntt).setOnClickListener(v -> moChonMucDo("CNTT"));
        findViewById(R.id.thetoan).setOnClickListener(v -> moChonMucDo("Toán ứng dụng"));
        findViewById(R.id.thengoaingu).setOnClickListener(v -> moChonMucDo("Ngoại ngữ"));
        findViewById(R.id.thekinhte).setOnClickListener(v -> moChonMucDo("Kinh tế"));

        findViewById(R.id.muchoclieu).setOnClickListener(v -> moDanhSachHocLieu(null, null));
        findViewById(R.id.mucdaluu).setOnClickListener(v -> moDanhSachHocLieu(null, null));
        findViewById(R.id.muclichdoc).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LichDocActivity.class))
        );
    }

    private void moChonMucDo(String linhVuc) {
        Intent intent = new Intent(MainActivity.this, MucDoActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        intent.putExtra("LINH_VUC", linhVuc);
        startActivity(intent);
    }

    private void moDanhSachHocLieu(String linhVuc, String tuKhoa) {
        Intent intent = new Intent(MainActivity.this, DanhSachHocLieuActivity.class);
        intent.putExtra("VAI_TRO", vaiTro);
        if (linhVuc != null && !linhVuc.isEmpty()) {
            intent.putExtra("LINH_VUC", linhVuc);
        }
        if (tuKhoa != null && !tuKhoa.isEmpty()) {
            intent.putExtra("TU_KHOA", tuKhoa);
        }
        startActivity(intent);
    }

    private static String nonNull(String value, String fallback) {
        return value == null ? fallback : value.trim();
    }
}
