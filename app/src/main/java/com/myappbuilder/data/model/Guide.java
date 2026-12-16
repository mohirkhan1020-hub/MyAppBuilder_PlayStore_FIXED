package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "guides")
public class Guide {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String category;
    public String description;
    public String content;
    public boolean isPro;

    public Guide(String title, String category, String description, String content, boolean isPro) {
        this.title = title;
        this.category = category;
        this.description = description;
        this.content = content;
        this.isPro = isPro;
    }
}
