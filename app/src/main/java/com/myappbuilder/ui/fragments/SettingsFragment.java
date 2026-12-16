package com.myappbuilder.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.myappbuilder.databinding.FragmentSettingsBinding;
import com.myappbuilder.ui.auth.LoginActivity;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class SettingsFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentSettingsBinding b = FragmentSettingsBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        String ghUser = vm.getPrefs().getGithubUsername();
        b.tvSettingsHeader.setText("GitHub: @" + ghUser + (vm.getPrefs().isPro() ? " [PRO]" : " [FREE]"));
        b.etSetName.setText(vm.getPrefs().getUserName());
        b.etSetEmail.setText(vm.getPrefs().getUserEmail());
        b.swSetDark.setChecked(vm.getPrefs().isDarkTheme());
        b.swSetNotif.setChecked(vm.getPrefs().isNotificationsEnabled());
        b.swSetAutosave.setChecked(vm.getPrefs().isAutoSave());

        b.swSetDark.setOnCheckedChangeListener((btn, isChecked) -> {
            vm.getPrefs().setDarkTheme(isChecked);
            requireActivity().recreate();
        });

        b.btnSetSave.setOnClickListener(v -> {
            vm.getPrefs().setUserName(b.etSetName.getText().toString());
            vm.getPrefs().setUserEmail(b.etSetEmail.getText().toString());
            vm.getPrefs().setNotificationsEnabled(b.swSetNotif.isChecked());
            vm.getPrefs().setAutoSave(b.swSetAutosave.isChecked());
            Toast.makeText(getContext(), "Settings Saved!", Toast.LENGTH_SHORT).show();
        });

        b.btnSetLogout.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Sign Out of GitHub")
                .setMessage("Disconnect @" + ghUser + " and return to login screen?")
                .setPositiveButton("Logout", (d, w) -> {
                    vm.getPrefs().logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null).show());
        return b.getRoot();
    }
}
