package com.myappbuilder.data.remote;

import java.util.List;
import java.util.Map;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.HTTP;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

public interface ApiService {
    @GET("user")
    Call<Map<String, Object>> getAuthenticatedUser(@Header("Authorization") String authHeader);

    @GET("users/{username}")
    Call<Map<String, Object>> getPublicUser(@Path("username") String username);

    @GET("users/{username}/repos?sort=updated&per_page=40")
    Call<List<Map<String, Object>>> getUserRepos(@Path("username") String username);

    // Create a brand new GitHub Repository
    @POST("user/repos")
    Call<Map<String, Object>> createNewRepository(
            @Header("Authorization") String authHeader,
            @Body Map<String, Object> repoPayload
    );

    @GET("repos/{owner}/{repo}/branches")
    Call<List<Map<String, Object>>> getBranches(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo
    );

    @POST("repos/{owner}/{repo}/git/refs")
    Call<Map<String, Object>> createBranchRef(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Body Map<String, String> body
    );

    @GET("repos/{owner}/{repo}/commits?per_page=15")
    Call<List<Map<String, Object>>> getCommits(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Query("sha") String branch
    );

    @GET("repos/{owner}/{repo}/git/trees/{branch}?recursive=1")
    Call<Map<String, Object>> getRepoTree(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path("branch") String branch
    );

    @GET("repos/{owner}/{repo}/contents/{path}")
    Call<Map<String, Object>> getFileContent(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path,
            @Query("ref") String branch
    );

    @PUT("repos/{owner}/{repo}/contents/{path}")
    Call<Map<String, Object>> updateOrCreateFile(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path,
            @Body Map<String, Object> commitPayload
    );

    @HTTP(method = "DELETE", path = "repos/{owner}/{repo}/contents/{path}", hasBody = true)
    Call<Map<String, Object>> deleteFileFromRepo(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path(value = "path", encoded = true) String path,
            @Body Map<String, Object> deletePayload
    );

    @GET("repos/{owner}/{repo}/actions/workflows")
    Call<Map<String, Object>> getWorkflows(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo
    );

    @POST("repos/{owner}/{repo}/actions/workflows/{workflow_id}/dispatches")
    Call<Void> triggerWorkflow(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path("workflow_id") String workflowId,
            @Body Map<String, Object> body
    );

    @GET("repos/{owner}/{repo}/actions/runs?per_page=5")
    Call<Map<String, Object>> getWorkflowRuns(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo
    );

    @GET("repos/{owner}/{repo}/actions/runs/{run_id}/jobs")
    Call<Map<String, Object>> getRunJobs(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path("run_id") long runId
    );

    @GET("repos/{owner}/{repo}/actions/runs/{run_id}/artifacts")
    Call<Map<String, Object>> getRunArtifacts(
            @Header("Authorization") String authHeader,
            @Path("owner") String owner,
            @Path("repo") String repo,
            @Path("run_id") long runId
    );

    @Streaming
    @GET
    Call<ResponseBody> downloadArtifactZip(
            @Header("Authorization") String authHeader,
            @Url String archiveDownloadUrl
    );
}
