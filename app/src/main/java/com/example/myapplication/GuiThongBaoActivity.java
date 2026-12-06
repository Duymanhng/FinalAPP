package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class GuiThongBaoActivity extends AppCompatActivity {

    private static class ThongBaoItem {
        final String loai;
        final String thoiGian;
        final String tieuDe;
        final String noiDung;
        final String hocLieuKem;
        final String doiTuong;

        ThongBaoItem(String loai, String thoiGian, String tieuDe, String noiDung, String hocLieuKem, String doiTuong) {
            this.loai = loai;
            this.thoiGian = thoiGian;
            this.tieuDe = tieuDe;
            this.noiDung = noiDung;
            this.hocLieuKem = hocLieuKem;
            this.doiTuong = doiTuong;
        }
    }

    private final List<ThongBaoItem> danhSachDaGui = new ArrayList<>();
    private ThongBaoAdapter adapter;

    private TextView tabSoan;
    private TextView tabDaGui;
    private View khungSoan;
    private View khungNutDuoi;
    private ListView lvDaGui;

    private EditText edtTieuDe;
    private EditText edtNoiDung;
    private TextView tvTieuDeXemTruoc;
    private TextView tvNoiDungXemTruoc;
    private TextView badgeLoaiXemTruoc;
    private TextView tvHocLieuDinhKem;
    private TextView tvDoiTuongChiTiet;

    private String loaiDangChon = "Học liệu mới";
    private String doiTuongDangChon = "Tất cả sinh viên";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.qtv_gui_thong_bao);

        findViewById(R.id.nutquaylai).setOnClickListener(v -> finish());

        tabSoan = findViewById(R.id.tabSoanThongBao);
        tabDaGui = findViewById(R.id.tabDaGui);
        khungSoan = findViewById(R.id.khungSoanThongBao);
        khungNutDuoi = findViewById(R.id.khungnutduoi);
        lvDaGui = findViewById(R.id.danhsachThongBaoDaGui);

        edtTieuDe = findViewById(R.id.edtTieuDeThongBao);
        edtNoiDung = findViewById(R.id.edtNoiDungThongBao);
        tvTieuDeXemTruoc = findViewById(R.id.tvTieuDeXemTruoc);
        tvNoiDungXemTruoc = findViewById(R.id.tvNoiDungXemTruoc);
        badgeLoaiXemTruoc = findViewById(R.id.badgeLoaiXemTruoc);
        tvHocLieuDinhKem = findViewById(R.id.tvHocLieuDinhKem);
        tvDoiTuongChiTiet = findViewById(R.id.tvDoiTuongChiTiet);

        khoiTaoDuLieuMau();
        adapter = new ThongBaoAdapter();
        lvDaGui.setAdapter(adapter);

        tabSoan.setOnClickListener(v -> chuyenTab(true));
        tabDaGui.setOnClickListener(v -> chuyenTab(false));

        findViewById(R.id.chipTatCaSv).setOnClickListener(v -> {
            doiTuongDangChon = "Tất cả sinh viên";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });
        findViewById(R.id.chipTheoNganh).setOnClickListener(v -> {
            doiTuongDangChon = "Theo ngành CNTT";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });
        findViewById(R.id.chipCaNhan).setOnClickListener(v -> {
            doiTuongDangChon = "Sinh viên cụ thể";
            tvDoiTuongChiTiet.setText(doiTuongDangChon);
        });

        findViewById(R.id.chipLoaiHocLieu).setOnClickListener(v -> capNhatLoai("Học liệu mới"));
        findViewById(R.id.chipLoaiNhacLich).setOnClickListener(v -> capNhatLoai("Nhắc lịch học"));
        findViewById(R.id.chipLoaiHeThong).setOnClickListener(v -> capNhatLoai("Hệ thống"));

        findViewById(R.id.btnChonHocLieuDinhKem).setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(this, v);
            String[] options = {"Không đính kèm", "Lập trình hướng đối tượng với Java", "Giải tích 2 – Tích phân bội"};
            for (String item : options) {
                menu.getMenu().add(item);
            }
            menu.setOnMenuItemClickListener(item -> {
                tvHocLieuDinhKem.setText(item.getTitle());
                return true;
            });
            menu.show();
        });

        TextWatcher previewWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String tieuDe = edtTieuDe.getText().toString().trim();
                String noiDung = edtNoiDung.getText().toString().trim();
                tvTieuDeXemTruoc.setText(tieuDe.isEmpty() ? "Tiêu đề thông báo" : tieuDe);
                tvNoiDungXemTruoc.setText(noiDung.isEmpty() ? "Nội dung xem trước sẽ hiển thị tại đây..." : noiDung);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        };
        edtTieuDe.addTextChangedListener(previewWatcher);
        edtNoiDung.addTextChangedListener(previewWatcher);

        findViewById(R.id.nutLamMoi).setOnClickListener(v -> {
            edtTieuDe.setText("");
            edtNoiDung.setText("");
            Toast.makeText(this, "Đã làm mới biểu mẫu", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.nutGuiThongBao).setOnClickListener(v -> {
            String tieuDe = edtTieuDe.getText().toString().trim();
            String noiDung = edtNoiDung.getText().toString().trim();
            if (tieuDe.isEmpty()) {
                edtTieuDe.setError("Vui lòng nhập tiêu đề");
                edtTieuDe.requestFocus();
                return;
            }
            if (noiDung.isEmpty()) {
                edtNoiDung.setError("Vui lòng nhập nội dung");
                edtNoiDung.requestFocus();
                return;
            }
            danhSachDaGui.add(0, new ThongBaoItem(
                    loaiDangChon,
                    "Vừa xong",
                    tieuDe,
                    noiDung,
                    tvHocLieuDinhKem.getText().toString(),
                    doiTuongDangChon
            ));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Đã gửi thông báo thành công", Toast.LENGTH_SHORT).show();
            chuyenTab(false);
        });
    }

    private void capNhatLoai(String loai) {
        loaiDangChon = loai;
        badgeLoaiXemTruoc.setText(loai);
    }

    private void chuyenTab(boolean soanThongBao) {
        khungSoan.setVisibility(soanThongBao ? View.VISIBLE : View.GONE);
        khungNutDuoi.setVisibility(soanThongBao ? View.VISIBLE : View.GONE);
        lvDaGui.setVisibility(soanThongBao ? View.GONE : View.VISIBLE);

        tabSoan.setBackgroundResource(soanThongBao ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        tabSoan.setTextColor(ContextCompat.getColor(this, soanThongBao ? R.color.primary : R.color.text_secondary));

        tabDaGui.setBackgroundResource(!soanThongBao ? R.drawable.bg_segment_active : R.drawable.bg_segment_inactive);
        tabDaGui.setTextColor(ContextCompat.getColor(this, !soanThongBao ? R.color.primary : R.color.text_secondary));
    }

    private void khoiTaoDuLieuMau() {
        danhSachDaGui.clear();
        danhSachDaGui.add(new ThongBaoItem(
                "Học liệu mới",
                "Hôm nay · 09:30",
                "Cập nhật bộ đề ôn tập Cấu trúc dữ liệu",
                "Đã bổ sung 40 câu trắc nghiệm kèm đáp án chi tiết cho sinh viên CNTT.",
                "Đề thi giữa kỳ CTDL",
                "Ngành CNTT"
        ));
        danhSachDaGui.add(new ThongBaoItem(
                "Nhắc lịch học",
                "Hôm qua · 18:00",
                "Nhắc nhở mục tiêu đọc 5 giờ/tuần",
                "Hãy duy trì lịch đọc mỗi ngày để hoàn thành lộ trình đúng tiến độ.",
                "Không đính kèm",
                "Tất cả sinh viên"
        ));
    }

    private class ThongBaoAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return danhSachDaGui.size();
        }

        @Override
        public Object getItem(int position) {
            return danhSachDaGui.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(GuiThongBaoActivity.this)
                        .inflate(R.layout.item_thong_bao_da_gui, parent, false);
            }
            ThongBaoItem item = danhSachDaGui.get(position);
            ((TextView) view.findViewById(R.id.tvLoaiThongBao)).setText(item.loai);
            ((TextView) view.findViewById(R.id.tvThoiGianGui)).setText(item.thoiGian);
            ((TextView) view.findViewById(R.id.tvTieuDeThongBao)).setText(item.tieuDe);
            ((TextView) view.findViewById(R.id.tvNoiDungThongBao)).setText(item.noiDung);
            ((TextView) view.findViewById(R.id.tvHocLieuKemTheo)).setText(item.hocLieuKem);
            ((TextView) view.findViewById(R.id.tvDoiTuongNhan)).setText("Gửi đến: " + item.doiTuong);
            return view;
        }
    }
}
