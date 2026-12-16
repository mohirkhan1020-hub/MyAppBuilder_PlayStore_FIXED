package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.R;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.databinding.FragmentMyProjectsBinding;
import com.myappbuilder.ui.adapters.ProjectAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.util.ArrayList;
import java.util.List;

public class MyProjectsFragment extends Fragment {
    private FragmentMyProjectsBinding b;
    private MainViewModel vm;
    private ProjectAdapter adapter;
    private List<Project> allList = new ArrayList<>();
    private boolean isGrid = false;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentMyProjectsBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        adapter = new ProjectAdapter(new ProjectAdapter.Listener() {
            @Override public void onEdit(Project p) {
                vm.setActiveProject(p);
                Navigation.findNavController(v).navigate(R.id.nav_editor);
            }
            @Override public void onClone(Project p) {
                vm.getRepo().insertProject(new Project(p.name + " (Copy)", p.type, p.html, p.css, p.js, p.url, p.packageName, p.versionName, p.versionCode, p.iconRes, p.permissions, false));
                Toast.makeText(getContext(), "Project Cloned!", Toast.LENGTH_SHORT).show();
            }
            @Override public void onDelete(Project p) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Delete Project")
                        .setMessage("Delete " + p.name + "?")
                        .setPositiveButton("Delete", (d, w) -> vm.getRepo().deleteProject(p))
                        .setNegativeButton("Cancel", null).show();
            }
        });

        b.rvProjects.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvProjects.setAdapter(adapter);

        vm.getAllProjects().observe(getViewLifecycleOwner(), list -> {
            allList = list;
            filter(b.etSearchProjects.getText().toString());
        });

        b.etSearchProjects.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filter(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.btnToggleGrid.setOnClickListener(x -> {
            isGrid = !isGrid;
            b.rvProjects.setLayoutManager(isGrid ? new GridLayoutManager(getContext(), 2) : new LinearLayoutManager(getContext()));
        });

        b.fabNewProject.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_quickstart));
    }

    private void filter(String q) {
        List<Project> filtered = new ArrayList<>();
        for (Project p : allList) {
            if (p.name.toLowerCase().contains(q.toLowerCase()) || p.packageName.toLowerCase().contains(q.toLowerCase())) {
                filtered.add(p);
            }
        }
        adapter.submitList(filtered);
        b.tvEmptyProjects.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
