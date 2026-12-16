package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wallet_transactions")
public class WalletTransaction {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public double amount;
    public String type;
    public String note;
    public String date;

    public WalletTransaction(double amount, String type, String note, String date) {
        this.amount = amount;
        this.type = type;
        this.note = note;
        this.date = date;
    }
}
