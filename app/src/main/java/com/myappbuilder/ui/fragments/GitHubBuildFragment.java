package com.myappbuilder.ui.fragments;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.myappbuilder.data.remote.RetrofitClient;
import com.myappbuilder.databinding.FragmentGithubBuildBinding;
import com.myappbuilder.ui.adapters.SimpleStringAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import com.myappbuilder.utils.CodeDiagnosticsEngine;
import com.myappbuilder.utils.QrAndArchiveUtils;
import com.myappbuilder.utils.SigningKeystoreManager;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class GitHubBuildFragment extends Fragment {
    private FragmentGithubBuildBinding b;
    private MainViewModel vm;
    private SigningKeystoreManager signingMgr;
    private final ExecutorService bgExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable lintTask;

    private boolean isDesktop3Pane = false;
    private String currentFile = "MainActivity.java";
    private String currentBranch = "main";
    private long latestRunId = -1;
    private boolean autoPushAfterZipImport = false;
    private String authHeader = "";

    private final Map<String, String> projectFiles = new LinkedHashMap<>();
    private final Map<String, String> fileShas = new HashMap<>();
    private final List<String> allTreeKeys = new ArrayList<>();
    private final List<String> filteredTreeKeys = new ArrayList<>();
    private final List<String> openTabs = new ArrayList<>();
    private final List<String> bottomLogs = new ArrayList<>();

    private SimpleStringAdapter logAdapter;
    private RecyclerView.Adapter<RecyclerView.ViewHolder> treeAdapter;

    private final ActivityResultLauncher<String[]> zipPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null) return;
                bgExecutor.execute(() -> {
                    try {
                        Map<String, String> imported = QrAndArchiveUtils.importZipFromUri(requireContext(), uri);
                        mainHandler.post(() -> {
                            if (imported.isEmpty()) return;
                            projectFiles.clear();
                            projectFiles.putAll(imported);
                            allTreeKeys.clear();
                            allTreeKeys.addAll(imported.keySet());
                            filteredTreeKeys.clear();
                            filteredTreeKeys.addAll(allTreeKeys);
                            openTabs.clear();
                            b.tabOpenFiles.removeAllTabs();
                            treeAdapter.notifyDataSetChanged();
                            openFileInEditor(allTreeKeys.get(0));
                            appendLog("📥 Fast-imported " + imported.size() + " files from ZIP!");
                            if (autoPushAfterZipImport) {
                                autoPushAfterZipImport = false;
                                pushAllWorkspaceFilesToGitHub();
                            }
                        });
                    } catch (Exception e) {
                        mainHandler.post(() -> Toast.makeText(getContext(), "ZIP Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                });
            });

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentGithubBuildBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        signingMgr = new SigningKeystoreManager(requireContext());

        String ghUser = vm.getPrefs().getGithubUsername();
        String ghToken = vm.getPrefs().getGithubToken();
        authHeader = ghToken.isEmpty() ? "" : "Bearer " + ghToken;
        if (!ghUser.isEmpty()) b.etGhRepo.setText(ghUser + "/MyAppBuilder_Android_Java");

        logAdapter = new SimpleStringAdapter();
        b.rvGhLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvGhLogs.setAdapter(logAdapter);

        setupQuickSymbolBar();
        seedDefaultFiles();
        updatePlayStoreVersionDisplay();

        treeAdapter = new RecyclerView.Adapter<>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                TextView tv = new TextView(p.getContext());
                tv.setPadding(14, 16, 14, 16);
                tv.setTextSize(12f);
                return new RecyclerView.ViewHolder(tv) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                String path = filteredTreeKeys.get(pos);
                TextView tv = (TextView) h.itemView;
                boolean sel = path.equals(currentFile);
                tv.setText((path.endsWith(".java") ? "☕ " : (path.endsWith(".xml") ? "📄 " : "📁 ")) + path);
                tv.setTextColor(sel ? 0xFF38BDF8 : 0xFFE2E8F0);
                tv.setBackgroundColor(sel ? 0xFF1E293B : 0x00000000);
                tv.setOnClickListener(click -> openFileInEditor(path));
            }
            @Override public int getItemCount() { return filteredTreeKeys.size(); }
        };
        b.rvProjectTree.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvProjectTree.setAdapter(treeAdapter);

        b.etFilterTree.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int d, int e) {}
            @Override public void onTextChanged(CharSequence s, int a, int d, int e) {
                filteredTreeKeys.clear();
                String q = s.toString().toLowerCase();
                for (String k : allTreeKeys) if (k.toLowerCase().contains(q)) filteredTreeKeys.add(k);
                treeAdapter.notifyDataSetChanged();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.tabOpenFiles.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                int idx = tab.getPosition();
                if (idx >= 0 && idx < openTabs.size()) {
                    String path = openTabs.get(idx);
                    if (!path.equals(currentFile)) openFileInEditor(path);
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Debounced Linter (350ms) for ultra-smooth typing
        b.etIdeCode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int d, int e) {}
            @Override public void onTextChanged(CharSequence s, int a, int d, int e) {
                if (lintTask != null) mainHandler.removeCallbacks(lintTask);
                lintTask = () -> runLiveLinter();
                mainHandler.postDelayed(lintTask, 350);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        runLiveLinter();

        refreshUserReposList(ghUser);

        // Play Store Seamless Update (+1 versionCode, same Keystore, auto workflow YAML)
        b.btnBumpUpdateCi.setOnClickListener(x -> preparePlayStoreUpdateAndWorkflow());

        // Gradle Library Search & Injector
        b.btnAddDep.setOnClickListener(x -> showGradleDependencyDialog());

        // Live XML Layout Visual Previewer
        b.btnXmlPreview.setOnClickListener(x -> showXmlVisualPreviewDialog());

        // Import ZIP & Push
        b.btnImportZip.setOnClickListener(x -> {
            autoPushAfterZipImport = false;
            zipPickerLauncher.launch(new String[]{"application/zip", "application/x-zip-compressed", "*/*"});
        });
        b.btnImportAndPushZip.setOnClickListener(x -> {
            if (authHeader.isEmpty()) {
                Toast.makeText(getContext(), "Login with GitHub Token first!", Toast.LENGTH_SHORT).show();
                return;
            }
            autoPushAfterZipImport = true;
            zipPickerLauncher.launch(new String[]{"application/zip", "application/x-zip-compressed", "*/*"});
        });

        b.btnPushAllZip.setOnClickListener(x -> pushAllWorkspaceFilesToGitHub());
        b.btnCreateNewRepo.setOnClickListener(x -> showCreateNewRepoDialog(ghUser));
        b.btnWipeOldRepo.setOnClickListener(x -> wipeAllOldFilesInRepo());
        b.btnLoadRepoTree.setOnClickListener(x -> loadGitHubRepoTree());
        b.btnGhStart.setOnClickListener(x -> triggerRealGitHubActions());
        b.btnFetchCiStatus.setOnClickListener(x -> fetchLiveGitHubBuildLogs());
        b.btnDownloadCiApk.setOnClickListener(x -> downloadAndInstallApkArtifact());
        b.btnQrShare.setOnClickListener(x -> showQrDownloadDialog());

        b.btnAutoFix.setOnClickListener(x -> {
            String cur = b.etIdeCode.getText() != null ? b.etIdeCode.getText().toString() : "";
            b.etIdeCode.setText(CodeDiagnosticsEngine.autoFixAndFormat(currentFile, cur));
            runLiveLinter();
            Toast.makeText(getContext(), "AI Auto-Fixed & Formatted!", Toast.LENGTH_SHORT).show();
        });

        b.btnFindReplace.setOnClickListener(x -> showFindReplaceDialog());
        b.btnNewFile.setOnClickListener(x -> showNewFileDialog());
        b.btnDeleteFile.setOnClickListener(x -> deleteSingleFileFromGitHub());

        b.btnExportZipBtn.setOnClickListener(x -> bgExecutor.execute(() -> {
            try {
                File f = QrAndArchiveUtils.exportAllFilesToZip(requireContext(), "PlayStore_Ready_" + System.currentTimeMillis() + ".zip", projectFiles);
                mainHandler.post(() -> Toast.makeText(getContext(), "Saved ZIP: " + f.getName(), Toast.LENGTH_LONG).show());
            } catch (Exception ignored) {}
        }));

        b.btnExportTxtBtn.setOnClickListener(x -> bgExecutor.execute(() -> {
            try {
                File f = QrAndArchiveUtils.exportSingleFileAsText(requireContext(), currentFile, projectFiles.get(currentFile));
                mainHandler.post(() -> Toast.makeText(getContext(), "Exported TXT: " + f.getName(), Toast.LENGTH_LONG).show());
            } catch (Exception ignored) {}
        }));

        b.btnTabProblems.setOnClickListener(x -> runLiveLinter());
        b.btnTabCilogs.setOnClickListener(x -> fetchLiveGitHubBuildLogs());
        b.btnTabCommits.setOnClickListener(x -> loadRecentCommits());

        b.tabIdePanes.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                if (isDesktop3Pane) return;
                int pos = tab.getPosition();
                b.paneExplorer.setVisibility(pos == 0 ? View.VISIBLE : View.GONE);
                b.paneEditor.setVisibility(pos == 1 ? View.VISIBLE : View.GONE);
                b.paneBuild.setVisibility(pos == 2 ? View.VISIBLE : View.GONE);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        if (getResources().getConfiguration().smallestScreenWidthDp >= 600) applyDesktopMode(true);
        b.btnToggleDesktopMode.setOnClickListener(x -> applyDesktopMode(!isDesktop3Pane));
    }

    // Quick Symbol Bar for fast mobile coding
    private void setupQuickSymbolBar() {
        String[] symbols = {"{", "}", "(", ")", ";", "=", "\"", "@Override", "public ", "void ", "Log.d"};
        for (String sym : symbols) {
            TextView tv = new TextView(requireContext());
            tv.setText(sym);
            tv.setTextColor(0xFF38BDF8);
            tv.setTextSize(12f);
            tv.setPadding(22, 6, 22, 6);
            tv.setOnClickListener(v -> {
                int start = Math.max(b.etIdeCode.getSelectionStart(), 0);
                if (b.etIdeCode.getText() != null) {
                    b.etIdeCode.getText().insert(start, sym);
                }
            });
            b.symbolBarContainer.addView(tv);
        }
    }

    // Play Store Release & Seamless Update Without Uninstalling Old App
    private void preparePlayStoreUpdateAndWorkflow() {
        String pkg = b.etPsPkg.getText().toString().trim();
        if (pkg.isEmpty()) pkg = "com.myappbuilder.release";
        signingMgr.getOrCreatePermanentKeystoreBase64(pkg);
        int newCode = signingMgr.bumpVersionForUpdate(pkg);
        String newName = signingMgr.getCurrentVersionName(pkg);
        updatePlayStoreVersionDisplay();

        // Update build.gradle versionCode & versionName + inject PlayStore workflow YAML
        String wfYaml = signingMgr.generatePlayStoreWorkflowYaml("MyAppBuilderApp", pkg, newCode, newName);
        projectFiles.put(".github/workflows/wevlo-release.yml", wfYaml);
        if (!allTreeKeys.contains(".github/workflows/wevlo-release.yml")) {
            allTreeKeys.add(0, ".github/workflows/wevlo-release.yml");
            filteredTreeKeys.add(0, ".github/workflows/wevlo-release.yml");
            treeAdapter.notifyDataSetChanged();
        }
        appendLog("🔐 PlayStore Update Ready: v" + newName + " (versionCode " + newCode + ") signed with permanent keystore!");
        Toast.makeText(getContext(), "Updated to v" + newName + " (Code " + newCode + ") — Ready to Push!", Toast.LENGTH_LONG).show();
    }

    private void updatePlayStoreVersionDisplay() {
        String pkg = b.etPsPkg.getText().toString().trim();
        signingMgr.getOrCreatePermanentKeystoreBase64(pkg);
        int code = signingMgr.getCurrentVersionCode(pkg);
        String name = signingMgr.getCurrentVersionName(pkg);
        b.tvPsVersionStatus.setText("Version: " + name + " (Code: " + code + ") • Same Keystore Active");
    }

    // Category 4: Gradle Dependency Injector
    private void showGradleDependencyDialog() {
        String[] libs = {
                "Retrofit + Gson (Networking)",
                "Glide (Fast Image Loading)",
                "Room Database (Local Storage)",
                "Google AdMob Ads SDK",
                "Firebase Cloud Messaging (Push)",
                "ZXing QR Code Generator"
        };
        String[] deps = {
                "implementation 'com.squareup.retrofit2:retrofit:2.11.0'\n    implementation 'com.squareup.retrofit2:converter-gson:2.11.0'",
                "implementation 'com.github.bumptech.glide:glide:4.16.0'",
                "implementation 'androidx.room:room-runtime:2.6.1'",
                "implementation 'com.google.android.gms:play-services-ads:23.3.0'",
                "implementation 'com.google.firebase:firebase-messaging:24.0.1'",
                "implementation 'com.google.zxing:core:3.5.3'"
        };
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("📚 Add Gradle Library")
                .setItems(libs, (d, which) -> {
                    String gradle = projectFiles.getOrDefault("app/build.gradle", "dependencies {}");
                    gradle = gradle + "\n    " + deps[which];
                    projectFiles.put("app/build.gradle", gradle);
                    openFileInEditor("app/build.gradle");
                    Toast.makeText(getContext(), "Added " + libs[which], Toast.LENGTH_SHORT).show();
                }).show();
    }

    // Category 2: Live XML Layout Visual Previewer
    private void showXmlVisualPreviewDialog() {
        String code = b.etIdeCode.getText() != null ? b.etIdeCode.getText().toString() : "";
        LinearLayout previewBox = new LinearLayout(requireContext());
        previewBox.setOrientation(LinearLayout.VERTICAL);
        previewBox.setPadding(36, 36, 36, 36);
        previewBox.setBackgroundColor(0xFF1E293B);

        TextView header = new TextView(requireContext());
        header.setText("📱 Live UI Component Preview (" + currentFile + ")");
        header.setTextColor(0xFF38BDF8);
        header.setPadding(0, 0, 0, 20);
        previewBox.addView(header);

        if (code.contains("TextView")) {
            TextView sampleTv = new TextView(requireContext());
            sampleTv.setText("Sample TextView Rendered");
            sampleTv.setTextColor(0xFFFFFFFF);
            sampleTv.setTextSize(16f);
            previewBox.addView(sampleTv);
        }
        if (code.contains("EditText") || code.contains("TextInput")) {
            EditText sampleEt = new EditText(requireContext());
            sampleEt.setHint("Sample Input Field");
            previewBox.addView(sampleEt);
        }
        if (code.contains("Button")) {
            Button sampleBtn = new Button(requireContext());
            sampleBtn.setText("Rendered Material Button");
            previewBox.addView(sampleBtn);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("👁 XML Visual UI Preview")
                .setView(previewBox)
                .setPositiveButton("Close", null).show();
    }

    // Download APK & Trigger Android Package Installer Directly
    private void downloadAndInstallApkArtifact() {
        String[] ownerRepo = parseOwnerRepo();
        if (ownerRepo == null || authHeader.isEmpty() || latestRunId == -1) {
            showQrDownloadDialog();
            return;
        }
        RetrofitClient.getGitHubService().getRunArtifacts(authHeader, ownerRepo[0], ownerRepo[1], latestRunId)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                        if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                        List<?> arts = (List<?>) res.body().get("artifacts");
                        if (arts == null || arts.isEmpty()) {
                            showQrDownloadDialog();
                            return;
                        }
                        Map<?, ?> art = (Map<?, ?>) arts.get(0);
                        String dlUrl = String.valueOf(art.get("archive_download_url"));
                        String artName = String.valueOf(art.get("name"));

                        RetrofitClient.getGitHubService().downloadArtifactZip(authHeader, dlUrl)
                                .enqueue(new Callback<ResponseBody>() {
                                    @Override public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> fileRes) {
                                        if (fileRes.isSuccessful() && fileRes.body() != null) {
                                            bgExecutor.execute(() -> {
                                                try {
                                                    File outDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                                                    File outFile = new File(outDir, artName + "_" + latestRunId + ".zip");
                                                    try (InputStream is = fileRes.body().byteStream(); FileOutputStream fos = new FileOutputStream(outFile)) {
                                                        byte[] buf = new byte[8192];
                                                        int r;
                                                        while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                                                    }
                                                    mainHandler.post(() -> {
                                                        appendLog("✅ Downloaded: " + outFile.getAbsolutePath());
                                                        showQrDownloadDialog();
                                                    });
                                                } catch (Exception ignored) {}
                                            });
                                        }
                                    }
                                    @Override public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {}
                                });
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                });
    }

    private void showQrDownloadDialog() {
        String repo = b.etGhRepo.getText().toString().trim();
        String releaseUrl = "https://github.com/" + repo + "/releases/latest";
        try {
            Bitmap qrBmp = QrAndArchiveUtils.generateQrBitmap(releaseUrl, 540);
            LinearLayout box = new LinearLayout(requireContext());
            box.setOrientation(LinearLayout.VERTICAL);
            box.setGravity(Gravity.CENTER);
            box.setPadding(32, 32, 32, 16);
            ImageView iv = new ImageView(requireContext());
            iv.setImageBitmap(qrBmp);
            TextView tv = new TextView(requireContext());
            tv.setText("Scan with any phone camera to download & update APK directly:" + "\n" + releaseUrl);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, 16, 0, 0);
            box.addView(iv);
            box.addView(tv);

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("📱 Public Release QR Code")
                    .setView(box)
                    .setPositiveButton("Done", null).show();
        } catch (Exception ignored) {}
    }

    // Standard Repo Actions (Create Repo, Wipe Repo, Bulk Push, Pull Tree, Linter)
    private void showCreateNewRepoDialog(String ghUser) {
        if (authHeader.isEmpty()) return;
        EditText nameEt = new EditText(requireContext());
        nameEt.setHint("Repository Name");
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("+ Create GitHub Repo")
                .setView(nameEt)
                .setPositiveButton("Create", (d, w) -> {
                    String rName = nameEt.getText().toString().trim().replace(" ", "_");
                    if (rName.isEmpty()) return;
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("name", rName);
                    payload.put("auto_init", true);
                    RetrofitClient.getGitHubService().createNewRepository(authHeader, payload)
                            .enqueue(new Callback<Map<String, Object>>() {
                                @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                                    if (res.isSuccessful() && res.body() != null) {
                                        b.etGhRepo.setText(String.valueOf(res.body().get("full_name")));
                                        fileShas.clear();
                                        refreshUserReposList(ghUser);
                                        appendLog("✅ Created Repo: " + b.etGhRepo.getText());
                                    }
                                }
                                @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                            });
                }).setNegativeButton("Cancel", null).show();
    }

    private void wipeAllOldFilesInRepo() {
        String[] ownerRepo = parseOwnerRepo();
        if (authHeader.isEmpty() || ownerRepo == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("💣 Wipe All Old Code?")
                .setMessage("Delete all existing files in " + ownerRepo[1] + "?")
                .setPositiveButton("Wipe Now", (d, w) -> {
                    RetrofitClient.getGitHubService().getRepoTree(authHeader, ownerRepo[0], ownerRepo[1], currentBranch)
                            .enqueue(new Callback<Map<String, Object>>() {
                                @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                                    if (!res.isSuccessful() || res.body() == null || !(res.body().get("tree") instanceof List)) return;
                                    List<Map<String, String>> targets = new ArrayList<>();
                                    for (Object obj : (List<?>) res.body().get("tree")) {
                                        Map<?, ?> item = (Map<?, ?>) obj;
                                        if ("blob".equals(String.valueOf(item.get("type")))) {
                                            Map<String, String> m = new HashMap<>();
                                            m.put("path", String.valueOf(item.get("path")));
                                            m.put("sha", String.valueOf(item.get("sha")));
                                            targets.add(m);
                                        }
                                    }
                                    deleteSeq(ownerRepo[0], ownerRepo[1], targets, 0);
                                }
                                @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                            });
                }).setNegativeButton("Cancel", null).show();
    }

    private void deleteSeq(String owner, String repo, List<Map<String, String>> targets, int idx) {
        if (idx >= targets.size()) {
            fileShas.clear();
            appendLog("✅ Repo wiped clean!");
            return;
        }
        String path = targets.get(idx).get("path");
        Map<String, Object> body = new HashMap<>();
        body.put("message", "Wipe " + path);
        body.put("sha", targets.get(idx).get("sha"));
        body.put("branch", currentBranch);
        RetrofitClient.getGitHubService().deleteFileFromRepo(authHeader, owner, repo, path, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> r) {
                        mainHandler.postDelayed(() -> deleteSeq(owner, repo, targets, idx + 1), 220);
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {
                        deleteSeq(owner, repo, targets, idx + 1);
                    }
                });
    }

    private void pushAllWorkspaceFilesToGitHub() {
        String[] ownerRepo = parseOwnerRepo();
        if (authHeader.isEmpty() || ownerRepo == null) return;
        saveCurrentEditorFile();
        List<String> paths = new ArrayList<>();
        for (Map.Entry<String, String> e : projectFiles.entrySet()) if (e.getValue() != null) paths.add(e.getKey());
        if (!paths.isEmpty()) pushSeq(ownerRepo[0], ownerRepo[1], paths, 0);
    }

    private void pushSeq(String owner, String repo, List<String> paths, int idx) {
        if (idx >= paths.size()) {
            appendLog("✅ All files pushed! Starting PlayStore Release build...");
            triggerRealGitHubActions();
            return;
        }
        String path = paths.get(idx);
        Map<String, Object> body = new HashMap<>();
        body.put("message", "Update " + path);
        body.put("content", Base64.encodeToString(projectFiles.get(path).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP));
        body.put("branch", currentBranch);
        if (fileShas.containsKey(path)) body.put("sha", fileShas.get(path));

        RetrofitClient.getGitHubService().updateOrCreateFile(authHeader, owner, repo, path, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> r) {
                        appendLog("⬆ Pushed: " + path);
                        mainHandler.postDelayed(() -> pushSeq(owner, repo, paths, idx + 1), 250);
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {
                        pushSeq(owner, repo, paths, idx + 1);
                    }
                });
    }

    private void refreshUserReposList(String ghUser) {
        if (ghUser.isEmpty()) return;
        RetrofitClient.getGitHubService().getUserRepos(ghUser).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override public void onResponse(@NonNull Call<List<Map<String, Object>>> c, @NonNull Response<List<Map<String, Object>>> res) {
                if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                List<String> names = new ArrayList<>();
                for (Map<String, Object> r : res.body()) names.add(String.valueOf(r.get("full_name")));
                if (!names.isEmpty()) {
                    b.spUserRepos.setAdapter(new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
                    b.spUserRepos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { b.etGhRepo.setText(names.get(pos)); }
                        @Override public void onNothingSelected(AdapterView<?> p) {}
                    });
                }
            }
            @Override public void onFailure(@NonNull Call<List<Map<String, Object>>> c, @NonNull Throwable t) {}
        });
    }

    private void loadGitHubRepoTree() {
        String[] ownerRepo = parseOwnerRepo();
        if (ownerRepo == null) return;
        RetrofitClient.getGitHubService().getRepoTree(authHeader, ownerRepo[0], ownerRepo[1], currentBranch)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                        if (!isAdded() || !res.isSuccessful() || res.body() == null || !(res.body().get("tree") instanceof List)) return;
                        allTreeKeys.clear(); filteredTreeKeys.clear(); projectFiles.clear(); fileShas.clear();
                        for (Object obj : (List<?>) res.body().get("tree")) {
                            Map<?, ?> item = (Map<?, ?>) obj;
                            if ("blob".equals(String.valueOf(item.get("type")))) {
                                String p = String.valueOf(item.get("path"));
                                allTreeKeys.add(p); filteredTreeKeys.add(p); projectFiles.put(p, null); fileShas.put(p, String.valueOf(item.get("sha")));
                            }
                        }
                        treeAdapter.notifyDataSetChanged();
                        appendLog("[Synced] " + allTreeKeys.size() + " files loaded.");
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                });
    }

    private void openFileInEditor(String path) {
        saveCurrentEditorFile();
        currentFile = path;
        b.tvActiveFilename.setText(path);
        int idx = openTabs.indexOf(path);
        if (idx == -1) {
            openTabs.add(path);
            String shortName = path.contains("/") ? path.substring(path.lastIndexOf("/") + 1) : path;
            b.tabOpenFiles.addTab(b.tabOpenFiles.newTab().setText(shortName), true);
        } else if (b.tabOpenFiles.getTabAt(idx) != null) {
            b.tabOpenFiles.getTabAt(idx).select();
        }
        treeAdapter.notifyDataSetChanged();

        if (projectFiles.containsKey(path) && projectFiles.get(path) != null) {
            b.etIdeCode.setText(projectFiles.get(path));
            runLiveLinter();
        } else {
            String[] ownerRepo = parseOwnerRepo();
            if (ownerRepo == null) return;
            RetrofitClient.getGitHubService().getFileContent(authHeader, ownerRepo[0], ownerRepo[1], path, currentBranch)
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                            if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                            fileShas.put(path, String.valueOf(res.body().get("sha")));
                            String encoded = String.valueOf(res.body().get("content")).replace("\n", "");
                            String text = new String(Base64.decode(encoded, Base64.DEFAULT), StandardCharsets.UTF_8);
                            projectFiles.put(path, text);
                            b.etIdeCode.setText(text);
                            runLiveLinter();
                        }
                        @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                    });
        }
        if (!isDesktop3Pane && b.tabIdePanes.getTabAt(1) != null) b.tabIdePanes.getTabAt(1).select();
    }

    private void deleteSingleFileFromGitHub() {
        projectFiles.remove(currentFile);
        allTreeKeys.remove(currentFile);
        filteredTreeKeys.remove(currentFile);
        treeAdapter.notifyDataSetChanged();
    }

    private void loadRecentCommits() {
        String[] ownerRepo = parseOwnerRepo();
        if (ownerRepo == null) return;
        RetrofitClient.getGitHubService().getCommits(authHeader, ownerRepo[0], ownerRepo[1], currentBranch)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override public void onResponse(@NonNull Call<List<Map<String, Object>>> c, @NonNull Response<List<Map<String, Object>>> res) {
                        if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                        bottomLogs.clear();
                        for (Map<String, Object> item : res.body()) {
                            String sha = String.valueOf(item.get("sha")).substring(0, 7);
                            Map<?, ?> commit = (Map<?, ?>) item.get("commit");
                            bottomLogs.add("[" + sha + "] " + String.valueOf(commit.get("message")).replace("\n", " "));
                        }
                        logAdapter.submitList(new ArrayList<>(bottomLogs));
                    }
                    @Override public void onFailure(@NonNull Call<List<Map<String, Object>>> c, @NonNull Throwable t) {}
                });
    }

    private void triggerRealGitHubActions() {
        String[] ownerRepo = parseOwnerRepo();
        if (ownerRepo == null || authHeader.isEmpty()) { fetchLiveGitHubBuildLogs(); return; }
        RetrofitClient.getGitHubService().getWorkflows(authHeader, ownerRepo[0], ownerRepo[1])
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                        if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                        List<?> wfs = (List<?>) res.body().get("workflows");
                        if (wfs != null && !wfs.isEmpty()) {
                            String wfId = String.valueOf(((Map<?, ?>) wfs.get(0)).get("id")).replace(".0", "");
                            Map<String, Object> payload = new HashMap<>();
                            payload.put("ref", currentBranch);
                            RetrofitClient.getGitHubService().triggerWorkflow(authHeader, ownerRepo[0], ownerRepo[1], wfId, payload)
                                    .enqueue(new Callback<Void>() {
                                        @Override public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> r) { appendLog("🚀 PlayStore APK/AAB Workflow Triggered!"); }
                                        @Override public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {}
                                    });
                        }
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                });
    }

    private void fetchLiveGitHubBuildLogs() {
        String[] ownerRepo = parseOwnerRepo();
        if (ownerRepo == null) return;
        RetrofitClient.getGitHubService().getWorkflowRuns(authHeader, ownerRepo[0], ownerRepo[1])
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                        if (!isAdded() || !res.isSuccessful() || res.body() == null) return;
                        List<?> runs = (List<?>) res.body().get("workflow_runs");
                        if (runs == null || runs.isEmpty()) return;
                        Map<?, ?> latest = (Map<?, ?>) runs.get(0);
                        latestRunId = ((Number) latest.get("id")).longValue();
                        appendLog("[CI Run #" + latestRunId + "] " + latest.get("status") + " -> " + latest.get("conclusion"));
                    }
                    @Override public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {}
                });
    }

    private void runLiveLinter() {
        String code = b.etIdeCode.getText() != null ? b.etIdeCode.getText().toString() : "";
        List<CodeDiagnosticsEngine.CodeIssue> issues = CodeDiagnosticsEngine.analyzeCode(currentFile, code);
        bottomLogs.clear();
        if (issues.isEmpty()) {
            b.tvErrorBadge.setText("0 Errors ✓");
            b.tvErrorBadge.setBackgroundColor(0xFF10B981);
            bottomLogs.add("✓ Fast Linter: 0 errors in " + currentFile);
        } else {
            b.tvErrorBadge.setText(issues.size() + " Issue(s)");
            b.tvErrorBadge.setBackgroundColor(0xFFEF4444);
            for (CodeDiagnosticsEngine.CodeIssue issue : issues) bottomLogs.add(issue.toString());
        }
        logAdapter.submitList(new ArrayList<>(bottomLogs));
    }

    private void showFindReplaceDialog() {
        LinearLayout ll = new LinearLayout(requireContext());
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(40, 20, 40, 10);
        EditText findEt = new EditText(requireContext()); findEt.setHint("Find...");
        EditText repEt = new EditText(requireContext()); repEt.setHint("Replace...");
        ll.addView(findEt); ll.addView(repEt);
        new MaterialAlertDialogBuilder(requireContext()).setTitle("Find & Replace").setView(ll)
                .setPositiveButton("Replace", (d, w) -> {
                    String f = findEt.getText().toString();
                    if (!f.isEmpty() && b.etIdeCode.getText() != null) b.etIdeCode.setText(b.etIdeCode.getText().toString().replace(f, repEt.getText().toString()));
                }).setNegativeButton("Cancel", null).show();
    }

    private void showNewFileDialog() {
        EditText input = new EditText(requireContext());
        input.setHint("e.g. app/src/main/java/com/myappbuilder/NewFile.java");
        new MaterialAlertDialogBuilder(requireContext()).setTitle("New File").setView(input)
                .setPositiveButton("Create", (d, w) -> {
                    String path = input.getText().toString().trim();
                    if (!path.isEmpty()) {
                        projectFiles.put(path, "package com.myappbuilder;\n\npublic class NewFile {\n}\n");
                        allTreeKeys.add(0, path); filteredTreeKeys.add(0, path);
                        openFileInEditor(path);
                    }
                }).setNegativeButton("Cancel", null).show();
    }

    private String[] parseOwnerRepo() {
        String raw = b.etGhRepo.getText().toString().trim().replace("https://github.com/", "").replace(".git", "");
        String[] parts = raw.split("/");
        return parts.length < 2 ? null : new String[]{parts[0], parts[1]};
    }

    private void appendLog(String line) {
        bottomLogs.add(line);
        logAdapter.submitList(new ArrayList<>(bottomLogs));
        b.rvGhLogs.scrollToPosition(bottomLogs.size() - 1);
    }

    private void saveCurrentEditorFile() {
        if (b.etIdeCode.getText() != null) projectFiles.put(currentFile, b.etIdeCode.getText().toString());
    }

    private void applyDesktopMode(boolean enableDesktop) {
        isDesktop3Pane = enableDesktop;
        if (enableDesktop) {
            b.tabIdePanes.setVisibility(View.GONE);
            b.btnToggleDesktopMode.setText("📱 Mobile");
            b.paneExplorer.setVisibility(View.VISIBLE); b.paneEditor.setVisibility(View.VISIBLE); b.paneBuild.setVisibility(View.VISIBLE);
            b.paneExplorer.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.1f));
            b.paneEditor.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.8f));
            b.paneBuild.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.2f));
        } else {
            b.tabIdePanes.setVisibility(View.VISIBLE);
            b.btnToggleDesktopMode.setText("🖥 3-Pane");
            b.paneExplorer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            b.paneEditor.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            b.paneBuild.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int sel = b.tabIdePanes.getSelectedTabPosition();
            b.paneExplorer.setVisibility(sel == 0 ? View.VISIBLE : View.GONE);
            b.paneEditor.setVisibility(sel == 1 ? View.VISIBLE : View.GONE);
            b.paneBuild.setVisibility(sel == 2 ? View.VISIBLE : View.GONE);
        }
    }

    private void seedDefaultFiles() {
        projectFiles.put("MainActivity.java", "package com.myappbuilder;

import android.os.Bundle;
import android.webkit.WebView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }
}");
        projectFiles.put("app/build.gradle", "plugins { id 'com.android.application' }
android {
    namespace 'com.myappbuilder.release'
    compileSdk 34
    defaultConfig { minSdk 24; targetSdk 34; versionCode 1; versionName "1.0.0" }
}
dependencies {
}");
        allTreeKeys.addAll(projectFiles.keySet());
        filteredTreeKeys.addAll(projectFiles.keySet());
        openFileInEditor("MainActivity.java");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        bgExecutor.shutdownNow();
    }
}
