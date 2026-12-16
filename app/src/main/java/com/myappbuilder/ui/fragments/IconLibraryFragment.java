package com.myappbuilder.ui.fragments;

import android.content.*;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.myappbuilder.R;
import com.myappbuilder.databinding.FragmentIconLibraryBinding;
import java.util.*;

public class IconLibraryFragment extends Fragment {
    private final String[] names = {"ic_code", "ic_folder", "ic_android", "ic_lock", "ic_theme", "ic_search", "ic_globe", "ic_wallet", "ic_crown", "ic_bell", "ic_settings", "ic_vector_default"};
    private final int[] resIds = {R.drawable.ic_code, R.drawable.ic_folder, R.drawable.ic_android, R.drawable.ic_lock, R.drawable.ic_theme, R.drawable.ic_search, R.drawable.ic_globe, R.drawable.ic_wallet, R.drawable.ic_crown, R.drawable.ic_bell, R.drawable.ic_settings, R.drawable.ic_vector_default};
    private List<Integer> filteredIdx = new ArrayList<>();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentIconLibraryBinding b = FragmentIconLibraryBinding.inflate(i, c, false);
        for (int idx = 0; idx < names.length; idx++) filteredIdx.add(idx);

        RecyclerView.Adapter<RecyclerView.ViewHolder> adapter = new RecyclerView.Adapter<>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                LinearLayout ll = new LinearLayout(p.getContext());
                ll.setOrientation(LinearLayout.VERTICAL);
                ll.setGravity(Gravity.CENTER);
                ll.setPadding(16, 24, 16, 24);
                ImageView iv = new ImageView(p.getContext()); iv.setId(android.R.id.icon);
                TextView tv = new TextView(p.getContext()); tv.setId(android.R.id.text1); tv.setTextSize(11f);
                ll.addView(iv, new LinearLayout.LayoutParams(72, 72));
                ll.addView(tv);
                return new RecyclerView.ViewHolder(ll) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                int real = filteredIdx.get(pos);
                ((ImageView) h.itemView.findViewById(android.R.id.icon)).setImageResource(resIds[real]);
                ((TextView) h.itemView.findViewById(android.R.id.text1)).setText(names[real]);
                h.itemView.setOnClickListener(v -> {
                    ClipboardManager cm = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("icon", names[real]));
                    Toast.makeText(getContext(), "Copied: " + names[real], Toast.LENGTH_SHORT).show();
                });
            }
            @Override public int getItemCount() { return filteredIdx.size(); }
        };

        b.rvIcons.setLayoutManager(new GridLayoutManager(getContext(), 4));
        b.rvIcons.setAdapter(adapter);

        b.etIconSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int d, int e) {}
            @Override public void onTextChanged(CharSequence s, int a, int d, int e) {
                filteredIdx.clear();
                for (int idx = 0; idx < names.length; idx++)
                    if (names[idx].contains(s.toString().toLowerCase())) filteredIdx.add(idx);
                adapter.notifyDataSetChanged();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return b.getRoot();
    }
}
