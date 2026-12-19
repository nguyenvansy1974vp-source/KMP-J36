package com.bmwgaming.j36launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class LauncherActivity extends Activity {
    private LinearLayout root;
    private final int bg = Color.rgb(8,8,12);
    private final int pink = Color.rgb(174,0,91);
    private boolean retro;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        retro = BuildConfig.FLAVOR.equals("retro");
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        build();
    }

    private void build() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.setBackgroundColor(bg);
        setContentView(root);
        TextView heading = text(retro ? "Garlic-style  •  J36 Retro" : "ỨNG DỤNG  •  J36", 22, Color.WHITE, true);
        root.addView(heading, new LinearLayout.LayoutParams(-1, dp(42)));
        if (retro) buildRetro(); else buildApps();
    }

    private void buildRetro() {
        TextView sub = text("RECENT     ★ FAVORITES     🎮 CONSOLES     RETROARCH", 13, pink, true);
        root.addView(sub);
        TextView hint = text("THƯ VIỆN GAME", 16, Color.WHITE, true);
        hint.setPadding(0, dp(12), 0, dp(4));
        root.addView(hint);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        addTile(row, "GBA", "Game Boy Advance");
        addTile(row, "GB / GBC", "Game Boy");
        addTile(row, "NES", "Nintendo");
        addTile(row, "SNES", "Super Nintendo");
        addTile(row, "PS1", "PlayStation");
        TextView note = text("Chọn hệ máy để mở giả lập đã cài. ROM có thể chọn từ thẻ SD.", 12, Color.LTGRAY, false);
        root.addView(note);
        Button apps = button("MỞ ỨNG DỤNG");
        apps.setOnClickListener(v -> openAppsOrSettings());
        root.addView(apps, new LinearLayout.LayoutParams(-1, dp(42)));
    }

    private void addTile(LinearLayout row, String title, String desc) {
        LinearLayout tile = new LinearLayout(this);
        tile.setGravity(Gravity.CENTER);
        tile.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(45, 8, 31));
        shape.setCornerRadius(dp(10));
        shape.setStroke(dp(1), pink);
        tile.setBackground(shape);
        TextView t = text(title, 17, Color.WHITE, true);
        TextView d = text(desc, 9, Color.LTGRAY, false);
        tile.addView(t); tile.addView(d);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.setMargins(dp(2), dp(6), dp(2), dp(6));
        row.addView(tile, p);
        tile.setOnClickListener(v -> showEmulators(title));
    }

    private void showEmulators(String system) {
        ArrayList<ApplicationInfo> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo a : pm.getInstalledApplications(0)) {
            String n = pm.getApplicationLabel(a).toString().toLowerCase(Locale.US);
            if (n.contains("retroarch") || n.contains("my boy") || n.contains("pizza") || n.contains("emulator") || n.contains("gba") || n.contains("snes")) apps.add(a);
        }
        if (apps.isEmpty()) { toast("Chưa tìm thấy giả lập. Hãy cài giả lập tương thích trước."); return; }
        String[] names = new String[apps.size()];
        for (int i=0;i<apps.size();i++) names[i]=pm.getApplicationLabel(apps.get(i)).toString();
        new AlertDialog.Builder(this).setTitle("Giả lập cho " + system).setItems(names, (d,w) -> launch(apps.get(w).packageName)).setNegativeButton("Đóng", null).show();
    }

    private void buildApps() {
        ScrollView scroll = new ScrollView(this);
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(5);
        grid.setPadding(dp(2), dp(8), dp(2), dp(8));
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(0);
        Collections.sort(installed, (a,b) -> pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
        int count = 0;
        for (ApplicationInfo info : installed) {
            if (pm.getLaunchIntentForPackage(info.packageName) == null || info.packageName.equals(getPackageName())) continue;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(2), dp(6), dp(2), dp(6));
            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(info)); } catch (Exception ignored) {}
            cell.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));
            TextView name = text(pm.getApplicationLabel(info).toString(), 10, Color.WHITE, false);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            cell.addView(name, new LinearLayout.LayoutParams(-1, dp(34)));
            cell.setOnClickListener(v -> launch(info.packageName));
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = 0; gp.height = dp(88); gp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            grid.addView(cell, gp);
            count++;
        }
        if (count == 0) root.addView(text("Chưa có ứng dụng để hiển thị.", 14, Color.LTGRAY, false));
        TextView footer = text("Chạm biểu tượng để mở ứng dụng", 11, Color.LTGRAY, false);
        root.addView(footer);
    }

    private void openAppsOrSettings() {
        try { startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)); }
        catch (Exception e) { toast("Không mở được cài đặt ứng dụng."); }
    }
    private void launch(String pkg) {
        try { Intent i = getPackageManager().getLaunchIntentForPackage(pkg); if (i != null) startActivity(i); }
        catch (Exception e) { toast("Không mở được ứng dụng."); }
    }
    private Button button(String s) {
        Button b = new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setBackgroundColor(pink); return b;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
