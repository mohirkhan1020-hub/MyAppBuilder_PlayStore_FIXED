package com.myappbuilder.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class SimpleStringAdapter extends RecyclerView.Adapter<SimpleStringAdapter.VH> {
    private List<String> lines = new ArrayList<>();
    public void submitList(List<String> newLines) { this.lines = newLines; notifyDataSetChanged(); }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = (TextView) LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        tv.setTextSize(12f);
        return new VH(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) { holder.tv.setText(lines.get(position)); }

    @Override
    public int getItemCount() { return lines.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tv;
        VH(TextView v) { super(v); tv = v; }
    }
}
