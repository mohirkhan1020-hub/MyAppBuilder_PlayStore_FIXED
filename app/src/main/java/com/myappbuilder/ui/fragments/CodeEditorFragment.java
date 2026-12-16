package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.google.android.material.tabs.TabLayout;
import com.myappbuilder.R;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.databinding.FragmentCodeEditorBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class CodeEditorFragment extends Fragment {
    private FragmentCodeEditorBinding b;
    private String html = "<h1>Hello Android!</h1>\n<p>Built with MyAppBuilder Java IDE.</p>";
    private String css = "body { font-family: sans-serif; padding: 20px; background: #f8fafc; }\nh1 { color: #4f46e5; }";
    private String js = "console.log('App Initialized');";
    private int currentTab = 0;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentCodeEditorBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        Project active = vm.getActiveProject().getValue();
        if (active != null) {
            html = active.html != null ? active.html : html;
            css = active.css != null ? active.css : css;
            js = active.js != null ? active.js : js;
        }
        b.etCodeEditor.setText(html);

        b.tabCode.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                saveCurrentBuffer();
                currentTab = tab.getPosition();
                if (currentTab == 0) b.etCodeEditor.setText(html);
                else if (currentTab == 1) b.etCodeEditor.setText(css);
                else b.etCodeEditor.setText(js);
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        b.btnCodeSave.setOnClickListener(x -> {
            saveCurrentBuffer();
            if (active != null && active.id > 0) {
                active.html = html; active.css = css; active.js = js;
                vm.getRepo().updateProject(active);
            }
            Toast.makeText(getContext(), "Saved to Room DB!", Toast.LENGTH_SHORT).show();
        });

        b.btnCodeFormat.setOnClickListener(x -> {
            String txt = b.etCodeEditor.getText().toString().replace("><", ">\n<");
            b.etCodeEditor.setText(txt);
        });

        b.btnCodeRun.setOnClickListener(x -> {
            saveCurrentBuffer();
            String combined = "<!DOCTYPE html><html><head><style>" + css + "</style></head><body>" + html + "<script>" + js + "</script></body></html>";
            vm.setPreviewHtml(combined);
            Navigation.findNavController(x).navigate(R.id.nav_preview);
        });
    }

    private void saveCurrentBuffer() {
        String text = b.etCodeEditor.getText().toString();
        if (currentTab == 0) html = text;
        else if (currentTab == 1) css = text;
        else js = text;
    }
}
