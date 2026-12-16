package com.myappbuilder.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Environment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class QrAndArchiveUtils {

    // Generate crisp QR Code Bitmap for easy mobile scan & download
    public static Bitmap generateQrBitmap(String content, int sizePx) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx);
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565);
        for (int x = 0; x < sizePx; x++) {
            for (int y = 0; y < sizePx; y++) {
                bmp.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
            }
        }
        return bmp;
    }

    // Import & extract any ZIP file chosen from phone storage into memory map
    public static Map<String, String> importZipFromUri(Context context, Uri zipUri) throws Exception {
        Map<String, String> extracted = new LinkedHashMap<>();
        try (InputStream is = context.getContentResolver().openInputStream(zipUri);
             ZipInputStream zis = new ZipInputStream(is)) {
            ZipEntry entry;
            byte[] buffer = new byte[4096];
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {
                    String name = entry.getName();
                    // Strip leading root folder if all files are nested inside one top folder
                    if (name.contains("/") && name.indexOf("/") == name.lastIndexOf("/") && name.startsWith("MyAppBuilder")) {
                        name = name.substring(name.indexOf("/") + 1);
                    }
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    int len;
                    while ((len = zis.read(buffer)) != -1) {
                        baos.write(buffer, 0, len);
                    }
                    extracted.put(name, baos.toString(StandardCharsets.UTF_8.name()));
                }
                zis.closeEntry();
            }
        }
        return extracted;
    }

    // Export all project files into a downloadable ZIP in Downloads folder
    public static File exportAllFilesToZip(Context context, String zipFileName, Map<String, String> files) throws Exception {
        File outDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!outDir.exists()) outDir = context.getExternalFilesDir(null);
        File outFile = new File(outDir, zipFileName);

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outFile))) {
            for (Map.Entry<String, String> e : files.entrySet()) {
                if (e.getValue() == null) continue;
                zos.putNextEntry(new ZipEntry(e.getKey()));
                zos.write(e.getValue().getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
            }
        }
        return outFile;
    }

    // Export single active file as plain text (.txt / source file) to Downloads folder
    public static File exportSingleFileAsText(Context context, String fileName, String content) throws Exception {
        File outDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!outDir.exists()) outDir = context.getExternalFilesDir(null);
        String safeName = fileName.replace("/", "_") + ".txt";
        File outFile = new File(outDir, safeName);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write((content != null ? content : "").getBytes(StandardCharsets.UTF_8));
        }
        return outFile;
    }
}
