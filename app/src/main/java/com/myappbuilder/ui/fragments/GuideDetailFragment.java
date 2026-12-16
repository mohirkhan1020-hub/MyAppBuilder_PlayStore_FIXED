package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;

public class GuideDetailFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        LinearLayout ll = new LinearLayout(requireContext());
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(48, 48, 48, 48);

        TextView title = new TextView(requireContext());
        title.setTextSize(22f);
        title.setText(getArguments() != null ? getArguments().getString("title") : "Guide");

        TextView body = new TextView(requireContext());
        body.setTextSize(15f);
        body.setPadding(0, 24, 0, 0);
        body.setText(getArguments() != null ? getArguments().getString("content") : "");

        ll.addView(title);
        ll.addView(body);
        return ll;
    }
}
