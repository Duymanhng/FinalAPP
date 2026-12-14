package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import org.json.JSONObject;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Dịch vụ tạo, lưu trạng thái và gửi mã xác thực OTP 4 chữ số qua email.
 * Hỗ trợ cấu hình endpoint gửi mail thật (EMAIL_WEBHOOK_URL) hoặc chế độ
 * gửi giả lập nội bộ (Demo Mode) kèm log và trạng thái hiển thị để kiểm thử.
 */
public class EmailOtpService {
    private static final String TAG = "EmailOtpService";
    private static final String PREF_NAME = "EDUTIER_OTP_PREFS";
    private static final String KEY_EMAIL = "OTP_EMAIL";
    private static final String KEY_CODE = "OTP_CODE";
    private static final String KEY_EXPIRES_AT = "OTP_EXPIRES_AT";

    public static final long OTP_TTL_MS = 5 * 60 * 1000L; // 5 phút
    private static final int MAX_ATTEMPTS = 5;

    /**
     * Nếu có backend/Cloud Function/Webhook gửi SMTP thật, điền URL tại đây.
     * Khi để trống, hệ thống chạy ở chế độ Demo Mailer (ghi Logcat + trả thông báo trạng thái).
     */
    private static final String EMAIL_WEBHOOK_URL = "";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient();
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    public interface GuiMaCallback {
        void onHoanTat(boolean thanhCong, boolean laCheDoDemo, String maDemo, String thongBao);
    }

    public static String taoMa4ChuSo() {
        int so = RANDOM.nextInt(10000);
        return String.format(Locale.US, "%04d", so);
    }

    public static void guiMaXacThuc(Context context, String email, GuiMaCallback callback) {
        String emailChuan = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        String maOtp = taoMa4ChuSo();
        long hetHanLuc = System.currentTimeMillis() + OTP_TTL_MS;

        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_EMAIL, emailChuan)
                .putString(KEY_CODE, maOtp)
                .putLong(KEY_EXPIRES_AT, hetHanLuc)
                .apply();

        Log.i(TAG, "[EduTier OTP] Email=" + emailChuan + " | Ma4So=" + maOtp + " | HetHanSau=5phut");

        if (EMAIL_WEBHOOK_URL.isEmpty()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (callback != null) {
                    callback.onHoanTat(
                            true,
                            true,
                            maOtp,
                            "Đã gửi mã xác thực 4 chữ số tới " + emailChuan + " (Chế độ Demo: mã test là " + maOtp + ", hiệu lực 5 phút)."
                    );
                }
            }, 350);
            return;
        }

        try {
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("to", emailChuan);
            bodyJson.put("subject", "Mã xác thực đặt lại mật khẩu EduTier");
            bodyJson.put("code", maOtp);

            Request request = new Request.Builder()
                    .url(EMAIL_WEBHOOK_URL)
                    .post(RequestBody.create(bodyJson.toString(), JSON_MEDIA_TYPE))
                    .build();

            HTTP_CLIENT.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Loi gui email qua webhook: " + e.getMessage());
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            callback.onHoanTat(false, false, null, "Không thể kết nối dịch vụ gửi email: " + e.getMessage());
                        }
                    });
                }

                @Override
                public void onResponse(Call call, Response response) {
                    boolean ok = response.isSuccessful();
                    response.close();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            if (ok) {
                                callback.onHoanTat(true, false, null, "Đã gửi mã xác thực 4 chữ số tới email " + emailChuan + ". Vui lòng kiểm tra hộp thư.");
                            } else {
                                callback.onHoanTat(false, false, null, "Dịch vụ gửi email trả về lỗi (" + response.code() + ").");
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Loi tao yeu cau gui mail: " + e.getMessage());
            if (callback != null) {
                callback.onHoanTat(false, false, null, "Lỗi khởi tạo yêu cầu gửi email.");
            }
        }
    }

    public static void xoaMa(Context context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }

    public static int getMaxAttempts() {
        return MAX_ATTEMPTS;
    }
}
