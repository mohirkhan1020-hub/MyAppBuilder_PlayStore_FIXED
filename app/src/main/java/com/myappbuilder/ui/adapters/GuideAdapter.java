package com.myappbuilder.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.myappbuilder.data.model.Guide;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import java.util.ArrayList;
import java.util.List;

public class GuideAdapter extends RecyclerView.Adapter<GuideAdapter.VH> {
    public interface OnGuideClick { void onClick(Guide g); }
    private List<Guide> list = new ArrayList<>();
    private final OnGuideClick listener;

    public GuideAdapter(OnGuideClick listener) { this.listener = listener; }
    public void submitList(List<Guide> data) { this.list = data; notifyDataSetChanged(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCardGenericBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Guide g = list.get(pos);
        h.b.tvItemTitle.setText(g.title);
        h.b.tvItemSubtitle.setText("[" + g.category + "] " + g.description);
        h.b.chipItemBadge.setVisibility(g.isPro ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> listener.onClick(g));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ItemCardGenericBinding b;
        VH(ItemCardGenericBinding b) { super(b.getRoot()); this.b = b; }
    }
}
