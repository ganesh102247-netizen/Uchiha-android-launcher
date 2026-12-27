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
        public final String title, description, slug, projectId;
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

    public interface FileCallback {
        void onFile(String fileName, String fileUrl);
        void onError(String message);
    }

    public static void search(String query, String projectType, SearchCallback callback) {
        HttpUrl url = HttpUrl.parse("https://api.modrinth.com/v2/search").newBuilder()
                .addQueryParameter("query", query)
                .addQueryParameter("facets", "[[\\"project_type:" + projectType + "\\"]]")
                .addQueryParameter("limit", "20")
                .build();
        Request request = new Request.Builder().url(url)
                .header("User-Agent", "UchihaLauncher/0.2.0 (github.com/ganesh102247-netizen/Uchiha-android-launcher)")
                .get().build();
        CLIENT.newCall(request).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(okhttp3.Call call, IOException error) {
                MAIN.post(() -> callback.onError(error.getMessage() == null ? "Network request failed." : error.getMessage()));
            }
            @Override public void onResponse(okhttp3.Call call, Response response) throws IOException {
                try (Response closeable = response) {
                    if (!closeable.isSuccessful() || closeable.body() == null) {
                        int code = closeable.code();
                        MAIN.post(() -> callback.onError("Modrinth returned HTTP " + code));
                        return;
                    }
                    JSONObject root = new JSONObject(closeable.body().string());
                    JSONArray hits = root.optJSONArray("hits");
                    List<Project> projects = new ArrayList<>();
                    if (hits != null) for (int i = 0; i < hits.length(); i++) {
                        JSONObject item = hits.optJSONObject(i);
                        if (item == null) continue;
                        projects.add(new Project(item.optString("title", "Untitled project"),
                                item.optString("description", "No description provided."),
                                item.optString("slug", ""), item.optString("project_id", ""),
                                item.optLong("downloads", 0)));
                    }
                    MAIN.post(() -> callback.onSuccess(projects));
                } catch (Exception error) {
                    MAIN.post(() -> callback.onError("Could not read Modrinth results."));
                }
            }
        });
    }

    public static void getLatestFile(String projectId, String gameVersion, FileCallback callback) {
        HttpUrl url = HttpUrl.parse("https://api.modrinth.com/v2/project/" + projectId + "/version")
                .newBuilder().addQueryParameter("game_versions", "[\\"" + gameVersion + "\\"]")
                .build();
        Request request = new Request.Builder().url(url)
                .header("User-Agent", "UchihaLauncher/0.2.0 (github.com/ganesh102247-netizen/Uchiha-android-launcher)")
                .get().build();
        CLIENT.newCall(request).enqueue(new okhttp3.Callback() {
            @Override public void onFailure(okhttp3.Call call, IOException error) {
                MAIN.post(() -> callback.onError("Could not connect to Modrinth."));
            }
            @Override public void onResponse(okhttp3.Call call, Response response) throws IOException {
                try (Response closeable = response) {
                    if (!closeable.isSuccessful() || closeable.body() == null) {
                        MAIN.post(() -> callback.onError("No compatible version was found."));
                        return;
                    }
                    JSONArray versions = new JSONArray(closeable.body().string());
                    for (int i = 0; i < versions.length(); i++) {
                        JSONObject version = versions.optJSONObject(i);
                        if (version == null) continue;
                        JSONArray files = version.optJSONArray("files");
                        if (files == null || files.length() == 0) continue;
                        JSONObject selected = null;
                        for (int j = 0; j < files.length(); j++) {
                            JSONObject file = files.optJSONObject(j);
                            if (file != null && file.optBoolean("primary", false)) { selected = file; break; }
                        }
                        if (selected == null) selected = files.optJSONObject(0);
                        if (selected == null) continue;
                        String name = selected.optString("filename", "modrinth-download.jar");
                        String downloadUrl = selected.optString("url", "");
                        if (!downloadUrl.isEmpty()) {
                            String finalName = name;
                            MAIN.post(() -> callback.onFile(finalName, downloadUrl));
                            return;
                        }
                    }
                    MAIN.post(() -> callback.onError("No downloadable file was found for Minecraft " + gameVersion + "."));
                } catch (Exception error) {
                    MAIN.post(() -> callback.onError("Could not read the Modrinth version response."));
                }
            }
        });
    }
}
