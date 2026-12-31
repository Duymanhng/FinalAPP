package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.myapplication.BuildConfig;

import org.json.JSONObject;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class EmailOtpService {
    private static final String TAG = "EmailOtpService";
    private static final String PREF_NAME = "EDUTIER_OTP_PREFS";
    private static final String KEY_EMAIL = "OTP_EMAIL";
    private static final String KEY_EXPIRES_AT = "OTP_EXPIRES_AT";

    public static final long OTP_TTL_MS = 5 * 60 * 1000L;
    private static final int MAX_ATTEMPTS = 5;

    private static final String EMAIL_WEBHOOK_URL = BuildConfig.EMAIL_WEBHOOK_URL;
    private static final String EMAIL_WEBHOOK_TOKEN = BuildConfig.EMAIL_WEBHOOK_TOKEN;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .addInterceptor(chain -> {
                Request request = chain.request();
                Response response = chain.proceed(request);
                int code = response.code();

                if ((code == 301 || code == 302 || code == 303 || code == 307 || code == 308)
                        && "POST".equalsIgnoreCase(request.method())) {
                    String location = response.header("Location");
                    if (laRedirectHopLe(location)) {
                        response.close();
                        Uri targetUri = Uri.parse(location);
                        String originalHost = request.url().host();
                        boolean cungHost = originalHost.equalsIgnoreCase(targetUri.getHost());

                        Request.Builder redirectedBuilder = new Request.Builder()
                                .url(location)
                                .post(request.body());
                        if (cungHost) {
                            for (String name : request.headers().names()) {
                                for (String value : request.headers().values(name)) {
                                    redirectedBuilder.addHeader(name, value);
                                }
                            }
                        }
                        return chain.proceed(redirectedBuilder.build());
                    }
                }
                return response;
            })
            .build();
    private static final MediaType JSON_MEDIA_TYPE = MediaType.get("application/json; charset=utf-8");

    public interface GuiMaCallback {
        void onHoanTat(boolean thanhCong, boolean laCheDoDemo, String maDemo, String thongBao);
    }

    private static boolean laRedirectHopLe(String location) {
        if (location == null || location.trim().isEmpty()) return false;
        Uri uri = Uri.parse(location.trim());
        String scheme = uri.getScheme();
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(scheme) || host == null) return false;
        String h = host.toLowerCase(Locale.ROOT);
        return h.equals("script.google.com") || h.equals("script.googleusercontent.com");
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
                .putLong(KEY_EXPIRES_AT, hetHanLuc)
                .remove("OTP_CODE")
                .apply();

        if (EMAIL_WEBHOOK_URL == null || EMAIL_WEBHOOK_URL.trim().isEmpty()) {
            new Handler(Looper.getMainLooper()).post(() -> {
                if (callback != null) {
                    callback.onHoanTat(false, false, null, "Chức năng gửi email OTP chưa được cấu hình máy chủ.");
                }
            });
            return;
        }

        try {
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("email", emailChuan);
            bodyJson.put("otp", maOtp);
            if (EMAIL_WEBHOOK_TOKEN != null && !EMAIL_WEBHOOK_TOKEN.trim().isEmpty()) {
                bodyJson.put("token", EMAIL_WEBHOOK_TOKEN.trim());
            }
            bodyJson.put("to", emailChuan);
            bodyJson.put("subject", "Mã xác thực đặt lại mật khẩu EduTier");
            bodyJson.put("code", maOtp);

            Request.Builder requestBuilder = new Request.Builder()
                    .url(EMAIL_WEBHOOK_URL)
                    .post(RequestBody.create(bodyJson.toString(), JSON_MEDIA_TYPE));

            if (EMAIL_WEBHOOK_TOKEN != null && !EMAIL_WEBHOOK_TOKEN.trim().isEmpty()) {
                String token = EMAIL_WEBHOOK_TOKEN.trim();
                String authHeader = token.toLowerCase(Locale.ROOT).startsWith("bearer ") ? token : "Bearer " + token;
                requestBuilder.addHeader("Authorization", authHeader);
                requestBuilder.addHeader("X-Webhook-Token", token);
            }

            HTTP_CLIENT.newCall(requestBuilder.build()).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Gui email OTP that bai");
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            callback.onHoanTat(false, false, null, "Không thể kết nối dịch vụ gửi email.");
                        }
                    });
                }

                @Override
                public void onResponse(Call call, Response response) {
                    int code = response.code();
                    boolean successful = response.isSuccessful();
                    response.close();
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            if (successful) {
                                callback.onHoanTat(true, false, null, "Đã gửi yêu cầu xác thực tới " + emailChuan + ".");
                            } else {
                                callback.onHoanTat(false, false, null, "Dịch vụ gửi email trả về lỗi (" + code + ").");
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Loi tao yeu cau gui mail");
            if (callback != null) {
                callback.onHoanTat(false, false, null, "Lỗi khởi tạo yêu cầu gửi email.");
            }
        }
    }

    public static void xoaMa(Context context) {
        if (context == null) return;
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }

    public static int getMaxAttempts() {
        return MAX_ATTEMPTS;
    }
}
