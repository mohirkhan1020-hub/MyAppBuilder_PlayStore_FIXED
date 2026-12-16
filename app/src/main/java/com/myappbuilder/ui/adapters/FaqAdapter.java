package com.myappbuilder.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.myappbuilder.data.model.FaqItem;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import java.util.ArrayList;
import java.util.List;

public class FaqAdapter extends RecyclerView.Adapter<FaqAdapter.VH> {
    private List<FaqItem> list = new ArrayList<>();
    public void submitList(List<FaqItem> data) { this.list = data; notifyDataSetChanged(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemCardGenericBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        FaqItem item = list.get(pos);
        h.b.tvItemTitle.setText(item.question);
        h.b.tvItemSubtitle.setText(item.answer);
        h.b.tvItemSubtitle.setVisibility(item.expanded ? View.VISIBLE : View.GONE);
        h.itemView.setOnClickListener(v -> {
            item.expanded = !item.expanded;
            notifyItemChanged(pos);
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ItemCardGenericBinding b;
        VH(ItemCardGenericBinding b) { super(b.getRoot()); this.b = b; }
    }
}
