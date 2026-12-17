package com.example.myapplication.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "EduTierSession";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USER_ROLE = "userRole"; // "USER" hoặc "ADMIN"

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(String userId, String role) {
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_USER_ROLE, role);
        editor.apply();
    }

    public String getUserId() {
        return pref.getString(KEY_USER_ID, "user_01");
    }

    public String getUserRole() {
        return pref.getString(KEY_USER_ROLE, "USER");
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getUserRole());
    }
}
