package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.ChuoiHocHelper;
import com.example.myapplication.util.DieuHuongManHinh;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.*;
import java.util.Collections;

public class ChonDangNhapActivity extends AppCompatActivity {
    private static final String TAG = "ChonDangNhap";
    MaterialButton nutgithub, nutgoogle, nutemail;
    TextView nuttataydangky;
    private GoogleSignInClient gClient;
    private boolean dangDongBoTaiKhoan = false;
    private boolean dangChuyenMain = false;
    private boolean dangChoOAuth = false;
    private final ActivityResultLauncher<Intent> gLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), res -> {
                if (res.getResultCode() == RESULT_OK && res.getData() != null) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(res.getData());
                    try {
                        GoogleSignInAccount acc = task.getResult(ApiException.class);
                        if (acc != null && acc.getIdToken() != null) authGoogle(acc.getIdToken(), acc.getDisplayName(), acc.getEmail());
                        else Toast.makeText(this, "Đăng nhập Google thất bại", Toast.LENGTH_SHORT).show();
                    } catch (ApiException e) {
                        Toast.makeText(this, "Lỗi Google: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else Toast.makeText(this, "Đăng nhập Google đã hủy", Toast.LENGTH_SHORT).show();
            });

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        getSharedPreferences("USER_PREFS", MODE_PRIVATE).edit().putBoolean("onboarding_completed", true).apply();
        setContentView(R.layout.chon_dang_nhap);
        nutgithub = findViewById(R.id.nutgithub);
        nutgoogle = findViewById(R.id.nutgoogle);
        nutemail = findViewById(R.id.nutemail);
        nuttataydangky = findViewById(R.id.nuttataydangky);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)).requestEmail().build();
        gClient = GoogleSignIn.getClient(this, gso);

        nutemail.setOnClickListener(v -> startActivity(new Intent(this, DangNhapActivity.class)));
        nuttataydangky.setOnClickListener(v -> startActivity(new Intent(this, DangKyActivity.class)));
        nutgithub.setOnClickListener(v -> dangNhapGitHub());
        nutgoogle.setOnClickListener(v -> gClient.signOut().addOnCompleteListener(this, t -> gLauncher.launch(gClient.getSignInIntent())));

        kiemTraPendingAuthResult("onCreate");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dangChuyenMain) return;
        if (!kiemTraPendingAuthResult("onResume")) {
            kiemTraNguoiDungGitHubHienTai("onResume");
        }
        // Cho phép bấm lại nút GitHub nếu người dùng quay lại mà không có kết quả OAuth pending
        dangChoOAuth = false;
    }

    private boolean coProviderGitHub(FirebaseUser user) {
        if (user == null) return false;
        for (UserInfo info : user.getProviderData()) {
            if ("github.com".equalsIgnoreCase(info.getProviderId())) {
                return true;
            }
        }
        return false;
    }

    private boolean kiemTraNguoiDungGitHubHienTai(String nguon) {
        if (dangDongBoTaiKhoan || dangChuyenMain) return false;
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null && coProviderGitHub(currentUser)) {
            Log.d(TAG, "Phat hien FirebaseUser GitHub da xac thuc tai " + nguon + ": uid=" + currentUser.getUid());
            xuLyDangNhapGitHubThanhCong(currentUser, null);
            return true;
        }
        return false;
    }

    private boolean kiemTraPendingAuthResult(String nguon) {
        if (dangDongBoTaiKhoan || dangChuyenMain) {
            return true;
        }
        FirebaseAuth auth = FirebaseAuth.getInstance();
        Task<AuthResult> pendingResultTask = auth.getPendingAuthResult();
        if (pendingResultTask != null) {
            dangChoOAuth = true;
            Log.d(TAG, "Phat hien pendingAuthResult tai " + nguon);
            pendingResultTask
                    .addOnSuccessListener(authResult -> {
                        Log.d(TAG, "pendingAuthResult onSuccess tai " + nguon);
                        dangChoOAuth = false;
                        FirebaseUser user = authResult != null ? authResult.getUser() : FirebaseAuth.getInstance().getCurrentUser();
                        AdditionalUserInfo info = authResult != null ? authResult.getAdditionalUserInfo() : null;
                        xuLyDangNhapGitHubThanhCong(user, info);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "pendingAuthResult onFailure tai " + nguon, e);
                        dangChoOAuth = false;
                        runOnUiThread(() -> xuLyLoiDangNhapGitHub(e));
                    });
            return true;
        }
        return false;
    }

    private void dangNhapGitHub() {
        Log.d(TAG, "Bam nut GitHub (dangChoOAuth=" + dangChoOAuth + ", dangDongBoTaiKhoan=" + dangDongBoTaiKhoan + ", dangChuyenMain=" + dangChuyenMain + ")");
        if (dangDongBoTaiKhoan || dangChuyenMain) {
            Toast.makeText(this, "Đang xử lý đăng nhập, vui lòng chờ...", Toast.LENGTH_SHORT).show();
            return;
        }
        if (kiemTraPendingAuthResult("click")) {
            return;
        }
        if (kiemTraNguoiDungGitHubHienTai("click")) {
            return;
        }
        OAuthProvider.Builder provider = OAuthProvider.newBuilder("github.com");
        provider.setScopes(Collections.singletonList("user:email"));

        FirebaseAuth auth = FirebaseAuth.getInstance();
        dangChoOAuth = true;
        Log.d(TAG, "Bat dau startActivityForSignInWithProvider github.com");
        auth.startActivityForSignInWithProvider(this, provider.build())
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "GitHub startActivityForSignInWithProvider onSuccess");
                    dangChoOAuth = false;
                    FirebaseUser user = authResult != null ? authResult.getUser() : FirebaseAuth.getInstance().getCurrentUser();
                    AdditionalUserInfo info = authResult != null ? authResult.getAdditionalUserInfo() : null;
                    xuLyDangNhapGitHubThanhCong(user, info);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "GitHub startActivityForSignInWithProvider onFailure", e);
                    dangChoOAuth = false;
                    runOnUiThread(() -> xuLyLoiDangNhapGitHub(e));
                });
    }

    private void xuLyDangNhapGitHubThanhCong(FirebaseUser user, AdditionalUserInfo info) {
        if (dangDongBoTaiKhoan || dangChuyenMain) return;
        if (user == null) {
            Log.e(TAG, "xuLyDangNhapGitHubThanhCong: FirebaseUser null");
            runOnUiThread(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Toast.makeText(this, "Đăng nhập GitHub thất bại (không lấy được thông tin tài khoản)", Toast.LENGTH_LONG).show();
                }
            });
            return;
        }
        String userEmail = user.getEmail();
        String username = info != null ? info.getUsername() : null;
        final String email;
        if (userEmail != null && !userEmail.isEmpty()) {
            email = userEmail;
        } else if (username != null && !username.isEmpty()) {
            email = username + "@users.noreply.github.com";
        } else {
            email = user.getUid() + "@github.com";
        }
        final String name;
        if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            name = user.getDisplayName();
        } else if (username != null && !username.isEmpty()) {
            name = username;
        } else {
            name = "Sinh viên GitHub";
        }
        Log.d(TAG, "GitHub auth ok: uid=" + user.getUid() + ", email=" + email + ", name=" + name + " -> cho kiem tra RBAC");
        runOnUiThread(() -> hoanTatDangNhapSinhVien(email, name, false));
    }

    private void xuLyLoiDangNhapGitHub(Exception e) {
        dangChoOAuth = false;
        dangDongBoTaiKhoan = false;
        if (isFinishing() || isDestroyed()) return;
        String code = "";
        String msg = e != null && e.getMessage() != null ? e.getMessage() : "";
        boolean daHuy = false;
        if (e instanceof FirebaseAuthException) {
            code = ((FirebaseAuthException) e).getErrorCode();
            if ("ERROR_WEB_CONTEXT_CANCELED".equals(code) || "ERROR_OPERATION_CANCELED".equals(code)) {
                daHuy = true;
            }
        }
        if (!daHuy && (msg.toLowerCase().contains("canceled") || msg.toLowerCase().contains("cancelled"))) {
            daHuy = true;
        }
        Log.e(TAG, "GitHub auth error: code=" + code + ", message=" + msg, e);
        if (daHuy) {
            Toast.makeText(this, "Đăng nhập GitHub đã hủy", Toast.LENGTH_SHORT).show();
        } else {
            String chiTiet = !code.isEmpty() ? "[" + code + "] " + msg : msg;
            Toast.makeText(this, "Lỗi đăng nhập GitHub: " + (chiTiet.isEmpty() ? "Không thể đăng nhập" : chiTiet), Toast.LENGTH_LONG).show();
        }
    }

    private void authGoogle(String idToken, String dName, String emailStr) {
        if (emailStr == null || emailStr.isEmpty()) return;
        FirebaseAuth.getInstance().signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).addOnCompleteListener(this, task -> {
            if (task.isSuccessful() && FirebaseAuth.getInstance().getCurrentUser() != null) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                String email = user.getEmail() != null ? user.getEmail() : emailStr;
                String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : (dName != null ? dName : email);
                hoanTatDangNhapSinhVien(email, name, true);
            } else Toast.makeText(this, "Đăng nhập Google Firebase thất bại", Toast.LENGTH_SHORT).show();
        });
    }

    private void hoanTatDangNhapSinhVien(String email, String defaultName, boolean signOutGoogleOnBlock) {
        if (dangDongBoTaiKhoan || dangChuyenMain) return;
        dangDongBoTaiKhoan = true;
        String userId = DongBoFirebase.chuanHoaUserId(email);
        Log.d(TAG, "Kiem tra tai khoan RTDB: userId=" + userId + ", email=" + email);
        DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
            dangDongBoTaiKhoan = false;
            if (isFinishing() || isDestroyed()) {
                Log.w(TAG, "Activity dang finish/destroy khi callback taiTaiKhoanTuMayChu tra ve cho " + email);
                return;
            }
            if (dangChuyenMain) return;
            String tkInfo = tk == null
                    ? "null"
                    : ("id=" + tk.getId() + ", email=" + tk.getEmail() + ", vaiTro=" + tk.getVaiTro());
            Log.d(TAG, "Ket qua kiem tra RBAC: queryUserId=" + userId + ", queryEmail=" + email + ", tk=" + tkInfo);
            if (tk != null && DieuHuongManHinh.laVaiTroQuanTri(tk.getVaiTro())) {
                Log.w(TAG, "Chan tai khoan QUAN_TRI: queryUserId=" + userId + ", queryEmail=" + email + ", tk=" + tkInfo);
                Toast.makeText(this, "Tài khoản quản trị không thể đăng nhập qua luồng sinh viên.", Toast.LENGTH_LONG).show();
                FirebaseAuth.getInstance().signOut();
                if (signOutGoogleOnBlock && gClient != null) gClient.signOut();
                return;
            }
            String hoTen = (tk != null && tk.getHoTen() != null && !tk.getHoTen().isEmpty()) ? tk.getHoTen() : defaultName;
            if (tk == null) {
                TaiKhoan moi = new TaiKhoan(userId, hoTen, email, "", "SINH_VIEN", "", "");
                DatabaseHelper.getInstance(this).luuTaiKhoan(moi);
                DongBoFirebase.dayTaiKhoanLenMay(this, moi);
                Log.d(TAG, "Khoi tao tai khoan SINH_VIEN moi va day len RTDB: " + userId);
            } else {
                Log.d(TAG, "Dong bo tai khoan SINH_VIEN hien co: " + userId + ", vaiTro=" + tk.getVaiTro());
            }
            SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
            prefs.edit()
                    .putString("USER_ID", userId)
                    .putString("VAI_TRO", "SINH_VIEN")
                    .putString("EMAIL", email)
                    .putString("HO_TEN", hoTen)
                    .commit();
            ChuoiHocHelper.ghiNhanDangNhap(this);
            dangChuyenMain = true;
            Toast.makeText(this, "Đăng nhập thành công", Toast.LENGTH_SHORT).show();
            Log.d(TAG, "Da luu USER_PREFS, chuyen sang MainActivity cho " + email);
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("VAI_TRO", "SINH_VIEN").putExtra("EMAIL", email).putExtra("HO_TEN", hoTen);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        }));
    }
}

