package com.bmwgaming.emulatorhub;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private GridLayout grid;
    private TextView status;
    private final String[][] apps = {
        {"RetroArch", "retroarch"},
        {"Lemuroid", "lemuroid"},
        {"My Boy!", "my boy"},
        {"John GBA Lite", "john gba"},
        {"Nostalgia.GBA", "nostalgia gba"},
        {"Nostalgia.NES", "nostalgia nes"},
        {"John NES", "john nes"},
        {"Snes9x EX+", "snes9x"},
        {"ePSXe", "epsxe"},
        {"PPSSPP", "ppsspp"},
        {"DraStic DS Emulator", "drastic"},
        {"MAME4droid (0.139u1)", "mame4droid"},
        {"FBA4droid", "fba4droid"},
        {"Console Launcher", "console launcher"}
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(8));
        root.setBackgroundColor(Color.rgb(2, 8, 23));

        TextView title = new TextView(this);
        title.setText("BMW GAMING  |  ULTIMATE EMULATOR HUB");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView subtitle = new TextView(this);
        subtitle.setText("RETRO GAME LAUNCHER");
        subtitle.setTextColor(Color.rgb(0, 170, 255));
        subtitle.setTextSize(11);
        subtitle.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, dp(22)));

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(11);
        root.addView(status, new LinearLayout.LayoutParams(-1, dp(24)));

        ScrollView scroll = new ScrollView(this);
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(true);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = new TextView(this);
        footer.setText("TRANG CHỦ     •     GIẢ LẬP     •     THƯ VIỆN     •     CÀI ĐẶT");
        footer.setTextColor(Color.rgb(0, 170, 255));
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, new LinearLayout.LayoutParams(-1, dp(28)));

        setContentView(root);
        populate();
    }

    private void populate() {
        grid.removeAllViews();
        int installed = 0;
        for (final String[] item : apps) {
            final ResolveInfo found = findApp(item[1]);
            if (found != null) installed++;
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setGravity(Gravity.CENTER);
            tile.setPadding(dp(4), dp(5), dp(4), dp(5));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.rgb(5, 19, 43));
            bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1), found == null ? Color.rgb(55, 75, 105) : Color.rgb(0, 150, 255));
            tile.setBackgroundDrawable(bg);

            TextView icon = new TextView(this);
            icon.setText(symbol(item[0]));
            icon.setTextSize(23);
            icon.setGravity(Gravity.CENTER);
            icon.setTextColor(found == null ? Color.GRAY : Color.rgb(0, 190, 255));
            tile.addView(icon, new LinearLayout.LayoutParams(-1, dp(38)));

            TextView name = new TextView(this);
            name.setText(item[0]);
            name.setTextColor(Color.WHITE);
            name.setTextSize(10);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setGravity(Gravity.CENTER);
            tile.addView(name, new LinearLayout.LayoutParams(-1, dp(30)));

            TextView state = new TextView(this);
            state.setText(found == null ? "Chưa cài" : "Đã cài • Mở");
            state.setTextColor(found == null ? Color.LTGRAY : Color.rgb(0, 220, 150));
            state.setTextSize(9);
            state.setGravity(Gravity.CENTER);
            tile.addView(state, new LinearLayout.LayoutParams(-1, dp(20)));

            if (found != null) {
                final String pkg = found.activityInfo.packageName;
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
                        if (launch != null) startActivity(launch);
                        else Toast.makeText(MainActivity.this, "Không mở được ứng dụng này", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                tile.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Toast.makeText(MainActivity.this,
                            item[0] + " chưa được cài trên thiết bị.", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = 0;
            lp.height = dp(104);
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            grid.addView(tile, lp);
        }
        status.setText("14 mục giả lập/launcher  •  Đã phát hiện " + installed + " ứng dụng");
    }

    private ResolveInfo findApp(String key) {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(intent, 0);
        String k = key.toLowerCase(Locale.US).replace(" ", "");
        for (ResolveInfo ri : list) {
            String label = ri.loadLabel(pm).toString().toLowerCase(Locale.US).replace(" ", "");
            if (label.contains(k) || k.contains(label)) return ri;
        }
        return null;
    }

    private String symbol(String name) {
        if (name.contains("PS") || name.contains("ePS")) return "◉";
        if (name.contains("PPSSPP")) return "P";
        if (name.contains("NES") || name.contains("SNES")) return "▤";
        if (name.contains("MAME") || name.contains("FBA")) return "✚";
        if (name.contains("DS")) return "▣";
        if (name.contains("Boy") || name.contains("GBA")) return "▰";
        if (name.contains("Retro") || name.contains("Lemuroid")) return "◆";
        return "🎮";
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
