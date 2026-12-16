package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.myappbuilder.R;
import com.myappbuilder.data.model.Project;
import com.myappbuilder.data.model.TemplateItem;
import com.myappbuilder.databinding.FragmentTemplatesBinding;
import com.myappbuilder.databinding.ItemCardGenericBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.util.Arrays;
import java.util.List;

public class TemplatesFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentTemplatesBinding b = FragmentTemplatesBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        List<TemplateItem> templates = Arrays.asList(
                new TemplateItem("E-Commerce Store", "Shopping", "", "<h1>Storefront</h1><button>Buy Now</button>", "body{padding:20px;font-family:sans-serif;}"),
                new TemplateItem("News Portal", "Media", "", "<h1>Daily News</h1><p>Breaking stories...</p>", "body{padding:20px;}"),
                new TemplateItem("Restaurant Menu", "Food", "", "<h1>Burger House</h1><ul><li>Classic Burger - $8</li></ul>", "body{background:#fff8f0;padding:20px;}"),
                new TemplateItem("Quiz Master", "Education", "", "<h1>Java Quiz</h1><p>What is JVM?</p>", "body{padding:20px;}")
        );

        b.rvTemplates.setLayoutManager(new GridLayoutManager(getContext(), 2));
        b.rvTemplates.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int vt) {
                return new RecyclerView.ViewHolder(ItemCardGenericBinding.inflate(LayoutInflater.from(p.getContext()), p, false).getRoot()) {};
            }
            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder h, int pos) {
                ItemCardGenericBinding ib = ItemCardGenericBinding.bind(h.itemView);
                TemplateItem t = templates.get(pos);
                ib.tvItemTitle.setText(t.title);
                ib.tvItemSubtitle.setText("Category: " + t.category);
                ib.btnItemPrimary.setVisibility(View.VISIBLE);
                ib.btnItemPrimary.setText("Use Template");
                ib.btnItemPrimary.setOnClickListener(v -> {
                    Project p = new Project(t.title + " App", "Template", t.sampleHtml, t.sampleCss, "", "", "com.myappbuilder.tpl", "1.0.0", 1, "ic_vector_default", "INTERNET", false);
                    vm.getRepo().insertProject(p);
                    vm.setActiveProject(p);
                    Toast.makeText(getContext(), "Created project from " + t.title, Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(v).navigate(R.id.nav_editor);
                });
            }
            @Override public int getItemCount() { return templates.size(); }
        });
        return b.getRoot();
    }
}
