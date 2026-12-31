package com.example.myapplication.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.MenuItem;

import com.example.myapplication.ChiTietHocLieuActivity;
import com.example.myapplication.ChinhSuaTrangCaNhanActivity;
import com.example.myapplication.ChonDangNhapActivity;
import com.example.myapplication.DanhSachHocLieuActivity;
import com.example.myapplication.LichDocActivity;
import com.example.myapplication.MainActivity;
import com.example.myapplication.MucDoActivity;
import com.example.myapplication.QuanTriVienActivity;
import com.example.myapplication.R;
import com.example.myapplication.ThemSuaHocLieuActivity;
import com.example.myapplication.TrangCaNhanActivity;
import com.example.myapplication.model.HocLieu;
import com.facebook.login.LoginManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.firebase.auth.FirebaseAuth;

public final class DieuHuongManHinh {

    public static final String EXTRA_VAI_TRO = "VAI_TRO";
    public static final String EXTRA_EMAIL = "EMAIL";
    public static final String EXTRA_HO_TEN = "HO_TEN";

    public static final String EXTRA_LINH_VUC = "LINH_VUC";
    public static final String EXTRA_MUC_DO = "MUC_DO";
    public static final String EXTRA_HOC_LIEU = "HOC_LIEU";
    public static final String EXTRA_MA_HOC_LIEU = "MA_HOC_LIEU";
    public static final String EXTRA_CHE_DO_DANH_SACH = "CHE_DO_DANH_SACH";
    public static final String EXTRA_TU_KHOA = "TU_KHOA";

    public static final String CHE_DO_TAT_CA = "TAT_CA";
    public static final String CHE_DO_DA_LUU = "DA_LUU";
    public static final String CHE_DO_TIM_KIEM = "TIM_KIEM";

