package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "glossary")
public class GlossaryItem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String term;
    public String definition;

    public GlossaryItem(String term, String definition) {
        this.term = term;
        this.definition = definition;
    }
}
