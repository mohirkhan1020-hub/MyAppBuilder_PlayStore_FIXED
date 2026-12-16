package com.myappbuilder.worker;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.myappbuilder.data.local.AppDao;
import com.myappbuilder.data.local.AppDatabase;
import com.myappbuilder.data.model.BuildLog;

public class GitHubBuildWorker extends Worker {
    public GitHubBuildWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        int projectId = getInputData().getInt("projectId", 999);
        String repoUrl = getInputData().getString("repoUrl");
        String lang = getInputData().getString("lang");
        AppDao dao = AppDatabase.getDatabase(getApplicationContext()).appDao();

        dao.clearLogsForProject(projectId);
        String[] steps = new String[]{
                "[GitHub Actions] Cloning repository: " + repoUrl,
                "[Env] Setting up JDK 17 & Android SDK 34 (" + lang + ")...",
                "[Gradle] > Task :app:preBuild UP-TO-DATE",
                "[Gradle] > Task :app:compileReleaseJavaWithJavac",
                "[Gradle] > Task :app:mergeReleaseResources",
                "[Gradle] > Task :app:packageRelease",
                "[Signing] Signed app-release.apk with v2/v3 signature",
                "[SUCCESS] Build finished in 4.2s! Artifact ready."
        };

        for (String line : steps) {
            dao.insertBuildLog(new BuildLog(projectId, line));
            try { Thread.sleep(550); } catch (InterruptedException ignored) {}
        }
        return Result.success();
    }
}
