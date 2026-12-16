package com.myappbuilder.ui.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.myappbuilder.data.local.PrefsManager;
import com.myappbuilder.data.remote.RetrofitClient;
import com.myappbuilder.databinding.ActivityLoginBinding;
import com.myappbuilder.ui.MainActivity;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding b;
    private PrefsManager prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = new PrefsManager(this);
        prefs.setDarkTheme(prefs.isDarkTheme());
        super.onCreate(savedInstanceState);

        if (prefs.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        b.btnGithubOauthBrowser.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/settings/tokens/new?scopes=repo,workflow&description=MyAppBuilder_Pro"));
            startActivity(i);
        });

        b.btnGithubSignin.setOnClickListener(v -> {
            String username = b.etLoginGhUser.getText() != null ? b.etLoginGhUser.getText().toString().trim() : "";
            String token = b.etLoginGhToken.getText() != null ? b.etLoginGhToken.getText().toString().trim() : "";

            if (username.isEmpty() && token.isEmpty()) {
                Toast.makeText(this, "Enter GitHub Username or Personal Access Token", Toast.LENGTH_SHORT).show();
                return;
            }

            b.progressLogin.setVisibility(View.VISIBLE);
            b.btnGithubSignin.setEnabled(false);

            Call<Map<String, Object>> call = !token.isEmpty()
                    ? RetrofitClient.getGitHubService().getAuthenticatedUser("Bearer " + token)
                    : RetrofitClient.getGitHubService().getPublicUser(username);

            call.enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(@NonNull Call<Map<String, Object>> c, @NonNull Response<Map<String, Object>> res) {
                    b.progressLogin.setVisibility(View.GONE);
                    b.btnGithubSignin.setEnabled(true);
                    if (res.isSuccessful() && res.body() != null) {
                        Map<String, Object> data = res.body();
                        String login = String.valueOf(data.get("login"));
                        String name = data.get("name") != null ? String.valueOf(data.get("name")) : login;
                        String email = data.get("email") != null ? String.valueOf(data.get("email")) : login + "@users.noreply.github.com";
                        String avatar = data.get("avatar_url") != null ? String.valueOf(data.get("avatar_url")) : "";
                        int repos = data.get("public_repos") instanceof Number ? ((Number) data.get("public_repos")).intValue() : 0;

                        prefs.setLoggedIn(true);
                        prefs.setGithubUsername(login);
                        prefs.setGithubToken(token);
                        prefs.setGithubAvatar(avatar);
                        prefs.setGithubReposCount(repos);
                        prefs.setUserName(name);
                        prefs.setUserEmail(email);

                        Toast.makeText(LoginActivity.this, "Signed in as @" + login, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "GitHub Auth Failed (HTTP " + res.code() + "). Check username/token.", Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Map<String, Object>> c, @NonNull Throwable t) {
                    b.progressLogin.setVisibility(View.GONE);
                    b.btnGithubSignin.setEnabled(true);
                    // Offline fallback login if no internet
                    String fallbackUser = username.isEmpty() ? "github_dev" : username;
                    prefs.setLoggedIn(true);
                    prefs.setGithubUsername(fallbackUser);
                    prefs.setGithubToken(token);
                    prefs.setUserName(fallbackUser);
                    Toast.makeText(LoginActivity.this, "Offline Mode: Signed in as @" + fallbackUser, Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                    finish();
                }
            });
        });
    }
}
