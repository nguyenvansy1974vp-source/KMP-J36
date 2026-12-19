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
        {"NINTENDO", "NES / Famicom", "SNES / Super Famicom", "Nintendo 64", "Nintendo DS", "Nintendo 3DS", "GameCube", "Wii", "Game Boy", "Game Boy Color", "Game Boy Advance", "Pokémon Mini", "Virtual Boy"},
        {"SEGA", "Sega Master System", "Genesis / Mega Drive", "Dreamcast"},
        {"SONY", "PlayStation 1", "PlayStation 2", "PSP"},
        {"ARCADE / NEO GEO", "CPS1", "CPS2", "CPS3", "Neo Geo MVS / AES", "Neo Geo CD", "Neo Geo Pocket Color", "MAME", "FBNeo"},
        {"ATARI", "Atari 2600", "Atari 7800", "Atari Jaguar"},
        {"COMPUTER / OTHER", "3DO", "Commodore Amiga", "FM Towns Marty", "GamePark GP32", "J2ME", "MSX", "MSX2", "MS-DOS", "MUGEN", "OpenBOR", "Ouya", "NEC PC-9801", "NEC PC-FX", "Philips CD-i", "Nokia N-Gage"},
        {"NEC / PC ENGINE", "PC Engine / TurboGrafx-16", "TurboGrafx CD"}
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
        root.addView(text("Danh mục hệ máy được mở rộng theo ROMsFun. Chỉ những hệ có lõi được đóng gói và kiểm thử mới chạy được; các hệ còn lại đang nằm trong kế hoạch tích hợp.", 13));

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
                    if ("NES / Famicom".equals(system)) status = "NES dùng lõi FCEUmm trong bản thử nghiệm.";
                    if ("SNES / Super Famicom".equals(system)) status = "SNES dùng lõi Snes9x trong bản thử nghiệm.";
                    if ("PlayStation 1".equals(system)) status = "PlayStation 1 dùng lõi PCSX-ReARMed trong bản thử nghiệm. Cần tệp game dạng .cue/.bin và BIOS hợp pháp nếu game yêu cầu.";
                    if ("Game Boy".equals(system) || "Game Boy Color".equals(system) || "Game Boy Advance".equals(system))
                        status = system + " dùng lõi mGBA trong bản thử nghiệm.";
                    if ("Sega Master System".equals(system) || "Genesis / Mega Drive".equals(system))
                        status = system + " dùng lõi Genesis Plus GX trong bản thử nghiệm.";
                    if ("PC Engine / TurboGrafx-16".equals(system))
                        status = "PC Engine dùng lõi Beetle PCE Fast trong bản thử nghiệm.";
                    if ("CPS1".equals(system) || "CPS2".equals(system) || "CPS3".equals(system) || "Neo Geo MVS / AES".equals(system) || "MAME".equals(system) || "FBNeo".equals(system))
                        status = system + " sử dụng lõi FinalBurn Neo (FBNeo) trong bản thử nghiệm. Khả năng tương thích tùy bộ ROM.";
                    new AlertDialog.Builder(this).setTitle(system)
                        .setMessage(status + "\n\nChọn tệp game nếu muốn thử.")
                        .setPositiveButton("Chọn tệp", (dialog, which) -> pickRom())
                        .setNegativeButton("Đóng", null).show();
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
        try { startActivityForResult(intent, PICK_ROM); }
        catch (Exception e) { Toast.makeText(this, "Không mở được trình chọn tệp.", Toast.LENGTH_LONG).show(); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_ROM || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        String coreName = null;
        if ("NES / Famicom".equals(selectedSystem)) coreName = "libfceumm_libretro.so";
        if ("SNES / Super Famicom".equals(selectedSystem)) coreName = "libsnes9x_libretro.so";
        if ("PlayStation 1".equals(selectedSystem)) coreName = "libpcsx_rearmed_libretro.so";
        if ("Game Boy".equals(selectedSystem) || "Game Boy Color".equals(selectedSystem) || "Game Boy Advance".equals(selectedSystem))
            coreName = "libmgba_libretro.so";
        if ("Sega Master System".equals(selectedSystem) || "Genesis / Mega Drive".equals(selectedSystem))
            coreName = "libgenesis_plus_gx_libretro.so";
        if ("PC Engine / TurboGrafx-16".equals(selectedSystem))
            coreName = "libmednafen_pce_fast_libretro.so";
        if ("CPS1".equals(selectedSystem) || "CPS2".equals(selectedSystem) || "CPS3".equals(selectedSystem) || "Neo Geo MVS / AES".equals(selectedSystem) || "MAME".equals(selectedSystem) || "FBNeo".equals(selectedSystem))
            coreName = "libfbneo_libretro.so";
        if (coreName != null) {
            java.io.File core = new java.io.File(getApplicationInfo().nativeLibraryDir, coreName);
            if (!core.exists()) {
                new AlertDialog.Builder(this).setTitle("Chưa có lõi trong APK")
                    .setMessage("Bản APK này chưa đóng gói lõi cho " + selectedSystem + ".")
                    .setPositiveButton("Đóng", null).show();
                return;
            }
            Intent play = new Intent(this, EmulationActivity.class);
            play.setData(uri);
            play.putExtra("system", selectedSystem);
            play.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(play);
            return;
        }
        new AlertDialog.Builder(this).setTitle("Chưa tích hợp lõi")
            .setMessage("Hệ này hiện mới có trong danh mục, chưa thể chạy game bên trong ứng dụng.")
            .setPositiveButton("Đóng", null).show();
    }
}
