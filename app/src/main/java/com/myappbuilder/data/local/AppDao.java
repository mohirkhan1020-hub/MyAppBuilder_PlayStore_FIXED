package com.myappbuilder.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.myappbuilder.data.model.*;
import java.util.List;

@Dao
public interface AppDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    LiveData<List<Project>> getAllProjects();

    @Query("SELECT * FROM projects WHERE isPublic = 1 ORDER BY id DESC")
    LiveData<List<Project>> getPublicLabProjects();

    @Insert long insertProject(Project project);
    @Update void updateProject(Project project);
    @Delete void deleteProject(Project project);

    @Query("SELECT * FROM payments ORDER BY id DESC")
    LiveData<List<Payment>> getAllPayments();
    @Insert void insertPayment(Payment payment);

    @Query("SELECT * FROM wallet_transactions ORDER BY id DESC")
    LiveData<List<WalletTransaction>> getAllWalletTransactions();
    @Insert void insertWalletTransaction(WalletTransaction trx);

    @Query("SELECT * FROM files ORDER BY id DESC")
    LiveData<List<FileItem>> getAllFiles();
    @Insert void insertFile(FileItem file);
    @Delete void deleteFile(FileItem file);

    @Query("SELECT * FROM push_messages ORDER BY id DESC")
    LiveData<List<PushMessage>> getAllPushMessages();
    @Insert void insertPushMessage(PushMessage msg);

    @Query("SELECT * FROM guides")
    LiveData<List<Guide>> getAllGuides();
    @Insert void insertGuides(List<Guide> guides);

    @Query("SELECT * FROM faqs")
    LiveData<List<FaqItem>> getAllFaqs();
    @Insert void insertFaqs(List<FaqItem> faqs);

    @Query("SELECT * FROM glossary")
    LiveData<List<GlossaryItem>> getAllGlossary();
    @Insert void insertGlossary(List<GlossaryItem> items);

    @Query("SELECT * FROM build_logs WHERE projectId = :projectId ORDER BY id ASC")
    LiveData<List<BuildLog>> getLogsForProject(int projectId);
    @Insert void insertBuildLog(BuildLog log);
    @Query("DELETE FROM build_logs WHERE projectId = :projectId")
    void clearLogsForProject(int projectId);
}
