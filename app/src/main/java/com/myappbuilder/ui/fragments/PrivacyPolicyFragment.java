package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.myappbuilder.databinding.FragmentPrivacyBinding;

public class PrivacyPolicyFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return FragmentPrivacyBinding.inflate(i, c, false).getRoot();
    }
}
