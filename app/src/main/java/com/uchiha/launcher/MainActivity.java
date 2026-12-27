package com.uchiha.launcher;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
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
    private final int red = 0xFFFF3348;
    private final int redDark = 0xFF9F1428;
    private final int background = 0xFF090A0F;
    private final int surface = 0xFF141620;
    private final int surface2 = 0xFF1B1F2B;
    private final int muted = 0xFF9BA2B3;
    private String activeTab = "HOME";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);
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
        if (bold) view.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        else view.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        view.setIncludeFontPadding(false);
        return view;
    }

    private GradientDrawable shape(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (strokeWidth > 0) drawable.setStroke(dp(strokeWidth), strokeColor);
        return drawable;
    }

    private GradientDrawable gradient(int top, int bottom, int radius) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{top, bottom});
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private MaterialCardView card() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(surface);
        card.setRadius(dp(18));
        card.setStrokeWidth(dp(1));
        card.setStrokeColor(0xFF292D3B);
        card.setCardElevation(dp(2));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(7), 0, dp(7));
        card.setLayoutParams(params);
        return card;
    }

    private MaterialButton button(String label, boolean primary) {
        MaterialButton button = new MaterialButton(this);
        button.setText(label);
        button.setTextSize(11);
        button.setTextColor(0xFFFFFFFF);
        button.setAllCaps(false);
        button.setCornerRadius(dp(12));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                primary ? red : surface2));
        button.setElevation(0);
        return button;
    }

    private void addCard(String title, String subtitle, String action, Runnable onClick) {
        MaterialCardView card = card();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(17), dp(16), dp(17), dp(16));

        TextView eyebrow = text("UCHIHA  /  LAUNCHER", 9, red, true);
        box.addView(eyebrow);
        TextView heading = text(title, 17, 0xFFF5F6FA, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(7);
        box.addView(heading, hp);

        TextView description = text(subtitle, 12, muted, false);
        description.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams desc = new LinearLayout.LayoutParams(-1, -2);
        desc.topMargin = dp(6);
        box.addView(description, desc);

        if (action != null) {
            MaterialButton btn = button(action + "  ›", true);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(42));
            p.topMargin = dp(13);
            box.addView(btn, p);
            btn.setOnClickListener(v -> onClick.run());
        }
        card.addView(box);
        content.addView(card);
    }

    private void addHero() {
        MaterialCardView hero = new MaterialCardView(this);
        hero.setRadius(dp(24));
        hero.setCardElevation(dp(5));
        hero.setStrokeWidth(dp(1));
        hero.setStrokeColor(0xFF762235);
        hero.setBackground(gradient(0xFF35101F, 0xFF17131F, 24));
        hero.setCardBackgroundColor(0xFF25111D);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(8), 0, dp(14));
        hero.setLayoutParams(cp);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(20), dp(20), dp(19));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView tag = text("YOUR WORLD. YOUR RULES.", 9, 0xFFFF9AA8, true);
        top.addView(tag);
        View spacer = new View(this);
        top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        TextView live = text("●  ANDROID", 9, 0xFFFFB7C0, true);
        live.setPadding(dp(9), dp(6), dp(9), dp(6));
        live.setBackground(shape(0x553D1826, 20, 0x66FF647B, 1));
        top.addView(live);
        box.addView(top);

        TextView title = text("ENTER THE\nUCHIHA WORLD.", 29, 0xFFFFFFFF, true);
        title.setLineSpacing(dp(1), 1f);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(17);
        box.addView(title, tp);

        TextView subtitle = text("A sharper home for your Minecraft Java setup.", 12, 0xFFD1BFC8, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(9);
        box.addView(subtitle, sp);

        MaterialButton explore = button("EXPLORE MARKETPLACE  ↗", true);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(46));
        bp.topMargin = dp(18);
        box.addView(explore, bp);
        explore.setOnClickListener(v -> showMarketplace("mod"));

        hero.addView(box);
        content.addView(hero);
    }

    private void setScreen(String title, String subtitle) {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(background);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(20), dp(17), dp(20), dp(13));

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark = text("U", 20, red, true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(shape(0xFF29121C, 12, 0xFF5A2334, 1));
        mark.setWidth(dp(38));
        mark.setHeight(dp(38));
        brandRow.addView(mark);

        LinearLayout brandText = new LinearLayout(this);
        brandText.setOrientation(LinearLayout.VERTICAL);
        brandText.setPadding(dp(10), 0, 0, 0);
        brandText.addView(text("UCHIHA", 14, 0xFFFFFFFF, true));
        brandText.addView(text("MINECRAFT LAUNCHER", 8, muted, true));
        brandRow.addView(brandText);

        View gap = new View(this);
        brandRow.addView(gap, new LinearLayout.LayoutParams(0, 1, 1));
        TextView version = text("BETA  •  0.2.0", 9, 0xFFFFA1AD, true);
        version.setPadding(dp(9), dp(7), dp(9), dp(7));
        version.setBackground(shape(0xFF25131D, 20, 0xFF633044, 1));
        brandRow.addView(version);
        header.addView(brandRow);

        TextView heading = text(title, 27, 0xFFF7F7FA, true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = dp(19);
        header.addView(heading, tp);
        TextView sub = text(subtitle, 11, muted, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(5);
        header.addView(sub, sp);
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(3), dp(18), dp(18));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout nav = new LinearLayout(this);
        nav.setBackgroundColor(0xFF11131B);
        nav.setPadding(dp(7), dp(8), dp(7), dp(8));
        nav.setGravity(Gravity.CENTER);
        String[] tabs = {"HOME", "MODS", "PACKS", "SETTINGS"};
        String[] icons = {"⌂", "✣", "▦", "⚙"};
        for (int i = 0; i < tabs.length; i++) {
            final String tab = tabs[i];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, dp(5), 0, dp(5));
            item.setBackground(shape(activeTab.equals(tab) ? 0xFF351522 : 0x00111111, 13,
                    activeTab.equals(tab) ? 0xFF793047 : 0x00111111, activeTab.equals(tab) ? 1 : 0));
            TextView icon = text(icons[i], 17, activeTab.equals(tab) ? red : 0xFF858B9A, true);
            item.addView(icon);
            TextView label = text(tab, 8, activeTab.equals(tab) ? 0xFFFFA4B0 : muted, true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.topMargin = dp(3);
            item.addView(label, lp);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(55), 1);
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
        setScreen("Dashboard", "Everything for your next Minecraft session.");
        addHero();
        addCard("JAVA EDITION", "Manage your Minecraft Java profiles. Runtime and account connection are still in development.", "OPEN VERSION MANAGER", this::showVersions);
        addCard("MODRINTH MARKETPLACE", "Discover mods, modpacks, resource packs and shaders for Java Edition.", "BROWSE MODS", () -> showMarketplace("mod"));
        addCard("YOUR DOWNLOADS", "Marketplace files are saved to Downloads/UCHIHA. Automatic game installation is not ready yet.", "OPEN MARKETPLACE", () -> showMarketplace("resourcepack"));
        addCard("PLAY STATUS", "The launcher interface is being built. Microsoft sign-in, entitlement checks and the Android game runtime are not connected yet.", null, () -> {});
    }

    private void showVersions() {
        activeTab = "HOME";
        setScreen("Game profiles", "Choose the setup you want to prepare.");
        addCard("VANILLA  /  1.21.11", "Official unmodified Minecraft profile. The Android runtime still needs to be integrated.", null, () -> {});
        addCard("FABRIC", "Lightweight mod-loader profile. Loader installation is planned.", null, () -> {});
        addCard("FORGE  /  NEOFORGE", "Mod-loader support planned for a later build.", null, () -> {});
    }

    private void showMarketplace(String category) {
        activeTab = category.equals("mod") ? "MODS" : category.equals("modpack") ? "PACKS" : "HOME";
        String title = category.equals("mod") ? "Mods" : category.equals("modpack") ? "Modpacks" :
                category.equals("resourcepack") ? "Resource packs" : "Shaders";
        setScreen(title, "MODRINTH  /  JAVA EDITION  /  1.21.11");

        TextView hint = text("DISCOVER COMMUNITY CONTENT", 9, 0xFFFF8F9E, true);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.bottomMargin = dp(9);
        content.addView(hint, hintParams);

        HorizontalScrollView categoryScroll = new HorizontalScrollView(this);
        categoryScroll.setHorizontalScrollBarEnabled(false);
        categoryScroll.setVerticalScrollBarEnabled(false);
        categoryScroll.setFillViewport(false);
        LinearLayout categories = new LinearLayout(this);
        categories.setOrientation(LinearLayout.HORIZONTAL);
        String[][] choices = {{"MODS", "mod"}, {"MODPACKS", "modpack"}, {"RESOURCE PACKS", "resourcepack"}, {"SHADERS", "shader"}};
        for (String[] choice : choices) {
            MaterialButton b = button(choice[0], category.equals(choice[1]));
            b.setTextSize(9);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(40));
            p.setMargins(0, 0, dp(6), dp(8));
            categories.addView(b, p);
            b.setOnClickListener(v -> showMarketplace(choice[1]));
        }
        categoryScroll.addView(categories);
        content.addView(categoryScroll);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(13);
        search.setHint("Search " + title.toLowerCase() + "...");
        search.setHintTextColor(0xFF777E8D);
        search.setTextColor(0xFFFFFFFF);
        search.setPadding(dp(15), 0, dp(15), 0);
        search.setBackground(shape(surface2, 14, 0xFF353A49, 1));
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-1, dp(51));
        searchParams.bottomMargin = dp(9);
        content.addView(search, searchParams);

        MaterialButton searchButton = button("SEARCH MODRINTH  ↗", true);
        content.addView(searchButton, new LinearLayout.LayoutParams(-1, dp(45)));
        LinearLayout results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams resultParams = new LinearLayout.LayoutParams(-1, -2);
        resultParams.topMargin = dp(9);
        content.addView(results, resultParams);

        searchButton.setOnClickListener(v -> {
            String query = search.getText().toString().trim();
            if (query.isEmpty()) { search.setError("Enter a project name"); return; }
            searchButton.setEnabled(false);
            searchButton.setText("SEARCHING...");
            results.removeAllViews();
            results.addView(text("Connecting to Modrinth...", 13, muted, false));
            ModrinthApi.search(query, category, new ModrinthApi.SearchCallback() {
                @Override public void onSuccess(List<ModrinthApi.Project> projects) {
                    searchButton.setEnabled(true);
                    searchButton.setText("SEARCH MODRINTH  ↗");
                    results.removeAllViews();
                    if (projects.isEmpty()) {
                        results.addView(text("No projects found. Try another search.", 13, muted, false));
                        return;
                    }
                    for (ModrinthApi.Project project : projects) {
                        MaterialCardView resultCard = card();
                        LinearLayout details = new LinearLayout(MainActivity.this);
                        details.setOrientation(LinearLayout.VERTICAL);
                        details.setPadding(dp(15), dp(15), dp(15), dp(15));
                        details.addView(text(project.title, 16, 0xFFF5F6FA, true));
                        TextView description = text(project.description, 11, muted, false);
                        description.setMaxLines(3);
                        description.setLineSpacing(dp(2), 1f);
                        LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(-1, -2);
                        d.topMargin = dp(7);
                        details.addView(description, d);
                        TextView downloads = text(String.format("%,d DOWNLOADS", project.downloads), 9, 0xFFFF8495, true);
                        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(-1, -2);
                        dl.topMargin = dp(9);
                        details.addView(downloads, dl);

                        LinearLayout actions = new LinearLayout(MainActivity.this);
                        actions.setOrientation(LinearLayout.HORIZONTAL);
                        MaterialButton download = button("DOWNLOAD", true);
                        MaterialButton open = button("VIEW PROJECT", false);
                        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(42), 1);
                        ap.topMargin = dp(12);
                        actions.addView(download, ap);
                        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(0, dp(42), 1);
                        op.leftMargin = dp(7);
                        op.topMargin = dp(12);
                        actions.addView(open, op);
                        details.addView(actions);

                        open.setOnClickListener(view -> startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://modrinth.com/" + category + "/" + project.slug))));
                        download.setOnClickListener(view -> {
                            download.setEnabled(false);
                            download.setText("FETCHING...");
                            ModrinthApi.getLatestFile(project.projectId, "1.21.11", new ModrinthApi.FileCallback() {
                                @Override public void onFile(String fileName, String fileUrl) {
                                    try {
                                        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(fileUrl));
                                        request.setTitle("UCHIHA  •  " + fileName);
                                        request.setDescription("Downloading from Modrinth");
                                        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                                        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "UCHIHA/" + fileName);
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
                    searchButton.setText("SEARCH MODRINTH  ↗");
                    results.removeAllViews();
                    results.addView(text("Search failed: " + message, 12, 0xFFFF7788, false));
                }
            });
        });

        addCard("DOWNLOAD LOCATION", "Files are currently saved to Downloads/UCHIHA. Automatic installation into a Minecraft instance is a separate feature still under development.", null, () -> {});
    }

    private void showSettings() {
        activeTab = "SETTINGS";
        setScreen("Settings", "Tune the launcher experience.");
        addCard("APPEARANCE", "UCHIHA dark interface, crimson accents and high-contrast surfaces.", null, () -> {});
        addCard("GAME VERSION", "Marketplace compatibility is currently set to Minecraft Java 1.21.11.", null, () -> {});
        addCard("MICROSOFT ACCOUNT", "Secure Microsoft sign-in and Java entitlement verification are planned. Never enter your password into this prototype.", null, () -> {});
        addCard("ABOUT UCHIHA", "UCHIHA Launcher for Android  •  Build 0.2.0", null, () -> {});
    }
}
