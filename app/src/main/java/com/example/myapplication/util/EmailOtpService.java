package com.example.myapplication.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.myapplication.BuildConfig;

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

public class EmailOtpService {
    private static final String TAG = "EmailOtpService";
    private static final String PREF_NAME = "EDUTIER_OTP_PREFS";
    private static final String KEY_EMAIL = "OTP_EMAIL";
    private static final String KEY_CODE = "OTP_CODE";
    private static final String KEY_EXPIRES_AT = "OTP_EXPIRES_AT";

    public static final long OTP_TTL_MS = 5 * 60 * 1000L;
    private static final int MAX_ATTEMPTS = 5;

    private static final String EMAIL_WEBHOOK_URL = BuildConfig.EMAIL_WEBHOOK_URL;
    private static final String EMAIL_WEBHOOK_TOKEN = BuildConfig.EMAIL_WEBHOOK_TOKEN;

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor(chain -> {
                Request request = chain.request();
                Response response = chain.proceed(request);
                int code = response.code();
                Log.i(TAG, "[EduTier OTP] HTTP Interceptor - URL: " + request.url() + " | Method: " + request.method() + " | HTTP Code: " + code);

                if ((code == 301 || code == 302 || code == 303 || code == 307 || code == 308) && "POST".equalsIgnoreCase(request.method())) {
                    String location = response.header("Location");
                    if (location != null && !location.trim().isEmpty()) {
                        Log.i(TAG, "[EduTier OTP] Handling redirect (" + code + ") for POST request to: " + location);
                        response.close();
                        Request.Builder redirectedBuilder = new Request.Builder()
                                .url(location)
                                .post(request.body());
                        for (String name : request.headers().names()) {
                            for (String value : request.headers().values(name)) {
                                redirectedBuilder.addHeader(name, value);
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

        if (EMAIL_WEBHOOK_URL == null || EMAIL_WEBHOOK_URL.trim().isEmpty()) {
            String errorMsg = "[EduTier OTP] Lỗi: EMAIL_WEBHOOK_URL đang bị trống (rỗng) trong local.properties / BuildConfig. Không thể gửi email OTP thật!";
            Log.e(TAG, errorMsg);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (callback != null) {
                    callback.onHoanTat(
                            false,
                            false,
                            null,
                            "Lỗi cấu hình: EMAIL_WEBHOOK_URL chưa được thiết lập. Vui lòng cấu hình URL webhook trong local.properties để gửi OTP thật."
                    );
                }
            }, 350);
            return;
        }

        try {
            JSONObject bodyJson = new JSONObject();
            bodyJson.put("email", emailChuan);
            bodyJson.put("otp", maOtp);
            bodyJson.put("token", EMAIL_WEBHOOK_TOKEN != null ? EMAIL_WEBHOOK_TOKEN : "");
            bodyJson.put("to", emailChuan);
            bodyJson.put("code", maOtp);
            bodyJson.put("subject", "Mã xác thực đặt lại mật khẩu EduTier");

            String jsonPayload = bodyJson.toString();
            Log.i(TAG, "[EduTier OTP] Chuẩn bị gọi URL: " + EMAIL_WEBHOOK_URL + " | Request Method: POST");
            Log.i(TAG, "[EduTier OTP] JSON Body (email, otp, token): " + jsonPayload);

            Request.Builder requestBuilder = new Request.Builder()
                    .url(EMAIL_WEBHOOK_URL)
                    .post(RequestBody.create(jsonPayload, JSON_MEDIA_TYPE));

            if (EMAIL_WEBHOOK_TOKEN != null && !EMAIL_WEBHOOK_TOKEN.trim().isEmpty()) {
                String token = EMAIL_WEBHOOK_TOKEN.trim();
                String authHeader = token.toLowerCase(Locale.ROOT).startsWith("bearer ") ? token : "Bearer " + token;
                requestBuilder.addHeader("Authorization", authHeader);
                requestBuilder.addHeader("X-Webhook-Token", token);
                Log.i(TAG, "[EduTier OTP] Đã đính kèm Authorization & X-Webhook-Token vào header.");
            }

            Request request = requestBuilder.build();

            HTTP_CLIENT.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "[EduTier OTP] Gửi email OTP thất bại qua webhook (Exception) - URL: " + call.request().url() + " | Method: " + call.request().method() + " | Exception: " + e.getMessage(), e);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            callback.onHoanTat(false, false, null, "Không thể kết nối dịch vụ gửi email: " + e.getMessage());
                        }
                    });
                }

                @Override
                public void onResponse(Call call, Response response) {
                    int code = response.code();
                    String responseBody = "";
                    try {
                        if (response.body() != null) {
                            responseBody = response.body().string();
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "[EduTier OTP] Lỗi đọc response body: " + e.getMessage(), e);
                    }
                    response.close();

                    boolean successful = response.isSuccessful();
                    if (successful) {
                        Log.i(TAG, "[EduTier OTP] Gửi email OTP thành công qua webhook. URL: " + call.request().url() + " | Method: " + call.request().method() + " | Mã HTTP (Status code): " + code + " | Response: " + responseBody);
                    } else {
                        Log.e(TAG, "[EduTier OTP] Gửi email OTP thất bại qua webhook. URL: " + call.request().url() + " | Method: " + call.request().method() + " | Mã HTTP (Status code 302/401/403/405/...): " + code + " | Response/Error: " + responseBody);
                    }

                    String errorMsg = "Dịch vụ gửi email trả về lỗi (" + code + ")";
                    if (!responseBody.isEmpty()) {
                        errorMsg += ": " + responseBody;
                    }
                    final String finalErrorMsg = errorMsg;

                    new Handler(Looper.getMainLooper()).post(() -> {
                        if (callback != null) {
                            if (successful) {
                                callback.onHoanTat(true, false, null, "Đã gửi mã xác thực 4 chữ số tới email " + emailChuan + ". Vui lòng kiểm tra hộp thư.");
                            } else {
                                callback.onHoanTat(false, false, null, finalErrorMsg);
                            }
                        }
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "[EduTier OTP] Lỗi khởi tạo yêu cầu gửi mail (Exception): " + e.getMessage(), e);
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