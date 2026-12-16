package com.myappbuilder.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.VH> {
    public interface Listener {
        void onEdit(Project p);
        void onClone(Project p);
        void onDelete(Project p);
    }

    private List<Project> list = new ArrayList<>();
    private final Listener listener;

    public ProjectAdapter(Listener listener) { this.listener = listener; }

    public void submitList(List<Project> data) {
        this.list = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCardGenericBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Project p = list.get(pos);
        String date = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(new Date(p.updatedAt));
        h.b.tvItemTitle.setText(p.name);
        h.b.tvItemSubtitle.setText(p.type + " • " + p.packageName + "\nUpdated: " + date);
        h.b.btnItemPrimary.setVisibility(View.VISIBLE);
        h.b.btnItemPrimary.setText("Edit Code");
        h.b.btnItemSecondary.setVisibility(View.VISIBLE);
        h.b.btnItemSecondary.setText("Clone");

        h.b.btnItemPrimary.setOnClickListener(v -> listener.onEdit(p));
        h.b.btnItemSecondary.setOnClickListener(v -> listener.onClone(p));
        h.itemView.setOnLongClickListener(v -> { listener.onDelete(p); return true; });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ItemCardGenericBinding b;
        VH(ItemCardGenericBinding b) { super(b.getRoot()); this.b = b; }
    }
}
