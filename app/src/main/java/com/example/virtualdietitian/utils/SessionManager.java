package com.example.virtualdietitian.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF = "dietitian_session";
    private final SharedPreferences prefs;

    public SessionManager(Context ctx) {
        prefs = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void saveSession(int userId, String role, String email) {
        prefs.edit()
                .putInt("userId", userId)
                .putString("role", role)
                .putString("email", email)
                .putBoolean("logged", true)
                .apply();
    }

    public int getUserId() { return prefs.getInt("userId", -1); }
    public String getRole() { return prefs.getString("role", "user"); }
    public String getEmail() { return prefs.getString("email", ""); }
    public boolean isLogged() { return prefs.getBoolean("logged", false); }

    public void logout() { prefs.edit().clear().apply(); }
}
