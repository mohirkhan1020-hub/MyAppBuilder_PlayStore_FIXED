package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.myappbuilder.databinding.FragmentQuickStartBinding;

public class QuickStartFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentQuickStartBinding b = FragmentQuickStartBinding.inflate(i, c, false);
        String[] titles = {"Step 1 of 4: Choose Source", "Step 2 of 4: Edit & Preview", "Step 3 of 4: App Features", "Step 4 of 4: Build & Install"};

        b.vpQuickstart.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                LinearLayout page = new LinearLayout(parent.getContext());
                page.setOrientation(LinearLayout.VERTICAL);
                page.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                return new RecyclerView.ViewHolder(page) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
                LinearLayout page = (LinearLayout) holder.itemView;
                page.removeAllViews();
                if (pos == 0) {
                    RadioGroup rg = new RadioGroup(requireContext());
                    for (String opt : new String[]{"Website HTTPS URL", "Blank HTML/CSS/JS Project", "Ready-Made UI Template"}) {
                        RadioButton rb = new RadioButton(requireContext());
                        rb.setText(opt);
                        rg.addView(rb);
                    }
                    page.addView(rg);
                } else if (pos == 1) {
                    EditText ed = new EditText(requireContext());
                    ed.setText("<h1>Quick Start App</h1>");
                    WebView wv = new WebView(requireContext());
                    wv.loadData("<h1>Quick Start App</h1>", "text/html", "UTF-8");
                    page.addView(ed);
                    page.addView(wv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 400));
                } else if (pos == 2) {
                    EditText name = new EditText(requireContext()); name.setHint("App Name");
                    CheckBox perm = new CheckBox(requireContext()); perm.setText("Enable Internet & Camera Permissions");
                    CheckBox nav = new CheckBox(requireContext()); nav.setText("Enable Bottom Navigation Bar");
                    page.addView(name); page.addView(perm); page.addView(nav);
                } else {
                    Button build = new Button(requireContext());
                    build.setText("Build & Download APK");
                    build.setOnClickListener(v -> Toast.makeText(getContext(), "QuickStart APK Ready!", Toast.LENGTH_SHORT).show());
                    page.addView(build);
                }
            }
            @Override public int getItemCount() { return 4; }
        });

        b.vpQuickstart.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                b.tvQsStepTitle.setText(titles[position]);
            }
        });

        b.btnQsPrev.setOnClickListener(v -> b.vpQuickstart.setCurrentItem(Math.max(0, b.vpQuickstart.getCurrentItem() - 1)));
        b.btnQsNext.setOnClickListener(v -> b.vpQuickstart.setCurrentItem(Math.min(3, b.vpQuickstart.getCurrentItem() + 1)));
        return b.getRoot();
    }
}
