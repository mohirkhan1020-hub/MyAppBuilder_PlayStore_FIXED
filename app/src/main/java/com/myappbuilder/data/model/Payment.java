package com.myappbuilder.data.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "payments")
public class Payment {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public double amount;
    public String method;
    public String trxId;
    public String status;
    public String date;

    public Payment(double amount, String method, String trxId, String status, String date) {
        this.amount = amount;
        this.method = method;
        this.trxId = trxId;
        this.status = status;
        this.date = date;
    }
}
