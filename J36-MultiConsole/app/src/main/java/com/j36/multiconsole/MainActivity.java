package com.j36.multiconsole;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_ROM = 36;
    private String selectedSystem = "NES / Famicom";

    private final String[][] systems = {
        {"8-BIT", "NES / Famicom"},
        {"16-BIT", "SNES / Super Famicom", "Sega Master System", "Genesis / Mega Drive", "PC Engine / TurboGrafx-16"},
        {"ARCADE", "CPS1", "CPS2", "CPS3", "Neo Geo MVS / AES", "MAME", "FBNeo"},
        {"CONSOLE", "PlayStation 1", "Nintendo 64", "Dreamcast", "PlayStation 2", "GameCube"},
        {"HANDHELD", "Game Boy", "Game Boy Color", "Game Boy Advance", "Nintendo DS", "Nintendo 3DS", "PSP"}
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        showHome();
    }

    private int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(0xFFEAF4FF);
        v.setPadding(dp(12), dp(8), dp(12), dp(8));
        return v;
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(12));
        root.setBackgroundColor(0xFF101827);

        TextView title = text("J36 MULTICONSOLE", 25);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setTextColor(0xFF4DD7F5);
        root.addView(title);
        root.addView(text("NES đang được tích hợp thử nghiệm. Các hệ khác hiện mới là danh mục.", 13));

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        for (String[] group : systems) {
            TextView heading = text(group[0], 12);
            heading.setTextColor(0xFF4DD7F5);
            list.addView(heading);
            for (int i = 1; i < group.length; i++) {
                final String system = group[i];
                Button button = new Button(this);
                button.setText(system);
                button.setAllCaps(false);
                button.setTextColor(0xFFEAF4FF);
                button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF243449));
                button.setOnClickListener(v -> {
                    selectedSystem = system;
                    String status = "Hệ này chưa có lõi chạy bên trong ứng dụng.";
                    if ("NES / Famicom".equals(system)) {
                        status = "NES đang được tích hợp thử nghiệm bằng LibretroDroid + FCEUmm. Cần bản build có lõi NES mới chơi được.";
                    }
                    new AlertDialog.Builder(this)
                        .setTitle(system)
                        .setMessage(status + "\n\nBạn có thể chọn tệp game để thử.")
                        .setPositiveButton("Chọn tệp", (dialog, which) -> pickRom())
                        .setNegativeButton("Đóng", null)
                        .show();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(48));
                lp.bottomMargin = dp(5);
                list.addView(button, lp);
            }
        }
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(text("Bản thử nghiệm • Android 5.1+ • J36 Ultra", 11));
        setContentView(root);
    }

    private void pickRom() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, PICK_ROM);
        } catch (Exception e) {
            Toast.makeText(this, "Không mở được trình chọn tệp.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_ROM || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if ("NES / Famicom".equals(selectedSystem)) {
            java.io.File core = new java.io.File(getApplicationInfo().nativeLibraryDir, "libfceumm_libretro.so");
            if (!core.exists()) {
                new AlertDialog.Builder(this)
                    .setTitle("Chưa có lõi NES trong APK")
                    .setMessage("Bản build hiện tại chưa đóng gói được FCEUmm. Chưa thể chạy game NES trong ứng dụng.")
                    .setPositiveButton("Đóng", null).show();
                return;
            }
            Intent play = new Intent(this, EmulationActivity.class);
            play.setData(uri);
            play.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(play);
            return;
        }

        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(uri, "*/*");
        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (getPackageManager().queryIntentActivities(open, 0).isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("Chưa có trình giả lập phù hợp")
                .setMessage("Hệ này chưa được tích hợp lõi bên trong J36 MultiConsole.")
                .setPositiveButton("Đóng", null).show();
            return;
        }
        try {
            startActivity(Intent.createChooser(open, "Mở game " + selectedSystem + " bằng"));
        } catch (Exception e) {
            Toast.makeText(this, "Không thể mở tệp bằng ứng dụng khác.", Toast.LENGTH_LONG).show();
        }
    }
}
