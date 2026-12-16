package com.myappbuilder.data.remote;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit githubRetrofit;

    public static ApiService getGitHubService() {
        if (githubRetrofit == null) {
            githubRetrofit = new Retrofit.Builder()
                    .baseUrl("https://api.github.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return githubRetrofit.create(ApiService.class);
    }
}
