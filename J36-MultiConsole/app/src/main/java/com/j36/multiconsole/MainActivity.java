package com.j36.multiconsole;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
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

        TextView subtitle = text("Chọn hệ máy, sau đó chọn ROM để mở bằng trình giả lập tương thích đã cài.", 13);
        root.addView(subtitle);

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
                    CoreCatalog.SystemInfo info = CoreCatalog.get(system);
                    String candidate = info == null ? "Chưa xác định" : info.candidate;
                    new AlertDialog.Builder(this)
                        .setTitle(system)
                        .setMessage("Lõi dự kiến: " + candidate
                            + "\\nTrạng thái: Chưa tích hợp lõi vào ứng dụng."
                            + "\\n\\nBạn vẫn có thể chọn tệp để mở bằng một trình giả lập tương thích đã cài.")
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

        TextView footer = text("Bản khởi đầu • Android 5.1+ • Tay cầm J36", 11);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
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
        Intent open = new Intent(Intent.ACTION_VIEW);
        open.setDataAndType(uri, "*/*");
        open.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (getPackageManager().queryIntentActivities(open, 0).isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("Chưa tìm thấy trình giả lập")
                .setMessage("Không có ứng dụng nào nhận được tệp này. J36 MultiConsole hiện chưa tích hợp lõi giả lập bên trong; hãy cài một trình giả lập tương thích rồi thử lại.")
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
