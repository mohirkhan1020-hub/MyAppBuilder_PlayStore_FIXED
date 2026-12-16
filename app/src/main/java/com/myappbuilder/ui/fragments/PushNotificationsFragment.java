package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.myappbuilder.R;
import com.myappbuilder.data.model.PushMessage;
import com.myappbuilder.databinding.FragmentPushBinding;
import com.myappbuilder.ui.adapters.SimpleStringAdapter;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.text.SimpleDateFormat;
import java.util.*;

public class PushNotificationsFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentPushBinding b = FragmentPushBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        b.layoutPushLock.setVisibility(vm.getPrefs().isPro() ? View.GONE : View.VISIBLE);
        b.btnPushUnlock.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_subscription));

        b.spPushTarget.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, new String[]{"All Users", "Android 14+", "Active Buyers"}));
        SimpleStringAdapter adapter = new SimpleStringAdapter();
        b.rvPushSent.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvPushSent.setAdapter(adapter);

        vm.getAllPushMessages().observe(getViewLifecycleOwner(), list -> {
            List<String> rows = new ArrayList<>();
            for (PushMessage m : list) rows.add(m.title + ": " + m.body + " [" + m.target + " • " + m.sentAt + "]");
            adapter.submitList(rows);
        });

        b.btnPushSend.setOnClickListener(v -> {
            String t = b.etPushTitle.getText().toString().trim();
            String body = b.etPushBody.getText().toString().trim();
            if (t.isEmpty() || body.isEmpty()) return;
            String now = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
            vm.getRepo().insertPushMessage(new PushMessage(t, body, b.spPushTarget.getSelectedItem().toString(), now));
            b.etPushTitle.setText("");
            b.etPushBody.setText("");
            Toast.makeText(getContext(), "Push Broadcast Sent!", Toast.LENGTH_SHORT).show();
        });
        return b.getRoot();
    }
}
