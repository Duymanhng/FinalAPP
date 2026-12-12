package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.myapplication.utils.SessionManager;

public class MainActivity extends AppCompatActivity {

    private FrameLayout btnAvatar;
    private TextView tvAvatarChuCai, tvTen;
    private ImageButton btnThongBao, btnQr;
    private EditText edtTimKiem;
    private ConstraintLayout thanhTienDo, theCntt, theToan, theNgoaiNgu, theKinhTe;
    private LinearLayout mucTongQuan, mucHocLieu, mucLichDoc, mucDaLuu;

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionManager(this);
        anhXaView();
        hienThiThongTinNguoiDung();
        thietLapSuKienChuyenTang();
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
    }

    private void hienThiThongTinNguoiDung() {
        if (session.isGuest()) {
            tvTen.setText("Khách trải nghiệm");
            tvAvatarChuCai.setText("K");
        } else if (session.isAdmin()) {
            tvTen.setText("Quản trị viên");
            tvAvatarChuCai.setText("A");
        } else {
            tvTen.setText("Sinh viên EduTier");
            tvAvatarChuCai.setText("S");
        }
    }

    private void thietLapSuKienChuyenTang() {
        // Chuyển Tầng 1 -> Tầng 2
        theCntt.setOnClickListener(v -> moManHinhMucDo("CNTT", "Công nghệ thông tin"));
        theToan.setOnClickListener(v -> moManHinhMucDo("Toán", "Toán học ứng dụng"));
        theNgoaiNgu.setOnClickListener(v -> moManHinhMucDo("Ngoại ngữ", "Ngoại ngữ chuyên ngành"));
        theKinhTe.setOnClickListener(v -> moManHinhMucDo("Kinh tế", "Kinh tế & Quản trị"));

        // Thẻ tiếp tục học -> Tầng 3
        thanhTienDo.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("LINH_VUC", "CNTT");
            intent.putExtra("MUC_DO", "Trung bình");
            startActivity(intent);
        });

        // Tìm kiếm nhanh từ Trang chủ -> Tầng 3
        edtTimKiem.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String tuKhoa = edtTimKiem.getText().toString().trim();
                Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
                intent.putExtra("LINH_VUC", "Tất cả");
                intent.putExtra("MUC_DO", "Tất cả");
                intent.putExtra("TU_KHOA_TIM_KIEM", tuKhoa);
                startActivity(intent);
                return true;
            }
            return false;
        });

        // Avatar -> Mở hồ sơ cá nhân / Admin (Mở comment khi TV2 ghép code)
        btnAvatar.setOnClickListener(v -> {
            if (session.isGuest()) {
                Toast.makeText(this, "Bạn đang ở chế độ Khách. Hãy đăng nhập để xem hồ sơ!", Toast.LENGTH_SHORT).show();
            } else if (session.isAdmin()) {
                // startActivity(new Intent(this, QuanTriVienActivity.class));
                Toast.makeText(this, "Mở trang Quản trị viên (TV2)", Toast.LENGTH_SHORT).show();
            } else {
                // startActivity(new Intent(this, TrangCaNhanActivity.class));
                Toast.makeText(this, "Mở trang Cá nhân (TV2)", Toast.LENGTH_SHORT).show();
            }
        });

        // Thanh điều hướng dưới cùng
        mucHocLieu.setOnClickListener(v -> {
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("LINH_VUC", "CNTT");
            intent.putExtra("MUC_DO", "Cơ bản");
            startActivity(intent);
        });

        mucDaLuu.setOnClickListener(v -> {
            if (session.isGuest()) {
                Toast.makeText(this, "Vui lòng đăng nhập để xem tài liệu đã lưu!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, DanhSachHocLieuActivity.class);
            intent.putExtra("CHI_XEM_YEU_THICH", true);
            startActivity(intent);
        });
    }

    private void moManHinhMucDo(String maLinhVuc, String tenDayDu) {
        Intent intent = new Intent(this, MucDoActivity.class);
        intent.putExtra("LINH_VUC", maLinhVuc);
        intent.putExtra("TEN_LINH_VUC_DAY_DU", tenDayDu);
        startActivity(intent);
    }
}
