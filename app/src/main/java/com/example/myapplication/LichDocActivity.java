package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.util.DieuHuongManHinh;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import java.util.TimeZone;

import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class LichDocActivity extends AppCompatActivity {

    private static final long THOI_LUONG_BUOI_DOC_MS = 25L * 60L * 1000L;

    private HocLieu hocLieu;
    private TextView tvNgayDaChon;
    private TextView tvGioDaChon;
    private Button btnChonNgay;
    private Button btnChonGio;
    private TextView tvThangNam;
    private TextView[] cacONgay;
    private Calendar ngayDangChon;
    private final TimeZone muiGio = TimeZone.getDefault();
    private final Calendar lichBatDau = Calendar.getInstance(muiGio);
    private final SimpleDateFormat dinhDangNgay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat dinhDangGio = new SimpleDateFormat("HH:mm", Locale.getDefault());

    private Spinner spinnerHocLieu;
    private TextView tvThongTinHocLieu;
    private TextView tvSoBuoiDoc;
    private final java.util.List<HocLieu> danhSachHocLieu = new java.util.ArrayList<>();
    private HocLieu hocLieuDangChon;
    private static final String PREF_LICH_DOC = "edutier_lich_doc_prefs";
    private static final String KEY_DANH_SACH_LICH_DOC = "danh_sach_lich_doc_json";
    private static final String KEY_NGAY = "ngay";
    private static final String KEY_GIO = "gio";
    private static final String KEY_HOC_LIEU = "hoc_lieu";

    private static final class LichDocDaGhiNhan {
        final String ngay;
        final String gio;
        final String tenHocLieu;

        LichDocDaGhiNhan(String ngay, String gio, String tenHocLieu) {
            this.ngay = ngay;
            this.gio = gio;
            this.tenHocLieu = tenHocLieu;
        }
    }

    private final List<LichDocDaGhiNhan> danhSachLichDocDaGhiNhan = new java.util.ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.lich_hoc);

        hocLieu = docHocLieuTuIntent();

        khoiTaoThoiGianMacDinh();
        taiDanhSachLichDocTuPrefs();
        anhXaView();
        khoiTaoSpinnerHocLieu();
        anhXaCacONgay();

        tvThangNam = findViewById(R.id.thangnam);
        capNhatHienThiNgayGio();
        capNhatThangNamHienTai();

        thietLapSuKien();
    }

    @SuppressWarnings("deprecation")
    private HocLieu docHocLieuTuIntent() {
        Intent intent = getIntent();
        if (intent == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU, HocLieu.class);
        }
        Object extra = intent.getSerializableExtra(DieuHuongManHinh.EXTRA_HOC_LIEU);
        return (extra instanceof HocLieu) ? (HocLieu) extra : null;
    }

    private void khoiTaoThoiGianMacDinh() {
        lichBatDau.setTimeInMillis(System.currentTimeMillis());
        lichBatDau.add(Calendar.HOUR_OF_DAY, 1);
        lichBatDau.set(Calendar.SECOND, 0);
        lichBatDau.set(Calendar.MILLISECOND, 0);
    }

    private void anhXaView() {
        tvNgayDaChon = findViewById(R.id.tvngaydachon);
        tvGioDaChon = findViewById(R.id.tvgiodachon);
        btnChonNgay = findViewById(R.id.nutChonNgay);
        btnChonGio = findViewById(R.id.nutChonGio);

        tvSoBuoiDoc = findViewById(R.id.sobuoidoc);

        spinnerHocLieu = findViewById(R.id.spinnerHocLieu);
        tvThongTinHocLieu = findViewById(R.id.tvThongTinHocLieu);
    }

    private void khoiTaoSpinnerHocLieu() {
        danhSachHocLieu.clear();

        danhSachHocLieu.addAll(
                DanhSachHocLieuActivity.layDanhSachHocLieuMacDinh()
        );

        // Nếu mở từ trang chi tiết, ưu tiên học liệu đang xem.
        if (hocLieu != null) {
            boolean daCo = false;

            for (HocLieu item : danhSachHocLieu) {
                if (item.getId() != null
                        && item.getId().equals(hocLieu.getId())) {
                    daCo = true;
                    break;
                }
            }

            if (!daCo) {
                danhSachHocLieu.add(0, hocLieu);
            }
        }

        List<String> tenHocLieu = new java.util.ArrayList<>();

        for (HocLieu item : danhSachHocLieu) {
            tenHocLieu.add(item.getTieuDe());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                tenHocLieu
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerHocLieu.setAdapter(adapter);

        // Mặc định chọn học liệu đầu tiên.
        int viTriMacDinh = 0;

        if (hocLieu != null) {
            for (int i = 0; i < danhSachHocLieu.size(); i++) {
                if (danhSachHocLieu.get(i).getId() != null
                        && danhSachHocLieu.get(i).getId().equals(hocLieu.getId())) {
                    viTriMacDinh = i;
                    break;
                }
            }
        }

        spinnerHocLieu.setSelection(viTriMacDinh);

        spinnerHocLieu.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        hocLieuDangChon = danhSachHocLieu.get(position);

                        tvThongTinHocLieu.setText(
                                getString(
                                        R.string.hoc_lieu_da_chon,
                                        hocLieuDangChon.getTieuDe()
                                )
                        );
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        hocLieuDangChon = null;
                        tvThongTinHocLieu.setText(R.string.chua_co_hoc_lieu);
                    }
                }
        );
    }
    private void anhXaCacONgay() {
        cacONgay = new TextView[]{
                findViewById(R.id.ngay23),
                findViewById(R.id.ngay24),
                findViewById(R.id.ngay25),
                findViewById(R.id.ngay26),
                findViewById(R.id.ngay27),
                findViewById(R.id.ngay28),
                findViewById(R.id.ngay29)
        };

        ngayDangChon = (Calendar) lichBatDau.clone();

        for (TextView oNgay : cacONgay) {
            if (oNgay != null) {
                oNgay.setOnClickListener(v -> {
                    int viTri = -1;

                    for (int i = 0; i < cacONgay.length; i++) {
                        if (cacONgay[i] == v) {
                            viTri = i;
                            break;
                        }
                    }

                    if (viTri == -1) return;

                    Calendar ngayDauTuan = (Calendar) ngayDangChon.clone();
                    ngayDauTuan.setFirstDayOfWeek(Calendar.MONDAY);

                    int thuHienTai = ngayDauTuan.get(Calendar.DAY_OF_WEEK);
                    int doLech = (thuHienTai - Calendar.MONDAY + 7) % 7;

                    ngayDauTuan.add(Calendar.DAY_OF_MONTH, -doLech);
                    ngayDauTuan.add(Calendar.DAY_OF_MONTH, viTri);

                    lichBatDau.set(
                            Calendar.YEAR,
                            ngayDauTuan.get(Calendar.YEAR)
                    );
                    lichBatDau.set(
                            Calendar.MONTH,
                            ngayDauTuan.get(Calendar.MONTH)
                    );
                    lichBatDau.set(
                            Calendar.DAY_OF_MONTH,
                            ngayDauTuan.get(Calendar.DAY_OF_MONTH)
                    );

                    ngayDangChon = (Calendar) lichBatDau.clone();

                    capNhatHienThiNgayGio();
                    capNhatThangNamHienTai();
                    capNhatTuanHienTai();
                });
            }
        }

        capNhatTuanHienTai();
    }

    private void capNhatTuanHienTai() {
        if (cacONgay == null || ngayDangChon == null) {
            return;
        }

        Calendar ngayDauTuan = (Calendar) ngayDangChon.clone();
        ngayDauTuan.setFirstDayOfWeek(Calendar.MONDAY);

        int thuHienTai = ngayDauTuan.get(Calendar.DAY_OF_WEEK);
        int doLech = (thuHienTai - Calendar.MONDAY + 7) % 7;

        ngayDauTuan.add(Calendar.DAY_OF_MONTH, -doLech);

        for (int i = 0; i < cacONgay.length; i++) {
            Calendar ngay = (Calendar) ngayDauTuan.clone();
            ngay.add(Calendar.DAY_OF_MONTH, i);

            TextView oNgay = cacONgay[i];

            if (oNgay == null) continue;

            oNgay.setText(String.valueOf(
                    ngay.get(Calendar.DAY_OF_MONTH)
            ));

            boolean dangChon =
                    ngay.get(Calendar.YEAR) == lichBatDau.get(Calendar.YEAR)
                            && ngay.get(Calendar.DAY_OF_YEAR)
                            == lichBatDau.get(Calendar.DAY_OF_YEAR);

            if (dangChon) {
                oNgay.setBackgroundResource(R.drawable.bg_rounded_12);
                oNgay.setBackgroundTintList(
                        androidx.core.content.ContextCompat.getColorStateList(
                                this, R.color.primary
                        )
                );
                oNgay.setTextColor(
                        androidx.core.content.ContextCompat.getColor(
                                this, android.R.color.white
                        )
                );
            } else {
                oNgay.setBackgroundResource(R.drawable.bg_icon_button);
                oNgay.setBackgroundTintList(null);
                oNgay.setTextColor(
                        androidx.core.content.ContextCompat.getColor(
                                this, R.color.primary
                        )
                );
            }
        }
        capNhatSoBuoiDoc(demSoBuoiDocTheoNgay(lichBatDau));
    }
    private void capNhatSoBuoiDoc(int soLuong) {
        if (tvSoBuoiDoc != null) {
            tvSoBuoiDoc.setText(getString(R.string.so_buoi_doc, Math.max(0, soLuong)));
        }
    }
    private int demSoBuoiDocTheoNgay(Calendar ngayCanDem) {
        if (ngayCanDem == null) {
            return 0;
        }
        dinhDangNgay.setTimeZone(muiGio);
        String ngayCanSoSanh = dinhDangNgay.format(ngayCanDem.getTime());

        int dem = 0;
        for (LichDocDaGhiNhan item : danhSachLichDocDaGhiNhan) {
            if (ngayCanSoSanh.equals(item.ngay)) {
                dem++;
            }
        }
        return dem;
    }

    private void taiDanhSachLichDocTuPrefs() {
        danhSachLichDocDaGhiNhan.clear();
        SharedPreferences prefs = getSharedPreferences(PREF_LICH_DOC, MODE_PRIVATE);
        String rawJson = prefs.getString(KEY_DANH_SACH_LICH_DOC, "[]");

        try {
            JSONArray mang = new JSONArray(rawJson);
            for (int i = 0; i < mang.length(); i++) {
                JSONObject obj = mang.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String ngay = obj.optString(KEY_NGAY, "").trim();
                String gio = obj.optString(KEY_GIO, "").trim();
                String tenHocLieu = obj.optString(KEY_HOC_LIEU, "").trim();
                if (!TextUtils.isEmpty(ngay)) {
                    danhSachLichDocDaGhiNhan.add(new LichDocDaGhiNhan(ngay, gio, tenHocLieu));
                }
            }
        } catch (JSONException e) {
            danhSachLichDocDaGhiNhan.clear();
        }
    }

    private void luuDanhSachLichDocVaoPrefs() {
        JSONArray mang = new JSONArray();
        for (LichDocDaGhiNhan item : danhSachLichDocDaGhiNhan) {
            JSONObject obj = new JSONObject();
            try {
                obj.put(KEY_NGAY, item.ngay);
                obj.put(KEY_GIO, item.gio);
                obj.put(KEY_HOC_LIEU, item.tenHocLieu);
                mang.put(obj);
            } catch (JSONException ignored) {
            }
        }

        SharedPreferences prefs = getSharedPreferences(PREF_LICH_DOC, MODE_PRIVATE);
        prefs.edit().putString(KEY_DANH_SACH_LICH_DOC, mang.toString()).apply();
    }

    private void ghiNhanLichDocTrongEduTier(Calendar thoiGianLich, String tenHocLieu) {
        dinhDangNgay.setTimeZone(muiGio);
        dinhDangGio.setTimeZone(muiGio);

        String ngayStr = dinhDangNgay.format(thoiGianLich.getTime());
        String gioStr = dinhDangGio.format(thoiGianLich.getTime());

        danhSachLichDocDaGhiNhan.add(new LichDocDaGhiNhan(ngayStr, gioStr, tenHocLieu));
        luuDanhSachLichDocVaoPrefs();
        capNhatSoBuoiDoc(demSoBuoiDocTheoNgay(lichBatDau));
    }

    private void capNhatHienThiNgayGio() {
        dinhDangNgay.setTimeZone(muiGio);
        dinhDangGio.setTimeZone(muiGio);

        if (tvNgayDaChon != null) {
            tvNgayDaChon.setText(dinhDangNgay.format(lichBatDau.getTime()));
        }
        if (tvGioDaChon != null) {
            tvGioDaChon.setText(dinhDangGio.format(lichBatDau.getTime()));
        }
    }
    private void capNhatThangNamHienTai() {
        if (tvThangNam == null) {
            return;
        }
        int thang = lichBatDau.get(Calendar.MONTH) + 1;
        int nam = lichBatDau.get(Calendar.YEAR);
        tvThangNam.setText(String.format(Locale.getDefault(), "Tháng %d, %d", thang, nam));
    }

    private void thietLapSuKien() {
        ImageButton btnQuayLai = findViewById(R.id.nutquaylai);
        btnQuayLai.setOnClickListener(v -> finish());

        if (btnChonNgay != null) {
            btnChonNgay.setOnClickListener(v -> moDatePicker());
        }
        if (tvNgayDaChon != null) {
            tvNgayDaChon.setOnClickListener(v -> moDatePicker());
        }

        if (btnChonGio != null) {
            btnChonGio.setOnClickListener(v -> moTimePicker());
        }
        if (tvGioDaChon != null) {
            tvGioDaChon.setOnClickListener(v -> moTimePicker());
        }

        findViewById(R.id.nutdatlichdoc).setOnClickListener(v -> xuLyDatLichDoc());
    }

    private void moDatePicker() {
        int nam = lichBatDau.get(Calendar.YEAR);
        int thang = lichBatDau.get(Calendar.MONTH);
        int ngay = lichBatDau.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    lichBatDau.set(Calendar.DAY_OF_MONTH, 1);
                    lichBatDau.set(Calendar.YEAR, year);
                    lichBatDau.set(Calendar.MONTH, month);
                    lichBatDau.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    capNhatHienThiNgayGio();
                    capNhatThangNamHienTai();
                    ngayDangChon = (Calendar) lichBatDau.clone();
                    capNhatTuanHienTai();
                },
                nam,
                thang,
                ngay
        );

        Calendar homNay = Calendar.getInstance(muiGio);
        homNay.set(Calendar.HOUR_OF_DAY, 0);
        homNay.set(Calendar.MINUTE, 0);
        homNay.set(Calendar.SECOND, 0);
        homNay.set(Calendar.MILLISECOND, 0);
        dialog.getDatePicker().setMinDate(homNay.getTimeInMillis());
        dialog.show();
    }

    private void moTimePicker() {
        int gio = lichBatDau.get(Calendar.HOUR_OF_DAY);
        int phut = lichBatDau.get(Calendar.MINUTE);

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    lichBatDau.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    lichBatDau.set(Calendar.MINUTE, minute);
                    lichBatDau.set(Calendar.SECOND, 0);
                    lichBatDau.set(Calendar.MILLISECOND, 0);
                    capNhatHienThiNgayGio();
                },
                gio,
                phut,
                true
        );
        dialog.show();
    }

    private void xuLyDatLichDoc() {
        HocLieu hocLieuSuDung = hocLieuDangChon;

        if (hocLieuSuDung == null) {
            Toast.makeText(
                    this,
                    R.string.yeu_cau_chon_hoc_lieu,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        lichBatDau.set(Calendar.SECOND, 0);
        lichBatDau.set(Calendar.MILLISECOND, 0);

        long thoiGianBatDauMs = lichBatDau.getTimeInMillis();
        long hienTaiMs = System.currentTimeMillis();

        if (thoiGianBatDauMs <= hienTaiMs) {
            Toast.makeText(
                    this,
                    R.string.thoi_gian_dat_lich_khong_hop_le,
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        long thoiGianKetThucMs = thoiGianBatDauMs + THOI_LUONG_BUOI_DOC_MS;

        String tenHocLieu = chuanHoaChuoi(hocLieuSuDung.getTieuDe());
        if (TextUtils.isEmpty(tenHocLieu)) {
            tenHocLieu = getString(R.string.hoc_lieu_edutier);
        }

        String tieuDeSuKien = getString(
                R.string.tieu_de_su_kien_doc_hoc_lieu,
                tenHocLieu
        );
        String moTaSuKien = xayDungMoTaSuKien(hocLieuSuDung);

        Intent intent = new Intent(Intent.ACTION_INSERT)
                .setData(CalendarContract.Events.CONTENT_URI)
                .putExtra(CalendarContract.Events.TITLE, tieuDeSuKien)
                .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, thoiGianBatDauMs)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, thoiGianKetThucMs)
                .putExtra(CalendarContract.Events.EVENT_TIMEZONE, muiGio.getID())
                .putExtra(CalendarContract.Events.EVENT_END_TIMEZONE, muiGio.getID())
                .putExtra(CalendarContract.Events.DESCRIPTION, moTaSuKien);

        if (!coUngDungLichPhuHop(intent)) {
            Toast.makeText(
                    this,
                    "Không tìm thấy ứng dụng Lịch phù hợp trên thiết bị.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {
            // Mở màn hình tạo sự kiện trong ứng dụng Lịch trước.
            startActivity(intent);

            // EduTier ghi nhận buổi đọc sau khi mở được ứng dụng Lịch.
            ghiNhanLichDocTrongEduTier(lichBatDau, tenHocLieu);

            Toast.makeText(this,
                    "Đã mở màn hình tạo lịch. Vui lòng xác nhận lưu trong ứng dụng Lịch.",
                    Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "Không thể mở ứng dụng Lịch.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private String xayDungMoTaSuKien(HocLieu item) {
        String moTa = chuanHoaChuoi(item.getMoTa());
        String duongDan = chuanHoaChuoi(item.getDuongDan());

        StringBuilder sb = new StringBuilder();
        if (!TextUtils.isEmpty(moTa)) {
            sb.append(getString(R.string.mo_ta_hoc_lieu, moTa));
        }
        if (!TextUtils.isEmpty(duongDan)) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append(getString(R.string.duong_dan_hoc_lieu, duongDan));
        }
        if (sb.length() == 0) {
            sb.append(getString(R.string.mo_ta_buoi_doc_mac_dinh));
        }
        return sb.toString();
    }

    private boolean coUngDungLichPhuHop(Intent intent) {
        PackageManager pm = getPackageManager();
        if (pm == null) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            List<ResolveInfo> danhSach = pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY)
            );
            return !danhSach.isEmpty();
        } else {
            @SuppressWarnings("deprecation")
            List<ResolveInfo> danhSach = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
            return !danhSach.isEmpty();
        }
    }

    private static String chuanHoaChuoi(String value) {
        return value == null ? "" : value.trim();
    }

}