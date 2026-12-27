package com.uchiha.launcher;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private LinearLayout content;
    private int red = 0xFFE53935;
    private int surface = 0xFF1B1B22;
    private int muted = 0xFFAAAAB5;
    private String activeTab = "HOME";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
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
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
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
        LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(-1, -2);
        descParams.topMargin = dp(6);
        box.addView(description, descParams);
        if (action != null) {
            MaterialButton button = new MaterialButton(this);
            button.setText(action);
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-2, dp(44));
            buttonParams.topMargin = dp(14);
            box.addView(button, buttonParams);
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
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
        titleParams.topMargin = dp(8);
        header.addView(heading, titleParams);
        TextView sub = text(subtitle, 13, muted, false);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.topMargin = dp(4);
        header.addView(sub, subParams);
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
            item.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    activeTab.equals(tab) ? red : 0xFF292930));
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
        addCard("MODRINTH MARKETPLACE", "Search mods and modpacks directly from Modrinth.", "EXPLORE MODS", () -> showMarketplace("mod"));
        addCard("YOUR LIBRARY", "Installed content and profiles will appear here.", "VIEW MODPACKS", () -> showMarketplace("modpack"));
        addCard("PLAY", "Minecraft runtime is not connected yet. This button will become active after runtime integration.", null, () -> {});
    }

    private void showVersions() {
        activeTab = "HOME";
        setScreen("Game versions", "Choose a Minecraft version and mod loader.");
        addCard("Vanilla", "Official unmodified Minecraft profile.", "SELECT", this::showHome);
        addCard("Fabric", "Lightweight mod loader. Installer integration is coming next.", "SELECT", this::showHome);
        addCard("Forge / NeoForge", "Additional loader support is planned.", "SELECT", this::showHome);
    }

    private void showMarketplace(String projectType) {
        activeTab = projectType.equals("mod") ? "MODS" : "PACKS";
        setScreen(projectType.equals("mod") ? "Modrinth mods" : "Modrinth modpacks",
                "Live project search powered by the Modrinth API.");
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("Search Modrinth...");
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
            if (query.isEmpty()) {
                search.setError("Enter a project name");
                return;
            }
            searchButton.setEnabled(false);
            searchButton.setText("SEARCHING...");
            results.removeAllViews();
            results.addView(text("Loading projects from Modrinth...", 14, muted, false));

            ModrinthApi.search(query, projectType, new ModrinthApi.SearchCallback() {
                @Override
                public void onSuccess(List<ModrinthApi.Project> projects) {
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
                        LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(-1, -2);
                        d.topMargin = dp(5);
                        details.addView(description, d);
                        details.addView(text(String.format("%,d downloads", project.downloads), 11, red, true));
                        MaterialButton open = new MaterialButton(MainActivity.this);
                        open.setText("VIEW PROJECT");
                        open.setBackgroundTintList(android.content.res.ColorStateList.valueOf(red));
                        details.addView(open);
                        open.setOnClickListener(view -> startActivity(new android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://modrinth.com/" + projectType + "/" + project.slug))));
                        resultCard.addView(details);
                        results.addView(resultCard);
                    }
                }

                @Override
                public void onError(String message) {
                    searchButton.setEnabled(true);
                    searchButton.setText("SEARCH MODRINTH");
                    results.removeAllViews();
                    results.addView(text("Search failed: " + message, 14, 0xFFFF7777, false));
                }
            });
        });

        addCard("Supported categories", "Mods and modpacks are searchable now. Resource packs and shaders will be added as dedicated categories.", null, () -> {});
    }

    private void showSettings() {
        activeTab = "SETTINGS";
        setScreen("Settings", "Launcher preferences.");
        addCard("Appearance", "UCHIHA dark theme with red accents.", null, () -> {});
        addCard("Memory", "RAM allocation controls will be added with runtime integration.", null, () -> {});
        addCard("Accounts", "Microsoft sign-in is planned. No credentials are collected in this prototype.", null, () -> {});
        addCard("About", "UCHIHA Launcher • Android • Version 0.1.0", null, () -> {});
    }
}
