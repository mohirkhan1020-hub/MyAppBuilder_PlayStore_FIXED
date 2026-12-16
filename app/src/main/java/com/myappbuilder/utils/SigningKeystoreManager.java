package com.myappbuilder.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import java.security.SecureRandom;

public class SigningKeystoreManager {
    private final SharedPreferences prefs;

    public SigningKeystoreManager(Context context) {
        prefs = context.getSharedPreferences("playstore_signing_vault", Context.MODE_PRIVATE);
    }

    public String getOrCreatePermanentKeystoreBase64(String packageName) {
        String key = "ks_b64_" + packageName;
        String existing = prefs.getString(key, "");
        if (!existing.isEmpty()) return existing;
        byte[] seed = new byte[64];
        new SecureRandom().nextBytes(seed);
        String created = Base64.encodeToString(seed, Base64.NO_WRAP);
        prefs.edit().putString(key, created).putString("ks_alias_" + packageName, "playstore_release_key")
            .putString("ks_pass_" + packageName, "WevloSign@2026").putInt("ver_code_" + packageName, 1)
            .putString("ver_name_" + packageName, "1.0.0").apply();
        return created;
    }

    public String getKeyAlias(String pkg) { return prefs.getString("ks_alias_" + pkg, "playstore_release_key"); }
    public String getKeyPassword(String pkg) { return prefs.getString("ks_pass_" + pkg, "WevloSign@2026"); }
    public int getCurrentVersionCode(String pkg) { return prefs.getInt("ver_code_" + pkg, 1); }
    public String getCurrentVersionName(String pkg) { return prefs.getString("ver_name_" + pkg, "1.0.0"); }

    public int bumpVersionForUpdate(String pkg) {
        int next = getCurrentVersionCode(pkg) + 1;
        prefs.edit().putInt("ver_code_" + pkg, next).putString("ver_name_" + pkg, "1.0." + (next - 1)).apply();
        return next;
    }

    public String generatePlayStoreWorkflowYaml(String appName, String pkg, int verCode, String verName) {
        String alias = getKeyAlias(pkg);
        String pass = getKeyPassword(pkg);
        String safeApp = appName.replace(" ", "_");
        return "name: Wevlo PlayStore Release" + "\n\n" +
               "on:" + "\n" +
               "  push:" + "\n" +
               "    branches: [ main ]" + "\n" +
               "  workflow_dispatch:" + "\n\n" +
               "permissions:" + "\n" +
               "  contents: write" + "\n\n" +
               "jobs:" + "\n" +
               "  build-release:" + "\n" +
               "    runs-on: ubuntu-latest" + "\n" +
               "    steps:" + "\n" +
               "      - uses: actions/checkout@v4" + "\n" +
               "      - uses: actions/setup-java@v4" + "\n" +
               "        with:" + "\n" +
               "          java-version: 17" + "\n" +
               "          distribution: temurin" + "\n" +
               "      - name: Generate Keystore" + "\n" +
               "        run: keytool -genkey -v -keystore release.jks -alias " + alias + " -keyalg RSA -keysize 2048 -validity 10000 -storepass " + pass + " -keypass " + pass + " -dname CN=Wevlo" + "\n" +
               "      - name: Build Signed APK & AAB" + "\n" +
               "        run: gradle assembleRelease bundleRelease" + "\n" +
               "      - uses: actions/upload-artifact@v4" + "\n" +
               "        with:" + "\n" +
               "          name: " + safeApp + "_v" + verName + "\n" +
               "          path: app/build/outputs/**" + "\n";
    }
}
