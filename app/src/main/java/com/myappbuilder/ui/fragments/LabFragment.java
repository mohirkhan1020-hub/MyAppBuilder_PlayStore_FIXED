package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.databinding.FragmentLabBinding;
import com.myappbuilder.ui.adapters.ProjectAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class LabFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentLabBinding b = FragmentLabBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        ProjectAdapter adapter = new ProjectAdapter(new ProjectAdapter.Listener() {
            @Override public void onEdit(Project p) { onClone(p); }
            @Override public void onClone(Project p) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Clone Community Project")
                        .setMessage("Copy '" + p.name + "' into My Projects?")
                        .setPositiveButton("Clone", (d, w) -> {
                            vm.getRepo().insertProject(new Project(p.name + " (Fork)", p.type, p.html, p.css, p.js, p.url, p.packageName, "1.0.0", 1, p.iconRes, p.permissions, false));
                            Toast.makeText(getContext(), "Cloned to My Projects!", Toast.LENGTH_SHORT).show();
                        }).setNegativeButton("Cancel", null).show();
            }
            @Override public void onDelete(Project p) {}
        });

        b.rvLab.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvLab.setAdapter(adapter);
        vm.getPublicLabProjects().observe(getViewLifecycleOwner(), adapter::submitList);
        return b.getRoot();
    }
}
