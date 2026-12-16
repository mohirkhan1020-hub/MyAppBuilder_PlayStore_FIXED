package com.myappbuilder.ui.fragments;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.myappbuilder.R;
import com.myappbuilder.databinding.FragmentDashboardBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class DashboardFragment extends Fragment {
    private FragmentDashboardBinding b;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentDashboardBinding.inflate(i, c, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        MainViewModel vm = new ViewModelProvider(requireActivity()).get(MainViewModel.class);
        vm.getAllProjects().observe(getViewLifecycleOwner(), list -> b.tvStatProjects.setText(String.valueOf(list.size())));

        int bal = vm.getPrefs().getWalletBalance();
        boolean pro = vm.getPrefs().isPro();
        b.tvStatWallet.setText("৳" + bal);
        b.tvWalletCardBalance.setText("৳ " + bal + ".00");
        b.tvStatPlan.setText(pro ? "PRO" : "Free");
        b.cardProBanner.setVisibility(pro ? View.GONE : View.VISIBLE);

        b.btnUpgradeBanner.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_subscription));
        b.btnAddMoneyDash.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_wallet));
        b.btnScQuickstart.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_quickstart));
        b.btnScWeb2app.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_web2app));
        b.btnScBuild.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_build_apk));
        b.btnScGithub.setOnClickListener(x -> Navigation.findNavController(x).navigate(R.id.nav_github_build));
    }
}
