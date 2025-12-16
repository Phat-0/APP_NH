package com.example.da;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.da.model.NguoiDung;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class SessionManager {
    public String getPin() {
        return "1234";
    }

    private static final String PREF_NAME = "session_prefs";

    private static final String KEY_IS_CONFIGURED = "is_configured";
    private static final String KEY_SO_BAN = "so_ban";
    private static final String KEY_USER = "current_user";
    private final SharedPreferences prefs;
    private final Gson gson;
    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveConfig(int soBan) {
        prefs.edit()
                .putInt(KEY_SO_BAN, soBan)
                .putBoolean(KEY_IS_CONFIGURED, true)
                .apply();
    }

    public boolean isConfigured() {
        return prefs.getBoolean(KEY_IS_CONFIGURED, false);
    }

    public int getSoBan() {
        return prefs.getInt(KEY_SO_BAN, -1);
    }
    public void saveUser(NguoiDung user) {
        String json = gson.toJson(user);
        prefs.edit().putString(KEY_USER, json).apply();
    }

    public NguoiDung getUser() {
        String json = prefs.getString(KEY_USER, null);
        if (json == null) return null;
        try {
            return gson.fromJson(json, NguoiDung.class);
        } catch (JsonSyntaxException e) {
            e.printStackTrace();
            // Xóa dữ liệu lỗi nếu parse không được
            prefs.edit().remove(KEY_USER).apply();
            return null;
        }
    }

    public void clearUser() {
        prefs.edit().remove(KEY_USER).apply();
    }
    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
