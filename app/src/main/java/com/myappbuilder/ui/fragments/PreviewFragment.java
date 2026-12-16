package com.myappbuilder.ui.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.myappbuilder.databinding.FragmentPreviewBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class PreviewFragment extends Fragment {
    private FragmentPreviewBinding b;

    @SuppressLint("SetJavaScriptEnabled")
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentPreviewBinding.inflate(i, c, false);
        b.webviewPreview.getSettings().setJavaScriptEnabled(true);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        vm.getPreviewHtml().observe(getViewLifecycleOwner(), html ->
                b.webviewPreview.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null));

        b.btnSizePhone.setOnClickListener(x -> resizeFrame(820));
        b.btnSizeTablet.setOnClickListener(x -> resizeFrame(1100));
        b.btnSizeDesktop.setOnClickListener(x -> resizeFrame(ViewGroup.LayoutParams.MATCH_PARENT));
        b.btnPreviewReload.setOnClickListener(x -> b.webviewPreview.reload());
    }

    private void resizeFrame(int widthPx) {
        ViewGroup.LayoutParams lp = b.cardDeviceFrame.getLayoutParams();
        lp.width = widthPx;
        b.cardDeviceFrame.setLayoutParams(lp);
    }
}
