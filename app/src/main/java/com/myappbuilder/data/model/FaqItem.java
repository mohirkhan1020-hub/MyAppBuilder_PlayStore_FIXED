package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "faqs")
public class FaqItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String question;
    public String answer;
    public boolean expanded = false;

    public FaqItem(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }
}
