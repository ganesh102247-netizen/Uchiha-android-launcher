package com.uchiha.launcher;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public final class ModrinthApi {
    private static final OkHttpClient CLIENT = new OkHttpClient();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ModrinthApi() {}

    public static final class Project {
        public final String title;
        public final String description;
        public final String slug;
        public final String projectId;
        public final long downloads;

        Project(String title, String description, String slug, String projectId, long downloads) {
            this.title = title;
            this.description = description;
            this.slug = slug;
            this.projectId = projectId;
            this.downloads = downloads;
        }
    }

    public interface SearchCallback {
        void onSuccess(List<Project> projects);
        void onError(String message);
    }

    public static void search(String query, String projectType, SearchCallback callback) {
        HttpUrl url = HttpUrl.parse("https://api.modrinth.com/v2/search").newBuilder()
                .addQueryParameter("query", query)
                .addQueryParameter("facets", "[[\"project_type:" + projectType + "\"]]")
                .addQueryParameter("limit", "20")
                .build();

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "UchihaLauncher/0.1.0 (github.com/ganesh102247-netizen/Uchiha-android-launcher)")
                .get()
                .build();

        CLIENT.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, IOException error) {
                MAIN.post(() -> callback.onError(error.getMessage() == null
                        ? "Network request failed." : error.getMessage()));
            }

            @Override
            public void onResponse(okhttp3.Call call, Response response) throws IOException {
                try (Response closeable = response) {
                    if (!closeable.isSuccessful() || closeable.body() == null) {
                        MAIN.post(() -> callback.onError("Modrinth returned HTTP " + closeable.code()));
                        return;
                    }
                    JSONObject root = new JSONObject(closeable.body().string());
                    JSONArray hits = root.optJSONArray("hits");
                    List<Project> projects = new ArrayList<>();
                    if (hits != null) {
                        for (int i = 0; i < hits.length(); i++) {
                            JSONObject item = hits.optJSONObject(i);
                            if (item == null) continue;
                            projects.add(new Project(
                                    item.optString("title", "Untitled project"),
                                    item.optString("description", "No description provided."),
                                    item.optString("slug", ""),
                                    item.optString("project_id", ""),
                                    item.optLong("downloads", 0)
                            ));
                        }
                    }
                    MAIN.post(() -> callback.onSuccess(projects));
                } catch (Exception error) {
                    MAIN.post(() -> callback.onError("Could not read Modrinth results."));
                }
            }
        });
    }
}
