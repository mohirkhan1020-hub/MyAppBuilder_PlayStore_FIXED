package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "projects")
public class Project {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String type;
    public String html;
    public String css;
    public String js;
    public String url;
    public String packageName;
    public String versionName;
    public int versionCode;
    public String iconRes;
    public String permissions;
    public boolean isPublic;
    public long createdAt;
    public long updatedAt;

    public Project(String name, String type, String html, String css, String js,
                   String url, String packageName, String versionName, int versionCode,
                   String iconRes, String permissions, boolean isPublic) {
        this.name = name;
        this.type = type;
        this.html = html;
        this.css = css;
        this.js = js;
        this.url = url;
        this.packageName = packageName;
        this.versionName = versionName;
        this.versionCode = versionCode;
        this.iconRes = iconRes;
        this.permissions = permissions;
        this.isPublic = isPublic;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
}
