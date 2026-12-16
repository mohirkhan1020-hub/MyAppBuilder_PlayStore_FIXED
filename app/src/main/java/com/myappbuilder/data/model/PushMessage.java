package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "push_messages")
public class PushMessage {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String title;
    public String body;
    public String target;
    public String sentAt;

    public PushMessage(String title, String body, String target, String sentAt) {
        this.title = title;
        this.body = body;
        this.target = target;
        this.sentAt = sentAt;
    }
}
