package com.myappbuilder.ui.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.myappbuilder.data.local.PrefsManager;
import com.myappbuilder.data.model.*;
import com.myappbuilder.data.repository.AppRepository;
import java.util.List;

public class MainViewModel extends AndroidViewModel {
    private final AppRepository repo;
    private final PrefsManager prefs;
    private final MutableLiveData<Project> activeProject = new MutableLiveData<>();
    private final MutableLiveData<String> previewHtml = new MutableLiveData<>(
            "<html><body style='font-family:sans-serif;padding:24px;'><h2>Live Device Preview</h2><p>Edit code in Code Editor and press Run.</p></body></html>"
    );
    private final MutableLiveData<String> prefillAppName = new MutableLiveData<>("");
    private final MutableLiveData<String> prefillUrl = new MutableLiveData<>("");

    public MainViewModel(@NonNull Application application) {
        super(application);
        repo = new AppRepository(application);
        prefs = new PrefsManager(application);
    }

    public AppRepository getRepo() { return repo; }
    public PrefsManager getPrefs() { return prefs; }

    public LiveData<List<Project>> getAllProjects() { return repo.getAllProjects(); }
    public LiveData<List<Project>> getPublicLabProjects() { return repo.getPublicLabProjects(); }
    public LiveData<List<Payment>> getAllPayments() { return repo.getAllPayments(); }
    public LiveData<List<WalletTransaction>> getAllWalletTransactions() { return repo.getAllWalletTransactions(); }
    public LiveData<List<FileItem>> getAllFiles() { return repo.getAllFiles(); }
    public LiveData<List<PushMessage>> getAllPushMessages() { return repo.getAllPushMessages(); }
    public LiveData<List<Guide>> getAllGuides() { return repo.getAllGuides(); }
    public LiveData<List<FaqItem>> getAllFaqs() { return repo.getAllFaqs(); }
    public LiveData<List<GlossaryItem>> getAllGlossary() { return repo.getAllGlossary(); }
    public LiveData<List<BuildLog>> getLogsForProject(int projectId) { return repo.getLogsForProject(projectId); }

    public LiveData<Project> getActiveProject() { return activeProject; }
    public void setActiveProject(Project p) { activeProject.setValue(p); }

    public LiveData<String> getPreviewHtml() { return previewHtml; }
    public void setPreviewHtml(String html) { previewHtml.setValue(html); }

    public void setPrefillWeb2App(String name, String url) {
        prefillAppName.setValue(name);
        prefillUrl.setValue(url);
    }
    public LiveData<String> getPrefillAppName() { return prefillAppName; }
    public LiveData<String> getPrefillUrl() { return prefillUrl; }
}
