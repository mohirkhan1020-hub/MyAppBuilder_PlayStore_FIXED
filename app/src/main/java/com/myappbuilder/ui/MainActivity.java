package com.myappbuilder.ui;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import com.bumptech.glide.Glide;
import com.myappbuilder.R;
import com.myappbuilder.data.local.PrefsManager;
import com.myappbuilder.databinding.ActivityMainBinding;
import com.myappbuilder.ui.viewmodel.MainViewModel;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AppBarConfiguration appBarConfiguration;
    private NavController navController;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = new PrefsManager(this);
        prefs.setDarkTheme(prefs.isDarkTheme());
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        new ViewModelProvider(this).get(MainViewModel.class);

        // Bind GitHub Profile to Navigation Drawer Header
        View headerView = binding.navView.getHeaderView(0);
        TextView tvName = headerView.findViewById(R.id.tv_nav_name);
        TextView tvHandle = headerView.findViewById(R.id.tv_nav_github_handle);
        ImageView ivAvatar = headerView.findViewById(R.id.iv_nav_avatar);

        tvName.setText(prefs.getUserName());
        tvHandle.setText("@" + prefs.getGithubUsername() + " • " + prefs.getGithubReposCount() + " Repos" + (prefs.isPro() ? " [PRO]" : ""));
        if (!prefs.getGithubAvatar().isEmpty()) {
            Glide.with(this).load(prefs.getGithubAvatar()).circleCrop().into(ivAvatar);
        }

        NavHostFragment navHost = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
        if (navHost != null) {
            navController = navHost.getNavController();
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_dashboard, R.id.nav_quickstart, R.id.nav_projects, R.id.nav_templates,
                    R.id.nav_editor, R.id.nav_preview, R.id.nav_web2app, R.id.nav_build_apk,
                    R.id.nav_github_build, R.id.nav_wallet, R.id.nav_subscription, R.id.nav_payments,
                    R.id.nav_push, R.id.nav_file_manager, R.id.nav_icon_library, R.id.nav_secure_converter,
                    R.id.nav_lab, R.id.nav_settings, R.id.nav_help, R.id.nav_privacy, R.id.nav_support
            ).setOpenableLayout(binding.drawerLayout).build();

            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
            NavigationUI.setupWithNavController(binding.navView, navController);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_toggle_theme) {
            prefs.setDarkTheme(!prefs.isDarkTheme());
            recreate();
            return true;
        }
        return NavigationUI.onNavDestinationSelected(item, navController) || super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, appBarConfiguration) || super.onSupportNavigateUp();
    }
}
