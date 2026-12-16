package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.data.model.WalletTransaction;
import com.myappbuilder.databinding.FragmentWalletBinding;
import com.myappbuilder.ui.adapters.SimpleStringAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.text.SimpleDateFormat;
import java.util.*;

public class WalletFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentWalletBinding b = FragmentWalletBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        b.tvWalletBal.setText("৳ " + vm.getPrefs().getWalletBalance() + ".00");
        b.spWalletMethod.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, new String[]{"bKash", "Nagad", "Card"}));

        SimpleStringAdapter adapter = new SimpleStringAdapter();
        b.rvWalletTrx.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvWalletTrx.setAdapter(adapter);

        vm.getAllWalletTransactions().observe(getViewLifecycleOwner(), list -> {
            List<String> rows = new ArrayList<>();
            for (WalletTransaction t : list) rows.add("[" + t.type.toUpperCase() + "] ৳" + t.amount + " — " + t.note + " (" + t.date + ")");
            adapter.submitList(rows);
        });

        b.btnWalletSubmit.setOnClickListener(v -> {
            String amtStr = b.etWalletAmount.getText().toString().trim();
            String trx = b.etWalletTrx.getText().toString().trim();
            if (amtStr.isEmpty() || trx.isEmpty()) {
                Toast.makeText(getContext(), "Enter amount and TrxID", Toast.LENGTH_SHORT).show();
                return;
            }
            int amt = Integer.parseInt(amtStr);
            String method = b.spWalletMethod.getSelectedItem().toString();
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Confirm Top-Up")
                    .setMessage("Add ৳" + amt + " via " + method + " (TrxID: " + trx + ")?")
                    .setPositiveButton("Confirm", (d, w) -> {
                        int updated = vm.getPrefs().getWalletBalance() + amt;
                        vm.getPrefs().setWalletBalance(updated);
                        b.tvWalletBal.setText("৳ " + updated + ".00");
                        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                        vm.getRepo().addWalletFunds(amt, method, trx, today);
                        b.etWalletAmount.setText("");
                        b.etWalletTrx.setText("");
                        Toast.makeText(getContext(), "Wallet updated!", Toast.LENGTH_SHORT).show();
                    }).setNegativeButton("Cancel", null).show();
        });
        return b.getRoot();
    }
}
