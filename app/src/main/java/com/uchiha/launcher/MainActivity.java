package com.uchiha.launcher;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private LinearLayout content;
    private final int red = 0xFFE53935;
    private final int surface = 0xFF1B1B22;
    private final int muted = 0xFFAAAAB5;
    private String activeTab = "HOME";
    private String activeCategory = "mod";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }

    private MaterialCardView card() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(surface);
        card.setRadius(dp(18));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(0xFF30303A);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(8), 0, dp(8));
        card.setLayoutParams(params);
        return card;
    }

    private void addCard(String title, String subtitle, String action, Runnable onClick) {
        MaterialCardView card = card();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(18), dp(16), dp(18), dp(16));
        box.addView(text(title, 18, 0xFFFFFFFF, true));
        TextView description = text(subtitle, 13, muted, false);
        LinearLayout.LayoutParams desc = new LinearLayout.LayoutParams(-1, -2);
        desc.topMargin = dp(6);
        box.addView(description, desc);
        if (action != null) {
            MaterialButton button = new MaterialButton(this);
            button.setText(action);
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(44));
            p.topMargin = dp(14);
            box.addView(button, p);
            button.setOnClickListener(v -> onClick.run());
        }
        card.addView(box);
        content.addView(card);
    }

    private void setScreen(String title, String subtitle) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF101014);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22), dp(22), dp(22), dp(14));
        header.addView(text("うちは  •  UCHIHA", 13, red, true));
        TextView heading = text(title, 29, 0xFFFFFFFF, true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(8);
        header.addView(heading, tp);
        TextView sub = text(subtitle, 13, muted, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(4);
        header.addView(sub, sp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(4), dp(18), dp(18));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(0xFF19191F);
        nav.setPadding(dp(8), dp(8), dp(8), dp(8));
        nav.setGravity(Gravity.CENTER);
        String[] tabs = {"HOME", "MODS", "PACKS", "SETTINGS"};
        for (String tab : tabs) {
            MaterialButton item = new MaterialButton(this);
            item.setText(tab);
            item.setTextSize(10);
            item.setInsetTop(0);
            item.setInsetBottom(0);
            item.setCornerRadius(dp(12));
            item.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeTab.equals(tab) ? red : 0xFF292930));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(44), 1);
            p.setMargins(dp(3), 0, dp(3), 0);
            nav.addView(item, p);
            item.setOnClickListener(v -> navigate(tab));
        }
        root.addView(nav);
        setContentView(root);
    }

    private void navigate(String tab) {
        switch (tab) {
            case "MODS": showMarketplace("mod"); break;
            case "PACKS": showMarketplace("modpack"); break;
            case "SETTINGS": showSettings(); break;
            default: showHome(); break;
        }
    }

    private void showHome() {
        activeTab = "HOME";
        setScreen("Welcome back.", "Your Minecraft setup, in one place.");
        addCard("JAVA EDITION", "Launcher foundation is ready. Runtime integration is the next milestone.", "VERSION MANAGER", this::showVersions);
        addCard("MODRINTH MARKETPLACE", "Browse mods, modpacks, resource packs and shaders.", "EXPLORE MODS", () -> showMarketplace("mod"));
        addCard("YOUR LIBRARY", "Downloaded files are saved to your device's Downloads folder.", "VIEW RESOURCE PACKS", () -> showMarketplace("resourcepack"));
        addCard("PLAY", "Minecraft runtime and Microsoft sign-in are not connected yet.", null, () -> {});
    }

    private void showVersions() {
        activeTab = "HOME";
        setScreen("Game versions", "Current marketplace compatibility target: Minecraft Java 1.21.11.");
        addCard("Vanilla", "Official unmodified Minecraft profile. Runtime setup is still required.", null, () -> {});
        addCard("Fabric", "Lightweight mod loader. Loader installation is a future milestone.", null, () -> {});
        addCard("Forge / NeoForge", "Additional loader support is planned.", null, () -> {});
    }

    private void showMarketplace(String category) {
        activeCategory = category;
        activeTab = category.equals("mod") ? "MODS" : category.equals("modpack") ? "PACKS" : "HOME";
        String title = category.equals("mod") ? "Mods" : category.equals("modpack") ? "Modpacks" :
                category.equals("resourcepack") ? "Resource packs" : "Shaders";
        setScreen(title, "Modrinth marketplace • Minecraft Java 1.21.11");
        LinearLayout categories = new LinearLayout(this);
        categories.setOrientation(LinearLayout.HORIZONTAL);
        categories.setPadding(0, 0, 0, dp(8));
        String[][] choices = {{"MODS", "mod"}, {"PACKS", "modpack"}, {"RESOURCE PACKS", "resourcepack"}, {"SHADERS", "shader"}};
        for (String[] choice : choices) {
            MaterialButton b = new MaterialButton(this);
            b.setText(choice[0]);
            b.setTextSize(9);
            b.setInsetTop(0);
            b.setInsetBottom(0);
            b.setCornerRadius(dp(10));
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(category.equals(choice[1]) ? red : 0xFF30303A));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(42));
            p.setMargins(0, 0, dp(5), 0);
            categories.addView(b, p);
            b.setOnClickListener(v -> showMarketplace(choice[1]));
        }
        content.addView(categories);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Search " + title.toLowerCase() + " on Modrinth...");
        search.setHintTextColor(muted);
        search.setTextColor(0xFFFFFFFF);
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF555560));
        content.addView(search, new LinearLayout.LayoutParams(-1, dp(52)));

        MaterialButton searchButton = new MaterialButton(this);
        searchButton.setText("SEARCH MODRINTH");
        searchButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
        content.addView(searchButton);
        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        content.addView(results);

        searchButton.setOnClickListener(v -> {
            String query = search.getText().toString().trim();
            if (query.isEmpty()) { search.setError("Enter a project name"); return; }
            searchButton.setEnabled(false);
            searchButton.setText("SEARCHING...");
            results.removeAllViews();
            results.addView(text("Loading projects from Modrinth...", 14, muted, false));
            ModrinthApi.search(query, category, new ModrinthApi.SearchCallback() {
                @Override public void onSuccess(List<ModrinthApi.Project> projects) {
                    searchButton.setEnabled(true);
                    searchButton.setText("SEARCH MODRINTH");
                    results.removeAllViews();
                    if (projects.isEmpty()) {
                        results.addView(text("No projects found. Try another search.", 14, muted, false));
                        return;
                    }
                    for (ModrinthApi.Project project : projects) {
                        MaterialCardView resultCard = card();
                        LinearLayout details = new LinearLayout(MainActivity.this);
                        details.setOrientation(LinearLayout.VERTICAL);
                        details.setPadding(dp(16), dp(14), dp(16), dp(14));
                        details.addView(text(project.title, 17, 0xFFFFFFFF, true));
                        TextView description = text(project.description, 12, muted, false);
                        description.setMaxLines(3);
                        LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(-1, -2);
                        d.topMargin = dp(5);
                        details.addView(description, d);
                        details.addView(text(String.format("%,d downloads", project.downloads), 11, red, true));
                        LinearLayout actions = new LinearLayout(MainActivity.this);
                        actions.setOrientation(LinearLayout.HORIZONTAL);
                        MaterialButton download = new MaterialButton(MainActivity.this);
                        download.setText("DOWNLOAD");
                        download.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
                        MaterialButton open = new MaterialButton(MainActivity.this);
                        open.setText("VIEW");
                        open.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF383842));
                        actions.addView(download, new LinearLayout.LayoutParams(0, dp(44), 1));
                        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(0, dp(44), 1);
                        op.leftMargin = dp(8);
                        actions.addView(open, op);
                        details.addView(actions);
                        open.setOnClickListener(view -> startActivity(new android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                Uri.parse("https://modrinth.com/" + category + "/" + project.slug))));
                        download.setOnClickListener(view -> {
                            download.setEnabled(false);
                            download.setText("FETCHING...");
                            ModrinthApi.getLatestFile(project.projectId, "1.21.11", new ModrinthApi.FileCallback() {
                                @Override public void onFile(String fileName, String fileUrl) {
                                    try {
                                        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
                                        request.setTitle("UCHIHA • " + fileName);
                                        request.setDescription("Downloading from Modrinth");
                                        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                                        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                                                "UCHIHA/" + fileName);
                                        DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                                        manager.enqueue(request);
                                        Toast.makeText(MainActivity.this, "Download started. Check Downloads/UCHIHA.", Toast.LENGTH_LONG).show();
                                        download.setText("QUEUED");
                                    } catch (Exception e) {
                                        download.setEnabled(true);
                                        download.setText("RETRY");
                                        Toast.makeText(MainActivity.this, "Could not start download.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override public void onError(String message) {
                                    download.setEnabled(true);
                                    download.setText("RETRY");
                                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                                }
                            });
                        });
                        resultCard.addView(details);
                        results.addView(resultCard);
                    }
                }
                @Override public void onError(String message) {
                    searchButton.setEnabled(true);
                    searchButton.setText("SEARCH MODRINTH");
                    results.removeAllViews();
                    results.addView(text("Search failed: " + message, 14, 0xFFFF7777, false));
                }
            });
        });
        addCard("Download location", "Files are downloaded to the public Downloads/UCHIHA folder. They are not automatically installed into Minecraft yet.", null, () -> {});
    }

    private void showSettings() {
        activeTab = "SETTINGS";
        setScreen("Settings", "Launcher preferences.");
        addCard("Appearance", "UCHIHA dark theme with red accents.", null, () -> {});
        addCard("Game version", "Marketplace currently targets Minecraft Java 1.21.11.", null, () -> {});
        addCard("Accounts", "Microsoft sign-in is planned. This prototype does not collect credentials.", null, () -> {});
        addCard("About", "UCHIHA Launcher • Android • Version 0.2.0", null, () -> {});
    }
}
