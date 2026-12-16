package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.R;
import com.myappbuilder.data.model.Payment;
import com.myappbuilder.databinding.FragmentPaymentsHistoryBinding;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.util.*;

public class PaymentsHistoryFragment extends Fragment {
    private List<Payment> all = new ArrayList<>();
    private String statusFilter = "All";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentPaymentsHistoryBinding b = FragmentPaymentsHistoryBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = new RecyclerView.Adapter<>() {
            private List<Payment> shown = new ArrayList<>();
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new RecyclerView.ViewHolder(ItemCardGenericBinding.inflate(LayoutInflater.from(p.getContext()), p, false).getRoot()) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                shown.clear();
                for (Payment p : all) if (statusFilter.equals("All") || p.status.equalsIgnoreCase(statusFilter)) shown.add(p);
                if (pos >= shown.size()) return;
                Payment p = shown.get(pos);
                ItemCardGenericBinding ib = ItemCardGenericBinding.bind(h.itemView);
                ib.tvItemTitle.setText("৳" + p.amount + " — " + p.method);
                ib.tvItemSubtitle.setText("TrxID: " + p.trxId + " • Date: " + p.date);
                ib.chipItemBadge.setVisibility(View.VISIBLE);
                ib.chipItemBadge.setText(p.status);
                int color = p.status.equals("Success") ? R.color.status_success : (p.status.equals("Pending") ? R.color.status_pending : R.color.status_failed);
                ib.chipItemBadge.setChipBackgroundColorResource(color);
                h.itemView.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Payment Receipt")
                        .setMessage("Amount: ৳" + p.amount + "\nMethod: " + p.method + "\nTrxID: " + p.trxId + "\nStatus: " + p.status + "\nDate: " + p.date)
                        .setPositiveButton("Close", null).show());
            }
            @Override public int getItemCount() {
                int c = 0;
                for (Payment p : all) if (statusFilter.equals("All") || p.status.equalsIgnoreCase(statusFilter)) c++;
                return c;
            }
        };

        b.rvPayments.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvPayments.setAdapter(adapter);
        vm.getAllPayments().observe(getViewLifecycleOwner(), list -> { all = list; adapter.notifyDataSetChanged(); });

        b.cgPaymentFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_pay_success)) statusFilter = "Success";
            else if (checkedIds.contains(R.id.chip_pay_pending)) statusFilter = "Pending";
            else if (checkedIds.contains(R.id.chip_pay_failed)) statusFilter = "Failed";
            else statusFilter = "All";
            adapter.notifyDataSetChanged();
        });
        return b.getRoot();
    }
}
