package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "build_logs")
public class BuildLog {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int projectId;
    public String line;
    public long timestamp;

    public BuildLog(int projectId, String line) {
        this.projectId = projectId;
        this.line = line;
        this.timestamp = System.currentTimeMillis();
    }
}
