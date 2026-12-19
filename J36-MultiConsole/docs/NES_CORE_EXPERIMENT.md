# NES core integration — preview branch

This branch now contains an initial in-app NES frontend path using LibretroDroid and the FCEUmm libretro core.

## What has been added
1. A GitHub Actions pipeline that fetches FCEUmm, attempts an Android native build, packages the core under `jniLibs/armeabi-v7a`, and builds a debug APK.
2. LibretroDroid 0.14.0 as the Android Libretro frontend dependency.
3. An internal `EmulationActivity` that copies the user-selected document into app-private storage and creates a LibretroDroid `GLRetroView`.
4. Hardware key and D-pad/left-stick event forwarding to the frontend.
5. The NES menu path now launches the internal player only when the packaged FCEUmm library is present. Other systems remain catalog-only/external-app handoff.

## Important: not yet verified
- No successful GitHub Actions run or APK artifact has been confirmed for this branch.
- The FCEUmm Makefile's Android ABI/output behavior still needs confirmation from CI logs.
- The J36 Ultra's actual CPU ABI and graphics-driver behavior have not been measured on-device.
- The NES player must be tested on the real J36 with a legally obtained homebrew/test ROM before NES can be marked supported.
- Save-state persistence, save-RAM backup/restore, controller mapping, pause/resume, and crash handling still need device testing and refinement.

## Licensing
- LibretroDroid is GPL-3.0: https://github.com/Swordfish90/LibretroDroid
- FCEUmm is GPL-2.0: https://github.com/libretro/libretro-fceumm
- Preserve upstream license texts and corresponding source/attribution obligations when distributing builds.
- No commercial game ROMs or proprietary BIOS/firmware are included. Users provide content they are legally entitled to use.

## Next verification steps
1. Obtain a completed Actions run and inspect the native build logs.
2. Confirm the produced shared object is actually ARMv7 and has the expected exported libretro entry points.
3. Confirm the APK contains both `liblibretrodroid.so` and `libfceumm_libretro.so` for the target ABI.
4. Install on the J36 and run a homebrew/test ROM.
5. Only after the above succeeds, mark NES as supported and proceed to the next system.
