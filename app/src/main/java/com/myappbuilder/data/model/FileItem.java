package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "files")
public class FileItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String path;
    public long size;
    public String mimeType;
    public String date;

    public FileItem(String name, String path, long size, String mimeType, String date) {
        this.name = name;
        this.path = path;
        this.size = size;
        this.mimeType = mimeType;
        this.date = date;
    }
}
