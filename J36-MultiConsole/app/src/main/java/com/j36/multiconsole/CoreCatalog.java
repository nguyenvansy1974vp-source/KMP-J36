package com.j36.multiconsole;

import java.util.HashMap;
import java.util.Map;

/**
 * Central catalog for system metadata.
 * "planned" does not mean an emulator core is bundled or playable.
 */
public final class CoreCatalog {
    public static final class SystemInfo {
        public final String name;
        public final String extensions;
        public final String candidate;
        public final String status;

        SystemInfo(String name, String extensions, String candidate, String status) {
            this.name = name;
            this.extensions = extensions;
            this.candidate = candidate;
            this.status = status;
        }
    }

    private static final Map<String, SystemInfo> ITEMS = new HashMap<>();

    static {
        add("NES / Famicom", "nes,unf,unif", "FCEUmm / Nestopia");
        add("SNES / Super Famicom", "smc,sfc,fig,swc", "Snes9x");
        add("Sega Master System", "sms,gg", "Genesis Plus GX");
        add("Genesis / Mega Drive", "md,gen,bin", "Genesis Plus GX");
        add("PC Engine / TurboGrafx-16", "pce,sgx,ccd", "Beetle PCE Fast");
        add("CPS1", "zip", "FBNeo");
        add("CPS2", "zip", "FBNeo");
        add("CPS3", "zip", "FBNeo");
        add("Neo Geo MVS / AES", "zip", "FBNeo (BIOS may be required)");
        add("MAME", "zip", "MAME (ROM-set version must match)");
        add("FBNeo", "zip", "FBNeo");
        add("PlayStation 1", "cue,bin,iso,img,chd,pbp", "PCSX ReARMed");
        add("Nintendo 64", "z64,n64,v64", "Mupen64Plus-Next");
        add("Dreamcast", "cdi,gdi,chd", "Flycast");
        add("PlayStation 2", "iso,chd,cso", "Not targeted for initial Android 5.1 release");
        add("GameCube", "iso,gcm", "Not targeted for initial Android 5.1 release");
        add("Game Boy", "gb", "Gambatte");
        add("Game Boy Color", "gbc", "Gambatte");
        add("Game Boy Advance", "gba", "mGBA");
        add("Nintendo DS", "nds", "melonDS");
        add("Nintendo 3DS", "3ds,cia", "Not targeted for initial Android 5.1 release");
        add("PSP", "iso,cso,pbp", "PPSSPP integration (separate evaluation)");
    }

    private static void add(String name, String extensions, String candidate) {
        ITEMS.put(name, new SystemInfo(name, extensions, candidate, "Chưa tích hợp lõi"));
    }

    public static SystemInfo get(String name) {
        return ITEMS.get(name);
    }

    private CoreCatalog() { }
}
