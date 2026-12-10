package com.example.myapplication.util;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class TtsHelper {
    private static final String TAG = "TtsHelper";
    private static final int MAX_CHUNK_LENGTH = 350;

    private final Context appContext;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean isReady = false;
    private boolean isSpeaking = false;
    private String pendingText = null;
    private Listener listener;

    public interface Listener {
        void onReadyChanged(boolean ready);
        void onSpeakingChanged(boolean speaking);
        void onError(String message);
    }

    public TtsHelper(Context context, Listener listener) {
        this.appContext = context.getApplicationContext();
        this.listener = listener;
        initTts();
    }

    private void initTts() {
        tts = new TextToSpeech(appContext, status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) {
                isReady = false;
                Log.e(TAG, "Khởi tạo TextToSpeech thất bại. status=" + status);
                notifyReady(false);
                notifyError("Không thể khởi tạo bộ đọc tiếng Việt.");
                return;
            }

            if (!configureVietnamese()) {
                isReady = false;
                notifyReady(false);
                notifyError("Thiết bị chưa hỗ trợ hoặc thiếu gói giọng đọc tiếng Việt.");
                return;
            }

            tts.setSpeechRate(1.0f);
            tts.setPitch(1.0f);
            attachProgressListener();

            isReady = true;
            notifyReady(true);

            if (pendingText != null && !pendingText.trim().isEmpty()) {
                String textToSpeak = pendingText;
                pendingText = null;
                speak(textToSpeak);
            }
        });
    }

    private boolean configureVietnamese() {
        Locale viVN = new Locale("vi", "VN");
        int result = tts.setLanguage(viVN);
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Locale vi = new Locale("vi");
            result = tts.setLanguage(vi);
        }
        return result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
    }

    private void attachProgressListener() {
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override
            public void onStart(String utteranceId) {
                if (!isSpeaking) {
                    isSpeaking = true;
                    notifySpeaking(true);
                }
            }

            @Override
            public void onDone(String utteranceId) {
                if ("TTS_LAST_CHUNK".equals(utteranceId)) {
                    isSpeaking = false;
                    notifySpeaking(false);
                }
            }

            @Override
            @Deprecated
            public void onError(String utteranceId) {
                handleSpeakError("Lỗi khi phát giọng đọc tiếng Việt.");
            }

            @Override
            public void onError(String utteranceId, int errorCode) {
                handleSpeakError("Lỗi khi phát giọng đọc (mã lỗi: " + errorCode + ").");
            }
        });
    }

    private void handleSpeakError(String msg) {
        Log.e(TAG, msg);
        isSpeaking = false;
        notifySpeaking(false);
        notifyError(msg);
    }

    public boolean isReady() {
        return isReady;
    }

    public boolean isSpeaking() {
        return isSpeaking;
    }

    public void setSpeechRate(float rate) {
        if (tts != null && rate > 0f) {
            tts.setSpeechRate(rate);
        }
    }

    public void speak(String text) {
        if (text == null || text.trim().isEmpty()) {
            notifyError("Không có nội dung tóm tắt để đọc.");
            return;
        }

        if (tts == null) {
            notifyError("Bộ đọc chưa sẵn sàng.");
            return;
        }

        if (!isReady) {
            pendingText = text;
            return;
        }

        stopSpeakingOnly();

        List<String> chunks = splitText(text.trim(), MAX_CHUNK_LENGTH);
        if (chunks.isEmpty()) {
            notifyError("Nội dung tóm tắt rỗng.");
            return;
        }

        isSpeaking = true;
        notifySpeaking(true);

        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            String utteranceId = (i == chunks.size() - 1) ? "TTS_LAST_CHUNK" : "TTS_CHUNK_" + i;
            int queueMode = (i == 0) ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                Bundle params = new Bundle();
                tts.speak(chunk, queueMode, params, utteranceId);
            } else {
                HashMap<String, String> map = new HashMap<>();
                map.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId);
                tts.speak(chunk, queueMode, map);
            }
        }
    }

    private void stopSpeakingOnly() {
        if (tts != null) {
            tts.stop();
        }
    }

    public void stop() {
        pendingText = null;
        stopSpeakingOnly();
        if (isSpeaking) {
            isSpeaking = false;
            notifySpeaking(false);
        }
    }

    /**
     * Giải phóng tài nguyên TTS bắt buộc gọi ở onDestroy()
     */
    public void release() {
        pendingText = null;
        isReady = false;
        isSpeaking = false;
        listener = null;

        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
            } catch (Exception e) {
                Log.e(TAG, "Lỗi khi giải phóng TextToSpeech", e);
            } finally {
                tts = null;
            }
        }
        mainHandler.removeCallbacksAndMessages(null);
    }

    private List<String> splitText(String text, int maxLen) {
        List<String> chunks = new ArrayList<>();
        String[] sentences = text.split("(?<=[.!?\\n])\\s+");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            String s = sentence.trim();
            if (s.isEmpty()) continue;

            if (s.length() > maxLen) {
                if (current.length() > 0) {
                    chunks.add(current.toString().trim());
                    current.setLength(0);
                }
                for (int start = 0; start < s.length(); start += maxLen) {
                    int end = Math.min(s.length(), start + maxLen);
                    chunks.add(s.substring(start, end).trim());
                }
            } else {
                if (current.length() + s.length() + 1 > maxLen) {
                    chunks.add(current.toString().trim());
                    current.setLength(0);
                }
                if (current.length() > 0) {
                    current.append(" ");
                }
                current.append(s);
            }
        }

        if (current.length() > 0) {
            chunks.add(current.toString().trim());
        }
        return chunks;
    }

    private void notifyReady(boolean ready) {
        Listener l = this.listener;
        if (l != null) {
            mainHandler.post(() -> l.onReadyChanged(ready));
        }
    }

    private void notifySpeaking(boolean speaking) {
        Listener l = this.listener;
        if (l != null) {
            mainHandler.post(() -> l.onSpeakingChanged(speaking));
        }
    }

    private void notifyError(String message) {
        Listener l = this.listener;
        if (l != null) {
            mainHandler.post(() -> l.onError(message));
        }
    }
}