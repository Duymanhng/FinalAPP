package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.database.DatabaseHelper;
import com.example.myapplication.database.DongBoFirebase;
import com.example.myapplication.model.TaiKhoan;
import com.example.myapplication.util.ChuoiHocHelper;
import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.*;
import com.facebook.AccessToken;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import java.util.Arrays;

public class ChonDangNhapActivity extends AppCompatActivity {
    MaterialButton nutfacebook, nutgoogle, nutemail;
    TextView nuttataydangky;
    private GoogleSignInClient gClient;
    private CallbackManager callbackManager;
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
        nutfacebook = findViewById(R.id.nutfacebook);
        nutgoogle = findViewById(R.id.nutgoogle);
        nutemail = findViewById(R.id.nutemail);
        nuttataydangky = findViewById(R.id.nuttataydangky);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)).requestEmail().build();
        gClient = GoogleSignIn.getClient(this, gso);

        callbackManager = CallbackManager.Factory.create();
        LoginManager.getInstance().registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                AccessToken token = loginResult.getAccessToken();
                if (token != null) {
                    authFacebook(token);
                } else {
                    Toast.makeText(ChonDangNhapActivity.this, "Đăng nhập Facebook thất bại", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancel() {
                Toast.makeText(ChonDangNhapActivity.this, "Đăng nhập Facebook đã hủy", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(FacebookException error) {
                Toast.makeText(ChonDangNhapActivity.this, "Lỗi Facebook: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        nutemail.setOnClickListener(v -> startActivity(new Intent(this, DangNhapActivity.class)));
        nuttataydangky.setOnClickListener(v -> startActivity(new Intent(this, DangKyActivity.class)));
        nutfacebook.setOnClickListener(v -> {
            LoginManager.getInstance().logOut();
            LoginManager.getInstance().logInWithReadPermissions(this, callbackManager, Arrays.asList("email", "public_profile"));
        });
        nutgoogle.setOnClickListener(v -> gClient.signOut().addOnCompleteListener(this, t -> gLauncher.launch(gClient.getSignInIntent())));
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        callbackManager.onActivityResult(requestCode, resultCode, data);
    }



    private void authGoogle(String idToken, String dName, String emailStr) {
        if (emailStr == null || emailStr.isEmpty()) return;
        FirebaseAuth.getInstance().signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).addOnCompleteListener(this, task -> {
            if (task.isSuccessful() && FirebaseAuth.getInstance().getCurrentUser() != null) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                String email = user.getEmail() != null ? user.getEmail() : emailStr;
                String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : (dName != null ? dName : email);
                String userId = DongBoFirebase.chuanHoaUserId(email);
                DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (tk != null && com.example.myapplication.util.DieuHuongManHinh.laVaiTroQuanTri(tk.getVaiTro())) {
                        FirebaseAuth.getInstance().signOut();
                        if (gClient != null) gClient.signOut();
                        Toast.makeText(this, "Tài khoản quản trị không thể đăng nhập qua luồng sinh viên.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    String hoTen = name;
                    if (tk == null) {
                        TaiKhoan moi = new TaiKhoan(userId, hoTen, email, "", "SINH_VIEN", "", "");
                        DatabaseHelper.getInstance(this).luuTaiKhoan(moi);
                        DongBoFirebase.dayTaiKhoanLenMay(this, moi);
                    } else if (tk.getHoTen() != null && !tk.getHoTen().isEmpty()) hoTen = tk.getHoTen();
                    SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                    prefs.edit().putString("USER_ID", userId).putString("VAI_TRO", "SINH_VIEN")
                            .putString("EMAIL", email).putString("HO_TEN", hoTen).apply();
                    ChuoiHocHelper.ghiNhanDangNhap(this);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("VAI_TRO", "SINH_VIEN").putExtra("EMAIL", email).putExtra("HO_TEN", hoTen);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }));
            } else Toast.makeText(this, "Đăng nhập Google Firebase thất bại", Toast.LENGTH_SHORT).show();
        });
    }

    private void authFacebook(AccessToken token) {
        AuthCredential credential = FacebookAuthProvider.getCredential(token.getToken());
        FirebaseAuth.getInstance().signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful() && FirebaseAuth.getInstance().getCurrentUser() != null) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                String userEmail = user.getEmail();
                final String email = (userEmail != null && !userEmail.isEmpty()) ? userEmail : (token.getUserId() + "@facebook.com");
                final String name = user.getDisplayName() != null && !user.getDisplayName().isEmpty() ? user.getDisplayName() : "Sinh viên Facebook";
                String userId = DongBoFirebase.chuanHoaUserId(email);

                DongBoFirebase.taiTaiKhoanTuMayChu(this, email, tk -> runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (tk != null && com.example.myapplication.util.DieuHuongManHinh.laVaiTroQuanTri(tk.getVaiTro())) {
                        FirebaseAuth.getInstance().signOut();
                        LoginManager.getInstance().logOut();
                        Toast.makeText(this, "Tài khoản quản trị không thể đăng nhập qua luồng sinh viên.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    String hoTen = (tk != null && tk.getHoTen() != null && !tk.getHoTen().isEmpty()) ? tk.getHoTen() : name;
                    if (tk == null) {
                        TaiKhoan moi = new TaiKhoan(userId, hoTen, email, "", "SINH_VIEN", "", "");
                        DatabaseHelper.getInstance(this).luuTaiKhoan(moi);
                        DongBoFirebase.dayTaiKhoanLenMay(this, moi);
                    }

                    SharedPreferences prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE);
                    prefs.edit().putString("USER_ID", userId)
                            .putString("VAI_TRO", "SINH_VIEN")
                            .putString("EMAIL", email)
                            .putString("HO_TEN", hoTen)
                            .apply();

                    ChuoiHocHelper.ghiNhanDangNhap(this);

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.putExtra("VAI_TRO", "SINH_VIEN")
                            .putExtra("EMAIL", email)
                            .putExtra("HO_TEN", hoTen);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }));
            } else {
                Toast.makeText(this, "Đăng nhập Facebook Firebase thất bại", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

