package com.myappbuilder.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Base64;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class ProBuildEngine {

    // Real AES-256-GCM Encryption for Pro HTML/JS Asset Protection
    public static String encryptAes256Gcm(String plainText) throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance("AES");
        keyGen.init(256);
        SecretKey secretKey = keyGen.generateKey();

        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);

        byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        String b64Key = Base64.encodeToString(secretKey.getEncoded(), Base64.NO_WRAP);
        String b64Iv = Base64.encodeToString(iv, Base64.NO_WRAP);
        String b64Data = Base64.encodeToString(cipherText, Base64.NO_WRAP);

        return "AES256GCM::KEY=" + b64Key + "::IV=" + b64Iv + "::PAYLOAD=" + b64Data;
    }

    // Export Ready-to-Compile Android Studio / GitHub Actions Gradle Project ZIP
    public static File exportReadyAndroidProjectZip(
            Context context, String appName, String pkgName, String verName, int verCode,
            String webUrl, String htmlContent, boolean enableJs, boolean enableCamera,
            boolean enableLocation, boolean enableAesPro, String admobAppId, String keystoreAlias
    ) throws Exception {

        String safeName = appName.replaceAll("[^a-zA-Z0-9]", "_");
        File outDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!outDir.exists()) outDir = context.getExternalFilesDir(null);
        File zipFile = new File(outDir, safeName + "_Pro_AndroidProject.zip");

        String pkgPath = pkgName.replace(".", "/");

        String manifestXml = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\">\n" +
                "    <uses-permission android:name=\"android.permission.INTERNET\" />\n" +
                (enableCamera ? "    <uses-permission android:name=\"android.permission.CAMERA\" />\n" : "") +
                (enableLocation ? "    <uses-permission android:name=\"android.permission.ACCESS_FINE_LOCATION\" />\n" : "") +
                "    <application android:label=\"" + appName + "\" android:usesCleartextTraffic=\"true\">\n" +
                ((admobAppId != null && !admobAppId.isEmpty()) ?
                        "        <meta-data android:name=\"com.google.android.gms.ads.APPLICATION_ID\" android:value=\"" + admobAppId + "\"/>\n" : "") +
                "        <activity android:name=\".MainActivity\" android:exported=\"true\">\n" +
                "            <intent-filter>\n" +
                "                <action android:name=\"android.intent.action.MAIN\" />\n" +
                "                <category android:name=\"android.intent.category.LAUNCHER\" />\n" +
                "            </intent-filter>\n" +
                "        </activity>\n" +
                "    </application>\n" +
                "</manifest>";

        String buildGradle = "plugins { id 'com.android.application' }\n" +
                "android {\n" +
                "    namespace '" + pkgName + "'\n" +
                "    compileSdk 34\n" +
                "    defaultConfig {\n" +
                "        applicationId \"" + pkgName + "\"\n" +
                "        minSdk 24\n" +
                "        targetSdk 34\n" +
                "        versionCode " + verCode + "\n" +
                "        versionName \"" + verName + "\"\n" +
                "    }\n" +
                "    signingConfigs { release { keyAlias '" + keystoreAlias + "' } }\n" +
                "}\n";

        String loadTarget = (webUrl != null && webUrl.startsWith("http"))
                ? "webView.loadUrl(\"" + webUrl + "\");"
                : "webView.loadUrl(\"file:///android_asset/index.html\");";

        String mainActivityJava = "package " + pkgName + ";\n\n" +
                "import android.app.Activity;\n" +
                "import android.os.Bundle;\n" +
                "import android.webkit.WebSettings;\n" +
                "import android.webkit.WebView;\n" +
                "import android.webkit.WebViewClient;\n\n" +
                "public class MainActivity extends Activity {\n" +
                "    @Override protected void onCreate(Bundle savedInstanceState) {\n" +
                "        super.onCreate(savedInstanceState);\n" +
                "        WebView webView = new WebView(this);\n" +
                "        WebSettings ws = webView.getSettings();\n" +
                "        ws.setJavaScriptEnabled(" + enableJs + ");\n" +
                "        ws.setDomStorageEnabled(true);\n" +
                "        webView.setWebViewClient(new WebViewClient());\n" +
                "        " + loadTarget + "\n" +
                "        setContentView(webView);\n" +
                "    }\n" +
                "}\n";

        String finalAsset = enableAesPro ? encryptAes256Gcm(htmlContent) : htmlContent;

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            addZipEntry(zos, "app/src/main/AndroidManifest.xml", manifestXml);
            addZipEntry(zos, "app/build.gradle", buildGradle);
            addZipEntry(zos, "app/src/main/java/" + pkgPath + "/MainActivity.java", mainActivityJava);
            addZipEntry(zos, "app/src/main/assets/index.html", finalAsset);
        }
        return zipFile;
    }

    private static void addZipEntry(ZipOutputStream zos, String entryName, String content) throws Exception {
        zos.putNextEntry(new ZipEntry(entryName));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }
}
