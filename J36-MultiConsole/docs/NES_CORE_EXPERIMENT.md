# NES core integration — experimental

This branch adds an experimental CI pipeline for the open-source FCEUmm libretro core.

## What the pipeline does
1. Checks out the J36 MultiConsole source.
2. Fetches the upstream FCEUmm source from https://github.com/libretro/libretro-fceumm.
3. Sets up Android NDK r26d and attempts an Android core build.
4. Places the resulting shared library under app/src/main/jniLibs/armeabi-v7a.
5. Builds a debug APK and uploads the APK plus core as a GitHub Actions artifact.

## Important limitations
- This is a build experiment, not proof that the core builds successfully for this exact device.
- The current app does not yet create a LibretroDroid session or load the bundled core. Therefore this branch does not yet provide in-app NES gameplay.
- The J36 CPU ABI has not been verified. The initial pipeline targets armeabi-v7a only.
- A successful CI build still requires testing on the actual J36 device with a legally obtained homebrew/test ROM.
- FCEUmm is GPL-2.0. Preserve its license and source notices when distributing builds.
- No commercial ROMs or BIOS/firmware are included.

## Next engineering steps
1. Confirm the NDK build output and ABI.
2. Integrate a compatible libretro frontend/session API and load the core from the app's native library directory.
3. Add a rendering surface, audio lifecycle, controller mapping, save directory and pause/resume handling.
4. Run a homebrew test ROM on the J36 and record the result before marking NES as supported.
