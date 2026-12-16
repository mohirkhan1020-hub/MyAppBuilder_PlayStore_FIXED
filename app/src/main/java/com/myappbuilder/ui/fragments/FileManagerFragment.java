package com.myappbuilder.ui.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.data.model.FileItem;
import com.myappbuilder.databinding.FragmentFileManagerBinding;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.text.SimpleDateFormat;
import java.util.*;

public class FileManagerFragment extends Fragment {
    private MainViewModel vm;
    private List<FileItem> files = new ArrayList<>();

    private final ActivityResultLauncher<String[]> openDocLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    String name = uri.getLastPathSegment() != null ? uri.getLastPathSegment() : "uploaded_asset.dat";
                    String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    vm.getRepo().insertFile(new FileItem(name, uri.toString(), 24576, "application/octet-stream", date));
                    Toast.makeText(getContext(), "File added to workspace!", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentFileManagerBinding b = FragmentFileManagerBinding.inflate(i, c, false);
        vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = new RecyclerView.Adapter<>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new RecyclerView.ViewHolder(ItemCardGenericBinding.inflate(LayoutInflater.from(p.getContext()), p, false).getRoot()) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                FileItem f = files.get(pos);
                ItemCardGenericBinding ib = ItemCardGenericBinding.bind(h.itemView);
                ib.tvItemTitle.setText(f.name);
                ib.tvItemSubtitle.setText((f.size / 1024) + " KB • Added: " + f.date);
                h.itemView.setOnLongClickListener(v -> {
                    new MaterialAlertDialogBuilder(requireContext())
                            .setTitle("Delete File").setMessage("Remove " + f.name + "?")
                            .setPositiveButton("Delete", (d, w) -> vm.getRepo().deleteFile(f))
                            .setNegativeButton("Cancel", null).show();
                    return true;
                });
            }
            @Override public int getItemCount() { return files.size(); }
        };

        b.rvFiles.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvFiles.setAdapter(adapter);
        vm.getAllFiles().observe(getViewLifecycleOwner(), list -> { files = list; adapter.notifyDataSetChanged(); });
        b.fabUploadFile.setOnClickListener(v -> openDocLauncher.launch(new String[]{"*/*"}));
        return b.getRoot();
    }
}
