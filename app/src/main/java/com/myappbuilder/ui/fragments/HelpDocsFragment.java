package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.myappbuilder.R;
import com.myappbuilder.data.model.*;
import com.myappbuilder.databinding.FragmentHelpDocsBinding;
import com.myappbuilder.ui.adapters.*;
import com.myappbuilder.ui.viewmodel.MainViewModel;
import java.util.*;

public class HelpDocsFragment extends Fragment {
    private List<Guide> allGuides = new ArrayList<>();
    private List<FaqItem> allFaqs = new ArrayList<>();
    private String selectedCat = "All";

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        FragmentHelpDocsBinding b = FragmentHelpDocsBinding.inflate(i, c, false);
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);

        GuideAdapter guideAdapter = new GuideAdapter(g -> {
            Bundle args = new Bundle();
            args.putString("title", g.title);
            args.putString("content", g.content);
            Navigation.findNavController(b.getRoot()).navigate(R.id.nav_guide_detail, args);
        });
        b.rvGuides.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvGuides.setAdapter(guideAdapter);

        FaqAdapter faqAdapter = new FaqAdapter();
        b.rvFaqs.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvFaqs.setAdapter(faqAdapter);

        SimpleStringAdapter glossaryAdapter = new SimpleStringAdapter();
        b.rvGlossary.setLayoutManager(new LinearLayoutManager(getContext()));
        b.rvGlossary.setAdapter(glossaryAdapter);

        Runnable applyFilter = () -> {
            String q = b.etHelpSearch.getText().toString().toLowerCase();
            List<Guide> fg = new ArrayList<>();
            for (Guide g : allGuides) {
                boolean catOk = selectedCat.equals("All") || g.category.equalsIgnoreCase(selectedCat);
                if (catOk && (g.title.toLowerCase().contains(q) || g.description.toLowerCase().contains(q))) fg.add(g);
            }
            guideAdapter.submitList(fg);

            List<FaqItem> ff = new ArrayList<>();
            for (FaqItem f : allFaqs) if (f.question.toLowerCase().contains(q) || f.answer.toLowerCase().contains(q)) ff.add(f);
            faqAdapter.submitList(ff);
        };

        vm.getAllGuides().observe(getViewLifecycleOwner(), list -> { allGuides = list; applyFilter.run(); });
        vm.getAllFaqs().observe(getViewLifecycleOwner(), list -> { allFaqs = list; applyFilter.run(); });
        vm.getAllGlossary().observe(getViewLifecycleOwner(), list -> {
            List<String> terms = new ArrayList<>();
            for (GlossaryItem item : list) terms.add(item.term + " — " + item.definition);
            glossaryAdapter.submitList(terms);
        });

        b.etHelpSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int d, int e) {}
            @Override public void onTextChanged(CharSequence s, int a, int d, int e) { applyFilter.run(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        b.cgHelpCats.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.contains(R.id.chip_cat_start)) selectedCat = "Getting Started";
            else if (ids.contains(R.id.chip_cat_build)) selectedCat = "Build Apps";
            else if (ids.contains(R.id.chip_cat_gh)) selectedCat = "GitHub Build";
            else if (ids.contains(R.id.chip_cat_acc)) selectedCat = "Account";
            else if (ids.contains(R.id.chip_cat_tools)) selectedCat = "Tools";
            else selectedCat = "All";
            applyFilter.run();
        });
        return b.getRoot();
    }
}
