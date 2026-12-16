package com.myappbuilder.data.local;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class PrefsManager {
    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences("myappbuilder_prefs", Context.MODE_PRIVATE);
    }

    public boolean isLoggedIn() { return prefs.getBoolean("isLoggedIn", false); }
    public void setLoggedIn(boolean v) { prefs.edit().putBoolean("isLoggedIn", v).apply(); }

    public String getGithubUsername() { return prefs.getString("gh_user", ""); }
    public void setGithubUsername(String v) { prefs.edit().putString("gh_user", v).apply(); }

    public String getGithubToken() { return prefs.getString("gh_token", ""); }
    public void setGithubToken(String v) { prefs.edit().putString("gh_token", v).apply(); }

    public String getGithubAvatar() { return prefs.getString("gh_avatar", ""); }
    public void setGithubAvatar(String v) { prefs.edit().putString("gh_avatar", v).apply(); }

    public int getGithubReposCount() { return prefs.getInt("gh_repos", 0); }
    public void setGithubReposCount(int v) { prefs.edit().putInt("gh_repos", v).apply(); }

    // 100% ALL FEATURES FREE & UNLOCKED FOR ALL USERS
    public boolean isPro() { return true; }
    public void setPro(boolean pro) { prefs.edit().putBoolean("isPro", true).apply(); }

    public int getWalletBalance() { return prefs.getInt("walletBalance", 9999); }
    public void setWalletBalance(int balance) { prefs.edit().putInt("walletBalance", balance).apply(); }

    public String getUserName() { return prefs.getString("userName", "GitHub Developer"); }
    public void setUserName(String name) { prefs.edit().putString("userName", name).apply(); }

    public String getUserEmail() { return prefs.getString("userEmail", "dev@github.com"); }
    public void setUserEmail(String email) { prefs.edit().putString("userEmail", email).apply(); }

    public boolean isDarkTheme() { return prefs.getBoolean("theme_dark", true); }
    public void setDarkTheme(boolean dark) {
        prefs.edit().putBoolean("theme_dark", dark).apply();
        AppCompatDelegate.setDefaultNightMode(dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    public boolean isNotificationsEnabled() { return prefs.getBoolean("notificationsEnabled", true); }
    public void setNotificationsEnabled(boolean enabled) { prefs.edit().putBoolean("notificationsEnabled", enabled).apply(); }

    public boolean isAutoSave() { return prefs.getBoolean("autoSave", true); }
    public void setAutoSave(boolean autoSave) { prefs.edit().putBoolean("autoSave", autoSave).apply(); }

    public void logout() {
        prefs.edit().putBoolean("isLoggedIn", false).putString("gh_token", "").apply();
    }
}
