package com.example.myapplication;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiHelper {

    public static final int SO_CAU_TRAC_NGHIEM = 5;
    public static final int SO_Y_TOM_TAT = 5;

    private static final String API_KEY = BuildConfig.GEMINI_API_KEY;
    private static final String BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String[] FALLBACK_MODELS = {
            "gemini-3.8-flash",
            "gemini-3.6-flash",
            "gemini-3.5-flash-lite",
            "gemini-3-flash-preview"
    };
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final Set<String> DAP_AN_HOP_LE = new HashSet<>();
    private static final Pattern DONG_DANH_SO_PATTERN = Pattern.compile("^\\s*(\\d+)(?:[.)]|\\s*-)\\s+(.+)$");
    private static final Pattern CO_CHU_HOAC_SO_Y_NGHIA = Pattern.compile(".*[\\p{L}\\p{N}].*");

    static {
        DAP_AN_HOP_LE.add("A");
        DAP_AN_HOP_LE.add("B");
        DAP_AN_HOP_LE.add("C");
        DAP_AN_HOP_LE.add("D");
    }

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static class CauHoiTracNghiem {
        private final String cauHoi;
        private final String luaChonA;
        private final String luaChonB;
        private final String luaChonC;
        private final String luaChonD;
        private final String dapAnDung;
        private final String giaiThich;

        public CauHoiTracNghiem(
                String cauHoi,
                String luaChonA,
                String luaChonB,
                String luaChonC,
                String luaChonD,
                String dapAnDung,
                String giaiThich
        ) {
            this.cauHoi = cauHoi;
            this.luaChonA = luaChonA;
            this.luaChonB = luaChonB;
            this.luaChonC = luaChonC;
            this.luaChonD = luaChonD;
            this.dapAnDung = dapAnDung;
            this.giaiThich = giaiThich;
        }

        public String getCauHoi() {
            return cauHoi;
        }

        public String getLuaChonA() {
            return luaChonA;
        }

        public String getLuaChonB() {
            return luaChonB;
        }

        public String getLuaChonC() {
            return luaChonC;
        }

        public String getLuaChonD() {
            return luaChonD;
        }

        public String getDapAnDung() {
            return dapAnDung;
        }

        public String getGiaiThich() {
            return giaiThich;
        }

        public String layNoiDungLuaChon(String key) {
            if ("A".equals(key)) return luaChonA;
            if ("B".equals(key)) return luaChonB;
            if ("C".equals(key)) return luaChonC;
            if ("D".equals(key)) return luaChonD;
            return "";
        }
    }

    public interface AiCallback {
        void onSuccess(String resultText);
        void onError(String errorMessage);
    }

    public interface TracNghiemCallback {
        void onSuccess(List<CauHoiTracNghiem> danhSachCauHoi);
        void onError(String errorMessage);
    }

    private interface RawResponseCallback {
        void onRawSuccess(String rawText);
        void onRawError(String errorMessage);
    }

    private AiCallback taoSafeAiCallback(AiCallback callback) {
        AtomicBoolean daPhaiHoi = new AtomicBoolean(false);
        return new AiCallback() {
            @Override
            public void onSuccess(String resultText) {
                if (daPhaiHoi.compareAndSet(false, true)) {
                    mainHandler.post(() -> callback.onSuccess(resultText));
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (daPhaiHoi.compareAndSet(false, true)) {
                    mainHandler.post(() -> callback.onError(lamSachThongBaoLoi(errorMessage)));
                }
            }
        };
    }

    private TracNghiemCallback taoSafeTracNghiemCallback(TracNghiemCallback callback) {
        AtomicBoolean daPhaiHoi = new AtomicBoolean(false);
        return new TracNghiemCallback() {
            @Override
            public void onSuccess(List<CauHoiTracNghiem> danhSachCauHoi) {
                if (daPhaiHoi.compareAndSet(false, true)) {
                    mainHandler.post(() -> callback.onSuccess(danhSachCauHoi));
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (daPhaiHoi.compareAndSet(false, true)) {
                    mainHandler.post(() -> callback.onError(lamSachThongBaoLoi(errorMessage)));
                }
            }
        };
    }

    private String lamSachThongBaoLoi(String msg) {
        if (msg == null || msg.trim().isEmpty()) {
            return "Đã xảy ra lỗi khi gọi Gemini API.";
        }
        String cleaned = msg;
        if (API_KEY != null && !API_KEY.isEmpty()) {
            cleaned = cleaned.replace(API_KEY, "[REDACTED]");
        }
        return cleaned.replaceAll("([?&]key=)[^&\\s]+", "$1[REDACTED]");
    }

    public void tomTatHocLieu(String tieuDe, String noiDung, AiCallback callback) {
        if (callback == null) return;
        final AiCallback safeCb = taoSafeAiCallback(callback);

        String safeTitle = tieuDe != null ? tieuDe.trim() : "";
        String safeContent = noiDung != null ? noiDung.trim() : "";
        if (safeContent.isEmpty()) {
            safeCb.onError("Dữ liệu không hợp lệ: thiếu nội dung học liệu để tóm tắt.");
            return;
        }

        String prompt = "Hãy tóm tắt ngắn gọn, rõ ràng bằng tiếng Việt cho học liệu dưới đây thành ĐÚNG 5 ý chính.\n"
                + "Mỗi ý trình bày trên đúng 1 dòng bắt đầu lần lượt bằng \"1. \", \"2. \", \"3. \", \"4. \", \"5. \".\n"
                + "Không thêm tiêu đề phụ, lời mở đầu, lời kết hoặc dòng giải thích tách rời.\n"
                + "Tiêu đề: " + safeTitle + "\n"
                + "Nội dung: " + safeContent;

        guiYeuCauRaw(prompt, false, new RawResponseCallback() {
            @Override
            public void onRawSuccess(String rawText) {
                List<String> dsY = tachVaKiemTra5YChinh(rawText);
                if (dsY.size() != SO_Y_TOM_TAT) {
                    safeCb.onError(
                            "Dữ liệu không hợp lệ: phản hồi tóm tắt phải gồm đúng "
                                    + SO_Y_TOM_TAT
                                    + " dòng đánh số thứ tự 1 đến 5."
                    );
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < dsY.size(); i++) {
                    if (i > 0) sb.append("\n");
                    sb.append(i + 1).append(". ").append(dsY.get(i));
                }
                safeCb.onSuccess(sb.toString());
            }

            @Override
            public void onRawError(String errorMessage) {
                safeCb.onError(errorMessage);
            }
        });
    }

    public void tao5CauTracNghiem(String tieuDe, String noiDung, TracNghiemCallback callback) {
        if (callback == null) return;
        final TracNghiemCallback safeCb = taoSafeTracNghiemCallback(callback);

        String safeTitle = tieuDe != null ? tieuDe.trim() : "";
        String safeContent = noiDung != null ? noiDung.trim() : "";
        if (safeContent.isEmpty()) {
            safeCb.onError("Dữ liệu không hợp lệ: thiếu nội dung học liệu để tạo trắc nghiệm.");
            return;
        }

        String prompt = "Dựa trên học liệu dưới đây, hãy tạo ĐÚNG 5 câu hỏi trắc nghiệm khách quan bằng tiếng Việt.\n"
                + "Mỗi câu có đúng 4 lựa chọn A, B, C, D khác nhau và CHÍNH XÁC một đáp án đúng (\"A\", \"B\", \"C\" hoặc \"D\").\n"
                + "Chỉ trả về một đối tượng JSON hợp lệ theo đúng schema sau, không kèm markdown hay lời dẫn ngoài JSON:\n"
                + "{\n"
                + "  \"questions\": [\n"
                + "    {\n"
                + "      \"question\": \"Nội dung câu hỏi\",\n"
                + "      \"options\": {\n"
                + "        \"A\": \"Lựa chọn A\",\n"
                + "        \"B\": \"Lựa chọn B\",\n"
                + "        \"C\": \"Lựa chọn C\",\n"
                + "        \"D\": \"Lựa chọn D\"\n"
                + "      },\n"
                + "      \"correct_answer\": \"A\",\n"
                + "      \"explanation\": \"Giải thích ngắn gọn\"\n"
                + "    }\n"
                + "  ]\n"
                + "}\n"
                + "Tiêu đề: " + safeTitle + "\n"
                + "Nội dung: " + safeContent;

        guiYeuCauRaw(prompt, true, new RawResponseCallback() {
            @Override
            public void onRawSuccess(String rawText) {
                try {
                    List<CauHoiTracNghiem> parsed = phanTichVaKiemTraTracNghiem(rawText);
                    safeCb.onSuccess(parsed);
                } catch (JSONException e) {
                    safeCb.onError("Lỗi phân tích JSON trắc nghiệm: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    safeCb.onError("Dữ liệu không hợp lệ: " + e.getMessage());
                }
            }

            @Override
            public void onRawError(String errorMessage) {
                safeCb.onError(errorMessage);
            }
        });
    }

    private void guiYeuCauRaw(String prompt, boolean yeuCauJson, RawResponseCallback callback) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            mainHandler.post(() -> callback.onRawError("Lỗi API: chưa cấu hình GEMINI_API_KEY trong local.properties."));
            return;
        }

        try {
            JSONObject textPart = new JSONObject().put("text", prompt);
            JSONObject content = new JSONObject().put("parts", new JSONArray().put(textPart));
            JSONObject bodyJson = new JSONObject().put("contents", new JSONArray().put(content));
            if (yeuCauJson) {
                JSONObject genConfig = new JSONObject().put("responseMimeType", "application/json");
                bodyJson.put("generationConfig", genConfig);
            }
            thucThiGoiModel(0, bodyJson.toString(), callback);
        } catch (JSONException e) {
            mainHandler.post(() -> callback.onRawError("Lỗi phân tích JSON yêu cầu: " + e.getMessage()));
        }
    }

    private boolean laLoiMangHoacTimeout(IOException e) {
        return e instanceof UnknownHostException || e instanceof InterruptedIOException;
    }

    private void thucThiGoiModel(int index, String jsonPayload, RawResponseCallback callback) {
        if (index >= FALLBACK_MODELS.length) {
            mainHandler.post(() -> callback.onRawError("Lỗi API: tất cả model Gemini đều không phản hồi thành công."));
            return;
        }

        final String model = FALLBACK_MODELS[index];
        String url = BASE_URL + model + ":generateContent?key=" + API_KEY;

        RequestBody body = RequestBody.create(jsonPayload, JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (laLoiMangHoacTimeout(e) || index + 1 >= FALLBACK_MODELS.length) {
                    final String chiTiet = (e.getMessage() != null && !e.getMessage().trim().isEmpty())
                            ? e.getMessage()
                            : "không thể kết nối máy chủ";
                    mainHandler.post(() -> callback.onRawError("Lỗi mạng: " + chiTiet));
                    return;
                }
                thucThiGoiModel(index + 1, jsonPayload, callback);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                final int code;
                final boolean thanhCong;
                final String responseBody;
                try (Response res = response) {
                    code = res.code();
                    thanhCong = res.isSuccessful();
                    responseBody = res.body() != null ? res.body().string() : "";
                } catch (IOException ioEx) {
                    if (laLoiMangHoacTimeout(ioEx) || index + 1 >= FALLBACK_MODELS.length) {
                        final String loiDoc = ioEx.getMessage() != null ? ioEx.getMessage() : "lỗi đọc luồng dữ liệu";
                        mainHandler.post(() -> callback.onRawError("Lỗi mạng khi đọc phản hồi: " + loiDoc));
                        return;
                    }
                    thucThiGoiModel(index + 1, jsonPayload, callback);
                    return;
                }

                if (!thanhCong) {
                    String moTaLoi = trichXuatThongDiepLoiGemini(responseBody);
                    boolean nenThuModelTiep = coTheThuModelTiep(code, moTaLoi, responseBody);
                    if (nenThuModelTiep && index + 1 < FALLBACK_MODELS.length) {
                        thucThiGoiModel(index + 1, jsonPayload, callback);
                        return;
                    }
                    final String finalThongTinLoi = !moTaLoi.isEmpty()
                            ? moTaLoi
                            : (responseBody.isEmpty() ? ("mã HTTP " + code) : responseBody);
                    mainHandler.post(() -> callback.onRawError(
                            "Lỗi API (" + model + " · HTTP " + code + "): " + finalThongTinLoi
                    ));
                    return;
                }

                try {
                    final String extracted = tachNoiDungText(responseBody);
                    if (extracted.trim().isEmpty()) {
                        mainHandler.post(() -> callback.onRawError("Dữ liệu không hợp lệ: phản hồi từ Gemini trống."));
                        return;
                    }
                    mainHandler.post(() -> callback.onRawSuccess(extracted));
                } catch (JSONException jsonEx) {
                    final String loiJson = jsonEx.getMessage() != null ? jsonEx.getMessage() : "JSON không hợp lệ";
                    mainHandler.post(() -> callback.onRawError("Lỗi phân tích JSON phản hồi API: " + loiJson));
                }
            }
        });
    }

    private String trichXuatThongDiepLoiGemini(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return "";
        }
        try {
            JSONObject root = new JSONObject(responseBody);
            JSONObject errorObj = root.optJSONObject("error");
            if (errorObj == null) {
                return "";
            }
            String status = errorObj.optString("status", "").trim();
            String message = errorObj.optString("message", "").trim();
            if (!status.isEmpty() && !message.isEmpty()) {
                return status + ": " + message;
            }
            if (!message.isEmpty()) {
                return message;
            }
            return status;
        } catch (JSONException ignored) {
            return "";
        }
    }

    private boolean coTheThuModelTiep(int code, String moTaLoi, String rawBody) {
        String combined = ((moTaLoi != null ? moTaLoi : "") + " " + (rawBody != null ? rawBody : ""))
                .toLowerCase(Locale.ROOT);

        if (code == 401 || code == 403 || combined.contains("api_key_invalid")
                || combined.contains("permission_denied") || combined.contains("unauthenticated")) {
            return false;
        }

        if (code == 429 || code == 500 || code == 502 || code == 503 || code == 504) {
            return true;
        }

        boolean laLoiModel = combined.contains("model")
                || combined.contains("models/")
                || combined.contains("generatecontent");
        boolean khongTonTaiHoacKhongHoTro = combined.contains("not found")
                || combined.contains("not_found")
                || combined.contains("not supported")
                || combined.contains("is not supported");

        if (code == 404 || code == 400) {
            return laLoiModel && khongTonTaiHoacKhongHoTro;
        }

        return false;
    }

    private String tachNoiDungText(String rawJson) throws JSONException {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            throw new JSONException("Chuỗi JSON trống");
        }
        JSONObject root = new JSONObject(rawJson);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            throw new JSONException("Thiếu mảng candidates");
        }
        JSONObject firstCandidate = candidates.getJSONObject(0);
        JSONObject content = firstCandidate.optJSONObject("content");
        if (content == null) {
            throw new JSONException("Thiếu object content");
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            throw new JSONException("Thiếu mảng parts");
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            JSONObject partObj = parts.optJSONObject(i);
            if (partObj != null) {
                String partText = partObj.optString("text", "");
                if (!partText.trim().isEmpty()) {
                    if (sb.length() > 0) {
                        sb.append("\n");
                    }
                    sb.append(partText.trim());
                }
            }
        }
        return sb.toString().trim();
    }

    private List<String> tachVaKiemTra5YChinh(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String cleaned = rawText.replace("```", "").replace("**", "").trim();
        String[] lines = cleaned.split("\\r?\\n");
        List<String> items = new ArrayList<>(SO_Y_TOM_TAT);
        int soThuTuKyVong = 1;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            Matcher matcher = DONG_DANH_SO_PATTERN.matcher(trimmed);
            if (!matcher.matches()) {
                return Collections.emptyList();
            }

            String group1 = matcher.group(1);
            if (group1 == null) {
                return Collections.emptyList();
            }

            int soThuTu;
            try {
                soThuTu = Integer.parseInt(group1);
            } catch (NumberFormatException e) {
                return Collections.emptyList();
            }

            if (soThuTu != soThuTuKyVong) {
                return Collections.emptyList();
            }

            String noiDungY = chuanHoaNoiDungYChinh(matcher.group(2));
            if (!laNoiDungYChinhHopLe(noiDungY)) {
                return Collections.emptyList();
            }

            items.add(noiDungY);
            soThuTuKyVong++;
        }

        if (items.size() != SO_Y_TOM_TAT) {
            return Collections.emptyList();
        }
        return items;
    }

    private String chuanHoaNoiDungYChinh(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replaceAll("\\s+", " ").trim();
    }

    private boolean laNoiDungYChinhHopLe(String noiDung) {
        if (noiDung == null) {
            return false;
        }
        String s = noiDung.trim();
        if (s.length() < 3) {
            return false;
        }
        return CO_CHU_HOAC_SO_Y_NGHIA.matcher(s).matches();
    }

    private String chuanHoaDeSoSanhLuaChon(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replaceAll("\\s+", " ").trim().toLowerCase(Locale.ROOT);
    }

    private List<CauHoiTracNghiem> phanTichVaKiemTraTracNghiem(String rawText)
            throws JSONException, IllegalArgumentException {
        String jsonStr = trichXuatJsonObject(rawText);
        JSONObject root = new JSONObject(jsonStr);
        JSONArray questionsArray = root.optJSONArray("questions");
        if (questionsArray == null) {
            throw new IllegalArgumentException("thiếu mảng \"questions\"");
        }
        if (questionsArray.length() != SO_CAU_TRAC_NGHIEM) {
            throw new IllegalArgumentException(
                    "số lượng câu hỏi là " + questionsArray.length() + ", yêu cầu đúng " + SO_CAU_TRAC_NGHIEM + " câu"
            );
        }

        List<CauHoiTracNghiem> ketQua = new ArrayList<>(SO_CAU_TRAC_NGHIEM);
        for (int i = 0; i < questionsArray.length(); i++) {
            JSONObject qObj = questionsArray.optJSONObject(i);
            if (qObj == null) {
                throw new IllegalArgumentException("câu hỏi thứ " + (i + 1) + " không phải JSON object");
            }

            String cauHoi = qObj.optString("question", "").replaceAll("\\s+", " ").trim();
            if (cauHoi.isEmpty()) {
                throw new IllegalArgumentException("câu hỏi thứ " + (i + 1) + " thiếu nội dung \"question\"");
            }

            JSONObject optionsObj = qObj.optJSONObject("options");
            if (optionsObj == null) {
                throw new IllegalArgumentException("câu hỏi thứ " + (i + 1) + " thiếu object \"options\"");
            }

            String optA = optionsObj.optString("A", "").replaceAll("\\s+", " ").trim();
            String optB = optionsObj.optString("B", "").replaceAll("\\s+", " ").trim();
            String optC = optionsObj.optString("C", "").replaceAll("\\s+", " ").trim();
            String optD = optionsObj.optString("D", "").replaceAll("\\s+", " ").trim();

            if (optA.isEmpty() || optB.isEmpty() || optC.isEmpty() || optD.isEmpty()) {
                throw new IllegalArgumentException("câu hỏi thứ " + (i + 1) + " phải có đủ 4 lựa chọn A, B, C, D");
            }

            Set<String> tapLuaChonChuanHoa = new HashSet<>(4);
            tapLuaChonChuanHoa.add(chuanHoaDeSoSanhLuaChon(optA));
            tapLuaChonChuanHoa.add(chuanHoaDeSoSanhLuaChon(optB));
            tapLuaChonChuanHoa.add(chuanHoaDeSoSanhLuaChon(optC));
            tapLuaChonChuanHoa.add(chuanHoaDeSoSanhLuaChon(optD));
            if (tapLuaChonChuanHoa.size() < 4) {
                throw new IllegalArgumentException(
                        "câu hỏi thứ " + (i + 1) + " có các lựa chọn A, B, C, D bị trùng nhau"
                );
            }

            String dapAn = qObj.optString("correct_answer", "").trim().toUpperCase(Locale.ROOT);
            if (!DAP_AN_HOP_LE.contains(dapAn)) {
                throw new IllegalArgumentException(
                        "câu hỏi thứ " + (i + 1) + " có đáp án đúng không hợp lệ: \"" + dapAn + "\""
                );
            }

            String giaiThich = qObj.optString("explanation", "").replaceAll("\\s+", " ").trim();

            ketQua.add(new CauHoiTracNghiem(
                    cauHoi, optA, optB, optC, optD, dapAn, giaiThich
            ));
        }

        return ketQua;
    }

    private String trichXuatJsonObject(String raw) throws JSONException {
        if (raw == null) {
            throw new JSONException("Nội dung null");
        }
        String s = raw.trim();
        if (s.startsWith("```")) {
            s = s.replaceAll("^```[a-zA-Z]*\\s*", "");
            s = s.replaceAll("\\s*```$", "").trim();
        }
        int start = s.indexOf('{');
        int end = s.lastIndexOf('}');
        if (start == -1 || end == -1 || end <= start) {
            throw new JSONException("Không tìm thấy khối JSON hợp lệ");
        }
        return s.substring(start, end + 1);
    }
}