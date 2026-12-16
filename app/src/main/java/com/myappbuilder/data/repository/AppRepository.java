package com.myappbuilder.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.myappbuilder.data.local.*;
import com.myappbuilder.data.model.*;
import java.util.List;

public class AppRepository {
    private final AppDao dao;

    public AppRepository(Application app) {
        dao = AppDatabase.getDatabase(app).appDao();
    }

    public LiveData<List<Project>> getAllProjects() { return dao.getAllProjects(); }
    public LiveData<List<Project>> getPublicLabProjects() { return dao.getPublicLabProjects(); }
    public LiveData<List<Payment>> getAllPayments() { return dao.getAllPayments(); }
    public LiveData<List<WalletTransaction>> getAllWalletTransactions() { return dao.getAllWalletTransactions(); }
    public LiveData<List<FileItem>> getAllFiles() { return dao.getAllFiles(); }
    public LiveData<List<PushMessage>> getAllPushMessages() { return dao.getAllPushMessages(); }
    public LiveData<List<Guide>> getAllGuides() { return dao.getAllGuides(); }
    public LiveData<List<FaqItem>> getAllFaqs() { return dao.getAllFaqs(); }
    public LiveData<List<GlossaryItem>> getAllGlossary() { return dao.getAllGlossary(); }
    public LiveData<List<BuildLog>> getLogsForProject(int projectId) { return dao.getLogsForProject(projectId); }

    public void insertProject(Project p) { AppDatabase.databaseWriteExecutor.execute(() -> dao.insertProject(p)); }
    public void updateProject(Project p) {
        p.updatedAt = System.currentTimeMillis();
        AppDatabase.databaseWriteExecutor.execute(() -> dao.updateProject(p));
    }
    public void deleteProject(Project p) { AppDatabase.databaseWriteExecutor.execute(() -> dao.deleteProject(p)); }

    public void addWalletFunds(double amount, String method, String trxId, String date) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            dao.insertPayment(new Payment(amount, method, trxId, "Success", date));
            dao.insertWalletTransaction(new WalletTransaction(amount, "credit", method + " Top-up (" + trxId + ")", date));
        });
    }

    public void insertFile(FileItem f) { AppDatabase.databaseWriteExecutor.execute(() -> dao.insertFile(f)); }
    public void deleteFile(FileItem f) { AppDatabase.databaseWriteExecutor.execute(() -> dao.deleteFile(f)); }
    public void insertPushMessage(PushMessage m) { AppDatabase.databaseWriteExecutor.execute(() -> dao.insertPushMessage(m)); }
}
