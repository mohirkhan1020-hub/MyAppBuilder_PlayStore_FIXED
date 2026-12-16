package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.databinding.FragmentSubscriptionBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class SubscriptionFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentSubscriptionBinding b = FragmentSubscriptionBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        if (vm.getPrefs().isPro()) {
            b.btnUpgradeProNow.setText("Active PRO Member");
            b.btnUpgradeProNow.setEnabled(false);
        }

        b.btnUpgradeProNow.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Confirm Pro Upgrade")
                .setMessage("Activate Pro Subscription (৳990/mo)?")
                .setPositiveButton("Pay & Activate", (d, w) -> {
                    vm.getPrefs().setPro(true);
                    b.btnUpgradeProNow.setText("Active PRO Member");
                    b.btnUpgradeProNow.setEnabled(false);
                    Toast.makeText(getContext(), "Welcome to PRO! All tools unlocked.", Toast.LENGTH_LONG).show();
                }).setNegativeButton("Cancel", null).show());
        return b.getRoot();
    }
}
