package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.myappbuilder.R;
import com.myappbuilder.databinding.FragmentWeb2appBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class WebsiteToAppFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentWeb2appBinding b = FragmentWeb2appBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        b.btnW2aConvert.setOnClickListener(v -> {
            String url = b.etW2aUrl.getText().toString().trim();
            String name = b.etW2aName.getText().toString().trim();
            if (!Patterns.WEB_URL.matcher(url).matches() || name.isEmpty()) {
                Toast.makeText(getContext(), "Enter valid HTTPS URL & App Name", Toast.LENGTH_SHORT).show();
                return;
            }
            b.progressW2a.setVisibility(View.VISIBLE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!isAdded()) return;
                b.progressW2a.setVisibility(View.GONE);
                vm.setPrefillWeb2App(name, url);
                Navigation.findNavController(v).navigate(R.id.nav_build_apk);
            }, 900);
        });
        return b.getRoot();
    }
}
