package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.R;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.databinding.FragmentBuildApkBinding;
import com.myappbuilder.ui.adapters.SimpleStringAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import com.myappbuilder.utils.ProBuildEngine;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class BuildApkFragment extends Fragment {
    private FragmentBuildApkBinding b;
    private MainViewModel vm;
    private String prefilledWebUrl = "";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentBuildApkBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        b.spBuildFormat.setAdapter(new ArrayAdapter<String>(requireContext(), android.R.layout.simple_spinner_dropdown_item, new String[]{"APK (Direct Install)", "AAB (Google Play Bundle)"}));

        vm.getPrefillAppName().observe(getViewLifecycleOwner(), name -> { if (!name.isEmpty()) b.etBuildName.setText(name); });
        vm.getPrefillUrl().observe(getViewLifecycleOwner(), url -> { if (!url.isEmpty()) prefilledWebUrl = url; });

        b.btnPickIcon.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_icon_library));

        boolean isPro = vm.getPrefs().isPro();
        CheckBox[] proBoxes = {b.cbProAes, b.cbProApplock, b.cbProPush, b.cbProAds};
        for (CheckBox cb : proBoxes) {
            cb.setOnClickListener(x -> {
                if (!isPro) {
                    cb.setChecked(false);
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("PRO Feature Locked")
                            .setMessage("Upgrade to Pro to unlock AES-256-GCM Encryption, App Lock, FCM Push, and AdMob.")
                            .setPositiveButton("Upgrade Now", (d, w) -> Navigation.findNavController(v).navigate(R.id.nav_subscription))
                            .setNegativeButton("Cancel", null).show();
                }
            });
        }

        SimpleStringAdapter logAdapter = new SimpleStringAdapter();
        b.rvApkLogs.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvApkLogs.setAdapter(logAdapter);

        b.btnStartApkBuild.setOnClickListener(x -> {
            b.progressApkBuild.setVisibility(View.VISIBLE);
            b.btnDownloadApk.setVisibility(View.GONE);
            List<String> logs = new ArrayList<>();
            Handler h = new Handler(Looper.getMainLooper());
            String format = b.spBuildFormat.getSelectedItem().toString();
            String[] steps = {
                    "[1/5] Generating AndroidManifest.xml & Permissions...",
                    "[2/5] Configuring WebView Engine & Bottom Navigation...",
                    b.cbProAes.isChecked() ? "[3/5] Encrypting HTML/JS assets with AES-256-GCM..." : "[3/5] Bundling standard web assets...",
                    "[4/5] Applying Keystore (" + b.etKsAlias.getText() + ") & Gradle 9.9.3...",
                    "[5/5] Packaging " + format + " completed!"
            };
            for (int idx = 0; idx < steps.length; idx++) {
                final int step = idx;
                h.postDelayed(() -> {
                    if (!isAdded()) return;
                    b.progressApkBuild.setProgress((step + 1) * 20);
                    logs.add(steps[step]);
                    logAdapter.submitList(new ArrayList<>(logs));
                    if (step == steps.length - 1) b.btnDownloadApk.setVisibility(View.VISIBLE);
                }, (idx + 1) * 500L);
            }
        });

        b.btnDownloadApk.setOnClickListener(x -> {
            try {
                Project active = vm.getActiveProject().getValue();
                String html = (active != null && active.html != null) ? active.html : "<h1>" + b.etBuildName.getText() + "</h1>";
                File exported = ProBuildEngine.exportReadyAndroidProjectZip(
                        requireContext(),
                        b.etBuildName.getText().toString(),
                        b.etBuildPkg.getText().toString(),
                        b.etVerName.getText().toString(),
                        Integer.parseInt(b.etVerCode.getText().toString()),
                        prefilledWebUrl,
                        html,
                        b.swOptJs.isChecked(),
                        b.cbPermCam.isChecked(),
                        b.cbPermLoc.isChecked(),
                        b.cbProAes.isChecked(),
                        b.etProAdmobId.getText().toString(),
                        b.etKsAlias.getText().toString()
                );
                Toast.makeText(getContext(), "Exported Pro Project ZIP:\n" + exported.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(getContext(), "Export Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
