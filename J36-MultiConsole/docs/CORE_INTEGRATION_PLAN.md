# Emulator core integration plan

This project is a frontend scaffold. A system is **not playable** until a compatible, legally distributable emulator core is built for the device ABI and wired to the frontend.

## Target device constraints
- Minimum Android API: 22 (Android 5.1).
- Initial native ABI target: armeabi-v7a. Confirm the actual J36 CPU/ABI before shipping binaries.
- No BIOS, firmware, copyrighted game ROMs, or proprietary emulator APKs are bundled.
- Each core must pass its own license review, build, launch, input, audio, save-state and real-device tests.

## Planned system-to-core mapping

| Systems | Candidate open-source core family | Status |
|---|---|---|
| NES / Famicom | FCEUmm or Nestopia | Planned |
| SNES | Snes9x | Planned |
| Master System / Genesis | Genesis Plus GX | Planned |
| PC Engine | Beetle PCE Fast | Planned |
| CPS1 / CPS2 / CPS3 | FBNeo | Planned |
| Neo Geo | FBNeo | Planned; BIOS must be user-provided where required |
| Arcade | FBNeo; MAME only for compatible ROM sets | Planned |
| PS1 | PCSX ReARMed | Planned |
| N64 | Mupen64Plus-Next | Experimental |
| Dreamcast | Flycast | Experimental |
| GB / GBC / GBA | Gambatte / mGBA | Planned |
| Nintendo DS | melonDS | Experimental |
| PSP | PPSSPP standalone integration or a compatible core | Experimental |
| PS2 / GameCube / 3DS | No commitment for this low-cost Android 5.1 target | Not planned for initial release |

## Integration gates
1. Pin upstream source revisions and record each core's license.
2. Build native shared libraries for armeabi-v7a with an NDK toolchain compatible with API 22.
3. Add a JNI/libretro bridge and lifecycle management; do not load arbitrary downloaded libraries.
4. Implement video, audio, input mapping, save paths and pause/resume.
5. Test a legally obtained homebrew ROM for each system on actual J36 hardware.
6. Mark a system supported only after the above tests pass.

## Current release status
No emulator core binary or JNI runtime is included yet. The launcher currently selects a system and hands a chosen file to an installed compatible app. The table above is a plan, not a claim of working emulation.
