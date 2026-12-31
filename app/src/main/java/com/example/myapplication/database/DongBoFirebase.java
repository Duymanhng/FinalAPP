package com.example.myapplication.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.myapplication.model.HocLieu;
import com.example.myapplication.model.LichDoc;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.model.ThongBao;
import com.example.myapplication.model.TienDoCaNhan;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class DongBoFirebase {

    public interface KetQuaTaiKhoan {
        void onKetQua(TaiKhoan taiKhoan);
    }

    private static final String TAG = "DongBoFirebase";
    private static final String NODE_HOC_LIEU = "hoc_lieu";
    private static final String NODE_TAI_KHOAN = "tai_khoan";
    private static final String NODE_TIEN_DO = "tien_do_nguoi_dung";
    private static final String NODE_LICH_DOC = "lich_doc";
    private static final String NODE_THONG_BAO = "thong_bao";

    private static boolean daBatOffline = false;
    private static boolean daDangKyMang = false;

    public static String chuanHoaUserId(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "khach";
        }
        return email.trim()
                .toLowerCase(Locale.ROOT)
                .replace(".", "_")
                .replace("#", "_")
                .replace("$", "_")
                .replace("[", "_")
                .replace("]", "_")
                .replace("/", "_");
    }

    public static String layUserIdHienTai(Context context) {
        if (context == null) return "khach";
        SharedPreferences prefs = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE);
        return chuanHoaUserId(prefs.getString("EMAIL", ""));
    }

    public static synchronized void batCheDoOffline() {
        if (daBatOffline) return;
        try {
            FirebaseDatabase.getInstance().setPersistenceEnabled(true);
        } catch (Exception e) {
            Log.w(TAG, "Khong the bat persistence: " + e.getMessage());
        }
        daBatOffline = true;
    }

    private static DatabaseReference layNode(String tenNode) {
        batCheDoOffline();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(tenNode);
        ref.keepSynced(true);
        return ref;
    }

    public static synchronized void dangKyTheoDoiMang(Context context) {
        if (daDangKyMang || context == null) return;
        Context appContext = context.getApplicationContext();
        try {
            ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            NetworkRequest request = new NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            cm.registerNetworkCallback(request, new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    Log.d(TAG, "Co mang tro lai, tu dong day hang doi");
                    dayHangDoiChuaDongBo(appContext);
                }
            });
            daDangKyMang = true;
        } catch (Exception e) {
            Log.w(TAG, "Loi dang ky NetworkCallback: " + e.getMessage());
        }
    }

    public static void dayHocLieuLenMay(HocLieu hl) {
        dayHocLieuLenMay(null, hl);
    }

    public static void dayHocLieuLenMay(Context context, HocLieu hl) {
        if (hl == null || hl.getId() == null || hl.getId().trim().isEmpty()) return;
        if (hl.getCapNhatLuc() <= 0) hl.setCapNhatLuc(System.currentTimeMillis());
        String id = hl.getId().trim();
        layNode(NODE_HOC_LIEU).child(id).setValue(hl)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauHocLieuDaDongBo(id);
                    }
                    Log.d(TAG, "Da day hoc lieu: " + id);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Loi day hoc lieu: " + e.getMessage()));
    }

    public static void xoaHocLieuTrenMay(String id) {
        xoaHocLieuTrenMay(null, id);
    }

    public static void xoaHocLieuTrenMay(Context context, String id) {
        if (id == null || id.trim().isEmpty()) return;
        String ma = id.trim();
        HocLieu hl = context != null ? DatabaseHelper.getInstance(context).layHocLieuBaoGomDaXoa(ma) : null;
        if (hl != null) {
            hl.setDaXoa(1);
            hl.setCapNhatLuc(System.currentTimeMillis());
            dayHocLieuLenMay(context, hl);
        } else {
            layNode(NODE_HOC_LIEU).child(ma).child("daXoa").setValue(1);
            layNode(NODE_HOC_LIEU).child(ma).child("capNhatLuc").setValue(System.currentTimeMillis());
        }
    }

    public static void dayTaiKhoanLenMay(Context context, TaiKhoan tk) {
        if (tk == null || tk.getId() == null || tk.getId().trim().isEmpty()) return;
        if (tk.getCapNhatLuc() <= 0) tk.setCapNhatLuc(System.currentTimeMillis());
        String id = tk.getId().trim();
        layNode(NODE_TAI_KHOAN).child(id).setValue(tk)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauTaiKhoanDaDongBo(id);
                    }
                    Log.d(TAG, "Da day tai khoan: " + id);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Loi day tai khoan: " + e.getMessage()));
    }

    public static void xoaTaiKhoanTrenMay(Context context, String id) {
        if (id == null || id.trim().isEmpty()) return;
        if (context != null && !DieuHuongManHinh.laQuanTriVienHopLe(context)) return;
        String ma = id.trim();
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put(NODE_TAI_KHOAN + "/" + ma, null);
        updates.put(NODE_TIEN_DO + "/" + ma, null);
        updates.put(NODE_LICH_DOC + "/" + ma, null);
        FirebaseDatabase.getInstance().getReference().updateChildren(updates)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauTaiKhoanDaDongBo(ma);
                    }
                    Log.d(TAG, "Da xoa dong bo tai khoan va du lieu lien quan tren Firebase: " + ma);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Loi xoa tai khoan tren Firebase: " + e.getMessage());
                    if (context instanceof android.app.Activity) {
                        android.app.Activity act = (android.app.Activity) context;
                        act.runOnUiThread(() -> {
                            if (!act.isFinishing() && !act.isDestroyed()) {
                                android.widget.Toast.makeText(
                                        act,
                                        "Lỗi xóa dữ liệu trên Firebase: " + e.getMessage(),
                                        android.widget.Toast.LENGTH_LONG
                                ).show();
                            }
                        });
                    }
                });
    }

    public static void dongBoTatCaTaiKhoanVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        Context appContext = context.getApplicationContext();
        if (!DieuHuongManHinh.laQuanTriVienHopLe(appContext)) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(appContext);
        layNode(NODE_TAI_KHOAN).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int dem = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        try {
                            TaiKhoan tk = child.getValue(TaiKhoan.class);
                            if (tk != null) {
                                if (tk.getId() == null || tk.getId().trim().isEmpty()) {
                                    tk.setId(child.getKey());
                                }
                                if (tk.getId() != null && !tk.getId().trim().isEmpty()) {
                                    db.luuTaiKhoanTuMayChu(tk);
                                    dem++;
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Bo qua tai khoan loi [" + child.getKey() + "]: " + e.getMessage());
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " tai khoan tu Firebase ve SQLite");
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo tat ca tai khoan: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }

    public static void dayTienDoLenMay(Context context, TienDoCaNhan td) {
        if (td == null || td.getUserId() == null || td.getHocLieuId() == null) return;
        if (td.getCapNhatLuc() <= 0) td.setCapNhatLuc(System.currentTimeMillis());
        String uid = td.getUserId().trim();
        String hlId = td.getHocLieuId().trim();
        layNode(NODE_TIEN_DO).child(uid).child(hlId).setValue(td)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauTienDoDaDongBo(uid, hlId);
                    }
                    Log.d(TAG, "Da day tien do: " + uid + "/" + hlId);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Loi day tien do: " + e.getMessage()));
    }

    public static void dayLichDocLenMay(Context context, LichDoc ld) {
        if (ld == null || ld.getUserId() == null || ld.getId() == null) return;
        if (ld.getCapNhatLuc() <= 0) ld.setCapNhatLuc(System.currentTimeMillis());
        String uid = ld.getUserId().trim();
        String id = ld.getId().trim();
        layNode(NODE_LICH_DOC).child(uid).child(id).setValue(ld)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauLichDocDaDongBo(id);
                    }
                    Log.d(TAG, "Da day lich doc: " + uid + "/" + id);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Loi day lich doc: " + e.getMessage()));
    }

    public static void dayThongBaoLenMay(Context context, ThongBao tb) {
        if (tb == null || tb.getId() == null || tb.getId().trim().isEmpty()) return;
        if (tb.getCapNhatLuc() <= 0) tb.setCapNhatLuc(System.currentTimeMillis());
        String id = tb.getId().trim();
        layNode(NODE_THONG_BAO).child(id).setValue(tb)
                .addOnSuccessListener(unused -> {
                    if (context != null) {
                        DatabaseHelper.getInstance(context).danhDauThongBaoDaDongBo(id);
                    }
                    Log.d(TAG, "Da day thong bao: " + id);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Loi day thong bao: " + e.getMessage()));
    }

    public static void dayHangDoiChuaDongBo(Context context) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        DatabaseHelper db = DatabaseHelper.getInstance(appContext);

        List<HocLieu> dsHl = db.layHocLieuChuaDongBo();
        for (HocLieu hl : dsHl) {
            dayHocLieuLenMay(appContext, hl);
        }

        List<TaiKhoan> dsTk = db.layTaiKhoanChuaDongBo();
        for (TaiKhoan tk : dsTk) {
            dayTaiKhoanLenMay(appContext, tk);
        }

        List<TienDoCaNhan> dsTd = db.layTienDoChuaDongBo();
        for (TienDoCaNhan td : dsTd) {
            dayTienDoLenMay(appContext, td);
        }

        List<LichDoc> dsLd = db.layLichDocChuaDongBo();
        for (LichDoc ld : dsLd) {
            dayLichDocLenMay(appContext, ld);
        }

        List<ThongBao> dsTb = db.layThongBaoChuaDongBo();
        for (ThongBao tb : dsTb) {
            dayThongBaoLenMay(appContext, tb);
        }
    }

    public static void taiTaiKhoanTuMayChu(Context context, String email, KetQuaTaiKhoan callback) {
        if (context == null || callback == null) return;
        Context appContext = context.getApplicationContext();
        dangKyTheoDoiMang(appContext);
        DatabaseHelper db = DatabaseHelper.getInstance(appContext);
        String uid = chuanHoaUserId(email);

        layNode(NODE_TAI_KHOAN).child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Log.d(TAG, "taiTaiKhoanTuMayChu RTDB: queryUid=" + uid + ", email=" + email + ", exists=" + snapshot.exists());
                if (snapshot.exists()) {
                    try {
                        TaiKhoan tk = snapshot.getValue(TaiKhoan.class);
                        if (tk != null && tk.getDaXoa() == 0) {
                            if (tk.getId() == null || tk.getId().isEmpty()) tk.setId(uid);
                            Log.d(TAG, "taiTaiKhoanTuMayChu RTDB hit: id=" + tk.getId() + ", email=" + tk.getEmail() + ", vaiTro=" + tk.getVaiTro());
                            db.luuTaiKhoanTuMayChu(tk);
                            callback.onKetQua(tk);
                            return;
                        } else {
                            Log.d(TAG, "taiTaiKhoanTuMayChu RTDB bo qua (null hoac daXoa=" + (tk != null ? tk.getDaXoa() : -1) + ") cho uid=" + uid);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Loi parse tai khoan key=" + snapshot.getKey() + ": " + e.getMessage());
                    }
                }
                TaiKhoan localTk = db.layTaiKhoanTheoEmail(email);
                if (localTk != null) {
                    Log.d(TAG, "taiTaiKhoanTuMayChu SQLite fallback hit: id=" + localTk.getId() + ", email=" + localTk.getEmail() + ", vaiTro=" + localTk.getVaiTro());
                } else {
                    Log.d(TAG, "taiTaiKhoanTuMayChu khong tim thay tren ca RTDB lan SQLite cho email=" + email);
                }
                callback.onKetQua(localTk);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi tai tai khoan RTDB (uid=" + uid + ", email=" + email + "): " + error.getMessage());
                TaiKhoan localTk = db.layTaiKhoanTheoEmail(email);
                if (localTk != null) {
                    Log.d(TAG, "taiTaiKhoanTuMayChu SQLite fallback (onCancelled): id=" + localTk.getId() + ", email=" + localTk.getEmail() + ", vaiTro=" + localTk.getVaiTro());
                }
                callback.onKetQua(localTk);
            }
        });
    }

    public static void dongBoDuLieuVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        dangKyTheoDoiMang(appContext);
        DatabaseHelper db = DatabaseHelper.getInstance(appContext);
        String userId = layUserIdHienTai(appContext);

        boolean coUser = !"khach".equals(userId);
        AtomicInteger demConLai = new AtomicInteger(coUser ? 4 : 2);
        Runnable baoXongMotLuong = () -> {
            if (demConLai.decrementAndGet() == 0 && khiHoanTat != null) {
                khiHoanTat.run();
            }
        };

        layNode(NODE_HOC_LIEU).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists() || snapshot.getChildrenCount() == 0) {
                    List<HocLieu> dsMau = db.chenDuLieuMauNeuRong();
                    for (HocLieu hl : dsMau) {
                        dayHocLieuLenMay(appContext, hl);
                    }
                    Log.d(TAG, "Firebase rong, da nap " + dsMau.size() + " hoc lieu mau");
                } else {
                    int dem = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        try {
                            HocLieu hl = child.getValue(HocLieu.class);
                            if (hl != null) {
                                if (hl.getId() == null || hl.getId().trim().isEmpty()) {
                                    hl.setId(child.getKey());
                                }
                                if (hl.getId() != null && !hl.getId().trim().isEmpty()) {
                                    db.luuHocLieuTuMayChu(hl);
                                    dem++;
                                }
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Bo qua hoc lieu loi du lieu [" + child.getKey() + "]: " + e.getMessage());
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " hoc lieu tu Firebase ve SQLite");
                }
                baoXongMotLuong.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo hoc lieu: " + error.getMessage());
                baoXongMotLuong.run();
            }
        });

        dongBoThongBaoVeMay(appContext, baoXongMotLuong);
        if (coUser) {
            dongBoTienDoVeMay(appContext, userId, baoXongMotLuong);
            dongBoLichDocVeMay(appContext, userId, baoXongMotLuong);
        }
    }

    public static boolean laTaiKhoanSinhVien(TaiKhoan tk) {
        if (tk == null || tk.getDaXoa() != 0) return false;
        String vt = tk.getVaiTro();
        return vt == null || vt.trim().isEmpty() || "SINH_VIEN".equalsIgnoreCase(vt.trim());
    }

    public static void dongBoDuLieuQuanTriVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) return;
        Context appContext = context.getApplicationContext();
        if (!DieuHuongManHinh.laQuanTriVienHopLe(appContext)) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        dangKyTheoDoiMang(appContext);

        AtomicInteger demConLai = new AtomicInteger(4);
        Runnable baoXongMotLuong = () -> {
            if (demConLai.decrementAndGet() == 0 && khiHoanTat != null) {
                khiHoanTat.run();
            }
        };

        dongBoDuLieuVeMay(appContext, baoXongMotLuong);
        dongBoTatCaTaiKhoanVeMay(appContext, baoXongMotLuong);
        dongBoTatCaTienDoVeMay(appContext, baoXongMotLuong);
        dongBoTatCaLichDocVeMay(appContext, baoXongMotLuong);
    }

    public static void dongBoTatCaTienDoVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(context.getApplicationContext());
        layNode(NODE_TIEN_DO).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int dem = 0;
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        String uid = userSnap.getKey();
                        for (DataSnapshot itemSnap : userSnap.getChildren()) {
                            try {
                                TienDoCaNhan td = itemSnap.getValue(TienDoCaNhan.class);
                                if (td != null) {
                                    if (td.getUserId() == null || td.getUserId().trim().isEmpty()) {
                                        td.setUserId(uid);
                                    }
                                    if (td.getHocLieuId() == null || td.getHocLieuId().trim().isEmpty()) {
                                        td.setHocLieuId(itemSnap.getKey());
                                    }
                                    if (td.getUserId() != null && td.getHocLieuId() != null) {
                                        db.luuTienDoTuMayChu(td);
                                        dem++;
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Bo qua tien do loi [" + uid + "/" + itemSnap.getKey() + "]: " + e.getMessage());
                            }
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " tien do tu Firebase ve SQLite");
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo tat ca tien do: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }

    public static void dongBoTatCaLichDocVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(context.getApplicationContext());
        layNode(NODE_LICH_DOC).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int dem = 0;
                    for (DataSnapshot userSnap : snapshot.getChildren()) {
                        String uid = userSnap.getKey();
                        for (DataSnapshot itemSnap : userSnap.getChildren()) {
                            try {
                                LichDoc ld = itemSnap.getValue(LichDoc.class);
                                if (ld != null) {
                                    if (ld.getUserId() == null || ld.getUserId().trim().isEmpty()) {
                                        ld.setUserId(uid);
                                    }
                                    if (ld.getId() == null || ld.getId().trim().isEmpty()) {
                                        ld.setId(itemSnap.getKey());
                                    }
                                    if (ld.getId() != null && ld.getUserId() != null) {
                                        db.luuLichDocTuMayChu(ld);
                                        dem++;
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Bo qua lich doc loi [" + uid + "/" + itemSnap.getKey() + "]: " + e.getMessage());
                            }
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " lich doc tu Firebase ve SQLite");
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo tat ca lich doc: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }

    public static void dongBoTienDoVeMay(Context context, String userId, Runnable khiHoanTat) {
        if (context == null || userId == null || userId.trim().isEmpty()) return;
        DatabaseHelper db = DatabaseHelper.getInstance(context.getApplicationContext());
        layNode(NODE_TIEN_DO).child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int dem = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        TienDoCaNhan td = child.getValue(TienDoCaNhan.class);
                        if (td != null) {
                            if (td.getUserId() == null) td.setUserId(userId);
                            if (td.getHocLieuId() == null) td.setHocLieuId(child.getKey());
                            db.luuTienDoTuMayChu(td);
                            dem++;
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " tien do ca nhan cho " + userId);
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo tien do: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }

    public static void dongBoLichDocVeMay(Context context, String userId, Runnable khiHoanTat) {
        if (context == null || userId == null || userId.trim().isEmpty()) {
            if (khiHoanTat != null) khiHoanTat.run();
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(context.getApplicationContext());
        layNode(NODE_LICH_DOC).child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                try {
                    if (snapshot.exists()) {
                        int dem = 0;
                        for (DataSnapshot child : snapshot.getChildren()) {
                            LichDoc ld = child.getValue(LichDoc.class);
                            if (ld != null) {
                                if (ld.getId() == null) ld.setId(child.getKey());
                                if (ld.getUserId() == null) ld.setUserId(userId);
                                db.luuLichDocTuMayChu(ld);
                                dem++;
                            }
                        }
                        Log.d(TAG, "Da dong bo " + dem + " lich doc cho " + userId);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Loi dong bo lich doc: " + e.getMessage());
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo lich doc: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }

    public static void dongBoThongBaoVeMay(Context context, Runnable khiHoanTat) {
        if (context == null) return;
        DatabaseHelper db = DatabaseHelper.getInstance(context.getApplicationContext());
        layNode(NODE_THONG_BAO).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int dem = 0;
                    for (DataSnapshot child : snapshot.getChildren()) {
                        ThongBao tb = child.getValue(ThongBao.class);
                        if (tb != null && tb.getId() != null) {
                            db.luuThongBaoTuMayChu(tb);
                            dem++;
                        }
                    }
                    Log.d(TAG, "Da dong bo " + dem + " thong bao");
                }
                if (khiHoanTat != null) khiHoanTat.run();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Loi dong bo thong bao: " + error.getMessage());
                if (khiHoanTat != null) khiHoanTat.run();
            }
        });
    }
}
