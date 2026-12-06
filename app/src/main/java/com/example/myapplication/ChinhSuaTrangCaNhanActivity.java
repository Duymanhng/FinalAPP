package com.example.myapplication;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class ChinhSuaTrangCaNhanActivity extends AppCompatActivity {

    private EditText edtHoTen;
    private EditText edtEmail;
    private TextView tvAvatarChuCai;
    private TextView tvChuyenNganhChon;
    private TextView[] chipMucTieus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chinh_sua_trang_ca_nhan);

        edtHoTen = findViewById(R.id.edtHoTen);
        edtEmail = findViewById(R.id.edtEmail);
        tvAvatarChuCai = findViewById(R.id.tvAvatarChuCai);
        tvChuyenNganhChon = findViewById(R.id.tvChuyenNganhChon);

        chipMucTieus = new TextView[]{
                findViewById(R.id.chipMucTieu3h),
                findViewById(R.id.chipMucTieu5h),
                findViewById(R.id.chipMucTieu7h),
                findViewById(R.id.chipMucTieu10h)
        };

        String hoTen = getIntent().getStringExtra("HO_TEN");
        String email = getIntent().getStringExtra("EMAIL");
        if (hoTen != null && !hoTen.trim().isEmpty()) {
            edtHoTen.setText(hoTen.trim());
            tvAvatarChuCai.setText(hoTen.trim().substring(0, 1).toUpperCase(Locale.ROOT));
        }
        if (email != null && !email.trim().isEmpty()) {
            edtEmail.setText(email.trim());
        }

        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());
        findViewById(R.id.btnHuy).setOnClickListener(v -> finish());

        findViewById(R.id.btnDoiAnhDaiDien).setOnClickListener(v ->
                Toast.makeText(this, "Đã chọn ảnh đại diện mặc định", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnChonChuyenNganh).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] dsNganh = {"CNTT", "Toán ứng dụng", "Ngoại ngữ", "Kinh tế"};
            for (String nganh : dsNganh) {
                menu.getMenu().add(nganh);
            }
            menu.setOnMenuItemClickListener(item -> {
                tvChuyenNganhChon.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        for (TextView chip : chipMucTieus) {
            chip.setOnClickListener(v -> chonMucTieu(chip));
        }

        findViewById(R.id.btnLuuThayDoi).setOnClickListener(v -> {
            String tenMoi = edtHoTen.getText().toString().trim();
            String emailMoi = edtEmail.getText().toString().trim();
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
            Toast.makeText(this, "Đã lưu thay đổi hồ sơ", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        });
    }

    private void chonMucTieu(TextView chipDuocChon) {
        for (TextView chip : chipMucTieus) {
            boolean dangChon = chip == chipDuocChon;
            chip.setBackgroundResource(dangChon ? R.drawable.bg_card_selected : R.drawable.bg_input_field);
            chip.setTextColor(ContextCompat.getColor(
                    this,
                    dangChon ? R.color.primary : R.color.text_body
            ));
        }
    }
}
