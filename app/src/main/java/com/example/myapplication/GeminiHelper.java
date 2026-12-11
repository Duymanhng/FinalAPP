package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiHelper {

    private static final String API_KEY = "DAN_KEY_API_GEMINI_CUA_BAN";
    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String[] FALLBACK_MODELS = {
            "gemini-3.8-flash",
            "gemini-3.6-flash",
            "gemini-3.5-flash-lite",
            "gemini-3-flash-preview"
    };
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface AiCallback {
        void onSuccess(String resultText);
        void onError(String errorMessage);
    }

    public void tomTatHocLieu(String tieuDe, String noiDung, AiCallback callback) {
        String safeTitle = tieuDe != null ? tieuDe.trim() : "";
        String safeContent = noiDung != null ? noiDung.trim() : "";
        String prompt = "Hãy tóm tắt ngắn gọn, rõ ý chính bằng tiếng Việt cho học liệu sau.\n"
                + "Tiêu đề: " + safeTitle + "\n"
                + "Nội dung: " + safeContent;
        guiYeuCau(prompt, callback);
    }

    public void tao5CauTracNghiem(String tieuDe, String noiDung, AiCallback callback) {
        String safeTitle = tieuDe != null ? tieuDe.trim() : "";
        String safeContent = noiDung != null ? noiDung.trim() : "";
        String prompt = "Dựa trên học liệu dưới đây, hãy tạo đúng 5 câu hỏi trắc nghiệm khách quan bằng tiếng Việt "
                + "(mỗi câu có 4 lựa chọn A, B, C, D và ghi rõ đáp án đúng ở cuối mỗi câu).\n"
                + "Tiêu đề: " + safeTitle + "\n"
                + "Nội dung: " + safeContent;
        guiYeuCau(prompt, callback);
    }

    private void guiYeuCau(String prompt, AiCallback callback) {
        if (callback == null) {
            return;
        }
        if (API_KEY == null || API_KEY.trim().isEmpty() || "YOUR_GEMINI_API_KEY".equals(API_KEY.trim())) {
            mainHandler.post(() -> callback.onError("Chưa cấu hình Gemini API Key trong GeminiHelper."));
            return;
        }

        try {
            JSONObject textPart = new JSONObject().put("text", prompt);
            JSONObject content = new JSONObject().put("parts", new JSONArray().put(textPart));
            JSONObject bodyJson = new JSONObject().put("contents", new JSONArray().put(content));
            String jsonPayload = bodyJson.toString();

            thucThiGoiModel(0, jsonPayload, callback);
        } catch (JSONException e) {
            mainHandler.post(() -> callback.onError("Lỗi tạo dữ liệu JSON: " + e.getMessage()));
        }
    }

    private void thucThiGoiModel(int index, String jsonPayload, AiCallback callback) {
        if (index >= FALLBACK_MODELS.length) {
            mainHandler.post(() -> callback.onError("Tất cả model Gemini đều không phản hồi thành công."));
            return;
        }

        String model = FALLBACK_MODELS[index];
        String url = BASE_URL + model + ":generateContent?key=" + API_KEY;

        RequestBody body = RequestBody.create(jsonPayload, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (index + 1 < FALLBACK_MODELS.length) {
                    thucThiGoiModel(index + 1, jsonPayload, callback);
                } else {
                    mainHandler.post(() -> callback.onError("Lỗi kết nối mạng: " + e.getMessage()));
                }
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody;
                try (Response res = response) {
                    responseBody = res.body() != null ? res.body().string() : "";
                    int code = res.code();

                    if (!res.isSuccessful()) {
                        boolean nenThuModelTiep = (code == 400 || code == 404 || code == 429 || code == 500 || code == 503);
                        if (nenThuModelTiep && index + 1 < FALLBACK_MODELS.length) {
                            thucThiGoiModel(index + 1, jsonPayload, callback);
                            return;
                        }
                        mainHandler.post(() -> callback.onError("Model " + model + " lỗi (" + code + "): " + responseBody));
                        return;
                    }
                }

                String extracted = tachNoiDungText(responseBody);
                mainHandler.post(() -> callback.onSuccess(extracted));
            }
        });
    }

    private String tachNoiDungText(String rawJson) {
        try {
            JSONObject root = new JSONObject(rawJson);
            JSONArray candidates = root.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                return "Không nhận được phản hồi từ Gemini.";
            }
            JSONObject content = candidates.getJSONObject(0).optJSONObject("content");
            if (content == null) {
                return "Phản hồi không có nội dung.";
            }
            JSONArray parts = content.optJSONArray("parts");
            if (parts == null || parts.length() == 0) {
                return "Phản hồi trống.";
            }

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                String partText = parts.getJSONObject(i).optString("text", "");
                if (!partText.isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append("\n");
                    }
                    sb.append(partText);
                }
            }
            String result = sb.toString().trim();
            return result.isEmpty() ? "Phản hồi trống." : result;
        } catch (JSONException e) {
            return "Lỗi đọc kết quả phản hồi: " + e.getMessage();
        }
    }
}