    public static void moQuanTriVien(Context context) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
        String vaiTro = prefs.getString(EXTRA_VAI_TRO, "QUAN_TRI");
        String email = prefs.getString(EXTRA_EMAIL, "");
        String hoTen = prefs.getString(EXTRA_HO_TEN, "");
        moQuanTriVien(context, vaiTro, email, hoTen);
    }

    public static void moQuanTriVien(Context context, String vaiTro, String email, String hoTen) {
        if (context == null) return;
        Intent intent = new Intent(context, QuanTriVienActivity.class);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        intent.putExtra(EXTRA_EMAIL, email);
        intent.putExtra(EXTRA_HO_TEN, hoTen);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        context.startActivity(intent);
    }

    public static void capNhatHienThiNavAdmin(Context context, BottomNavigationView bottomNavigationView) {
        if (context == null || bottomNavigationView == null) return;
        SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
        String vaiTro = prefs.getString(EXTRA_VAI_TRO, "SINH_VIEN");
        MenuItem itemAdmin = bottomNavigationView.getMenu().findItem(R.id.nav_quay_lai_admin);
        if (itemAdmin != null) {
            boolean isQuanTri = "QUAN_TRI".equalsIgnoreCase(vaiTro);
            itemAdmin.setVisible(isQuanTri);
        }
        bottomNavigationView.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);
    }

    public static void setupBottomNavigationView(Context context, BottomNavigationView bottomNavigationView, int selectedItemId) {
        if (context == null || bottomNavigationView == null) return;

        capNhatHienThiNavAdmin(context, bottomNavigationView);

        if (selectedItemId != 0) {
            bottomNavigationView.setSelectedItemId(selectedItemId);
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_quay_lai_admin) {
                moQuanTriVien(context);
                return true;
            } else if (itemId == R.id.nav_trang_chu) {
                SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
                moTrangChu(context, prefs.getString(EXTRA_VAI_TRO, "SINH_VIEN"),
                        prefs.getString(EXTRA_EMAIL, ""), prefs.getString(EXTRA_HO_TEN, ""));
                return true;
            } else if (itemId == R.id.nav_tai_lieu) {
                SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
                moDanhSachTheoCheDo(context, CHE_DO_TAT_CA, prefs.getString(EXTRA_VAI_TRO, "SINH_VIEN"));
                return true;
            } else if (itemId == R.id.nav_lich_doc) {
                moLichDoc(context);
                return true;
            } else if (itemId == R.id.nav_da_luu) {
                SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
                moDanhSachTheoCheDo(context, CHE_DO_DA_LUU, prefs.getString(EXTRA_VAI_TRO, "SINH_VIEN"));
                return true;
            }
            return false;
        });
    }
    public static void moTrangChu(Context context, String vaiTro, String email, String hoTen) {
        if (context == null) return;
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        intent.putExtra(EXTRA_EMAIL, email);
        intent.putExtra(EXTRA_HO_TEN, hoTen);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        context.startActivity(intent);
    }

    // Tầng 1 -> Tầng 2: Mở màn hình chọn Mức độ theo Lĩnh vực
    public static void moChonMucDo(Context context, String linhVuc, String vaiTro) {
        if (context == null) return;
        Intent intent = new Intent(context, MucDoActivity.class);
        intent.putExtra(EXTRA_LINH_VUC, linhVuc);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        context.startActivity(intent);
    }

    // Tầng 2 -> Tầng 3: Mở Danh sách học liệu theo Lĩnh vực + Mức độ
    public static void moDanhSachHocLieu(Context context, String linhVuc, String mucDo, String vaiTro) {
        if (context == null) return;
        Intent intent = new Intent(context, DanhSachHocLieuActivity.class);
        intent.putExtra(EXTRA_LINH_VUC, linhVuc);
        intent.putExtra(EXTRA_MUC_DO, mucDo);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        context.startActivity(intent);
    }

    // Mở Danh sách học liệu theo chế độ (Tài liệu đọc / Đã lưu)
    public static void moDanhSachTheoCheDo(Context context, String cheDo, String vaiTro) {
        if (context == null) return;
        Intent intent = new Intent(context, DanhSachHocLieuActivity.class);
        intent.putExtra(EXTRA_CHE_DO_DANH_SACH, cheDo);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        context.startActivity(intent);
    }

    // Mở Danh sách học liệu kèm từ khóa tìm kiếm từ Trang chủ
    public static void moTimKiemHocLieu(Context context, String tuKhoa, String vaiTro) {
        if (context == null) return;
        Intent intent = new Intent(context, DanhSachHocLieuActivity.class);
        intent.putExtra(EXTRA_CHE_DO_DANH_SACH, CHE_DO_TIM_KIEM);
        intent.putExtra(EXTRA_TU_KHOA, tuKhoa);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        context.startActivity(intent);
    }

    // Tầng 3 -> Tầng 4: Mở Chi tiết học liệu (truyền đối tượng HocLieu "Serializable")
    public static void moChiTietHocLieu(Context context, HocLieu hocLieu) {
        if (context == null || hocLieu == null) return;
        Intent intent = new Intent(context, ChiTietHocLieuActivity.class);
        intent.putExtra(EXTRA_HOC_LIEU, hocLieu);
        context.startActivity(intent);
    }

    // Mở Chi tiết học liệu bằng mã (dùng cho Quét QR hoặc thẻ Tiếp tục học)
    public static void moChiTietTheoMa(Context context, String maHocLieu) {
        if (context == null || maHocLieu == null || maHocLieu.trim().isEmpty()) return;
        Intent intent = new Intent(context, ChiTietHocLieuActivity.class);
        intent.putExtra(EXTRA_MA_HOC_LIEU, maHocLieu.trim());
        context.startActivity(intent);
    }

    public static String trichXuatMaHocLieu(String rawQr) {
        if (rawQr == null || rawQr.trim().isEmpty()) return null;
        String trimmed = rawQr.trim();
        try {
            Uri uri = Uri.parse(trimmed);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            String path = uri.getPath();

            if ("edutier".equalsIgnoreCase(scheme)) {
                if ("hoclieu".equalsIgnoreCase(host) && path != null) {
                    String segments = path.replaceAll("^/+", "");
                    if (!segments.isEmpty()) {
                        String[] parts = segments.split("/");
                        if (parts.length > 0 && !parts[0].trim().isEmpty()) {
                            return parts[0].trim();
                        }
                    }
                }
                if (host != null && !host.equalsIgnoreCase("hoclieu") && !host.trim().isEmpty()) {
                    return host.trim();
                }
            }

            if ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme)) {
                if (path != null && !path.trim().isEmpty()) {
                    String cleanPath = path.replaceAll("^/+", "");
                    String[] segments = cleanPath.split("/");
                    for (int i = 0; i < segments.length; i++) {
                        if ("hoclieu".equalsIgnoreCase(segments[i]) && i + 1 < segments.length) {
                            String sub = segments[i + 1].trim();
                            if (!sub.isEmpty()) return sub;
                        }
                    }
                }
            }

            String idParam = uri.getQueryParameter("id");
            if (idParam != null && !idParam.trim().isEmpty()) {
                return idParam.trim();
            }
            String maHocLieuParam = uri.getQueryParameter("maHocLieu");
            if (maHocLieuParam != null && !maHocLieuParam.trim().isEmpty()) {
                return maHocLieuParam.trim();
            }
            String maParam = uri.getQueryParameter("ma");
            if (maParam != null && !maParam.trim().isEmpty()) {
                return maParam.trim();
            }

            if (path != null && !path.trim().isEmpty()) {
                String cleanPath = path.replaceAll("^/+", "");
                String[] segments = cleanPath.split("/");
                if (segments.length > 0) {
                    String last = segments[segments.length - 1].trim();
                    if (!last.isEmpty() && !last.equalsIgnoreCase("hoclieu")) {
                        return last;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return trimmed;
    }

    public static String parseMaHocLieuTuQr(String qrContent) {
        return trichXuatMaHocLieu(qrContent);
    }

    public static void xuLyQuetQrVaMoHocLieu(Context context, String qrContent) {
        if (context == null) return;
        String maHocLieu = parseMaHocLieuTuQr(qrContent);
        if (maHocLieu == null || maHocLieu.isEmpty()) {
            android.widget.Toast.makeText(context, "Mã QR không hợp lệ", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }
        com.example.myapplication.database.DatabaseHelper db = com.example.myapplication.database.DatabaseHelper.getInstance(context);
        HocLieu hocLieu = db.layHocLieuTheoId(maHocLieu);
        if (hocLieu != null) {
            moChiTietHocLieu(context, hocLieu);
        } else {
            android.widget.Toast.makeText(context, "Không tìm thấy học liệu trong CSDL: " + maHocLieu, android.widget.Toast.LENGTH_SHORT).show();
            moChiTietTheoMa(context, maHocLieu);
        }
    }

    public static void moLichDoc(Context context) {
        moLichDoc(context, null);
    }

    public static void moLichDoc(Context context, HocLieu hocLieu) {
        if (context == null) return;
        Intent intent = new Intent(context, LichDocActivity.class);
        if (hocLieu != null) {
            intent.putExtra(EXTRA_HOC_LIEU, hocLieu);
        }
        context.startActivity(intent);
    }

    public static void moTrangCaNhan(Context context, String vaiTro, String email, String hoTen) {
        if (context == null) return;
        Intent intent = new Intent(context, TrangCaNhanActivity.class);
        intent.putExtra(EXTRA_VAI_TRO, vaiTro);
        intent.putExtra(EXTRA_EMAIL, email);
        intent.putExtra(EXTRA_HO_TEN, hoTen);
        context.startActivity(intent);
    }

    public static void moChinhSuaTrangCaNhan(Context context, String hoTen, String email) {
        if (context == null) return;
        Intent intent = new Intent(context, ChinhSuaTrangCaNhanActivity.class);
        intent.putExtra(EXTRA_HO_TEN, hoTen);
        intent.putExtra(EXTRA_EMAIL, email);
        context.startActivity(intent);
    }

    public static void moThemSuaHocLieu(Context context, HocLieu hocLieu) {
        if (context == null) return;
        Intent intent = new Intent(context, ThemSuaHocLieuActivity.class);
        if (hocLieu != null) {
            intent.putExtra(EXTRA_HOC_LIEU, hocLieu);
        }
        context.startActivity(intent);
    }

    public static boolean laVaiTroQuanTri(String vaiTro) {
        if (vaiTro == null) return false;
        String role = vaiTro.trim();
        return "QUAN_TRI".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role);
    }

    public static boolean laQuanTriVienHopLe(Context context) {
        if (context == null) return false;
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return false;
        SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
        String vaiTro = prefs.getString("VAI_TRO", "");
        String email = prefs.getString("EMAIL", "");
        return laVaiTroQuanTri(vaiTro) && !email.trim().isEmpty();
    }

    public static void tuChoiTruyCapQuanTri(Activity activity) {
        if (activity == null) return;
        android.widget.Toast.makeText(
                activity,
                "Truy cập bị từ chối: Yêu cầu quyền Quản trị viên hợp lệ.",
                android.widget.Toast.LENGTH_LONG
        ).show();
        dangXuat(activity);
        activity.finish();
    }

    public static void dangXuat(Context context) {
        if (context == null) return;
        FirebaseAuth.getInstance().signOut();
        LoginManager.getInstance().logOut();
        SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
        prefs.edit()
                .remove("VAI_TRO")
                .remove("EMAIL")
                .remove("HO_TEN")
                .remove("USER_ID")
                .remove("KHOA_HOC")
                .remove("CHUYEN_NGANH")
                .remove("SO_DIEN_THOAI")
                .remove("MA_SINH_VIEN")
                .remove(XuLyAnhDaiDien.KEY_PREF_ANH_DAI_DIEN)
                .apply();
        EmailOtpService.xoaMa(context);
        try {
            com.example.myapplication.database.DatabaseHelper.getInstance(context.getApplicationContext())
                    .xoaDuLieuNguoiDungKhiDangXuat();
        } catch (Exception ignored) {
        }
        Intent intent = new Intent(context, ChonDangNhapActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}