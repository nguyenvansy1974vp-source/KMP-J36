# J36 MultiConsole

Standalone Android launcher project for J36 handheld devices (minimum Android 5.1 / API 22).

## Current starter features
- Landscape launcher UI grouped by console family.
- System selection and Android Storage Access Framework ROM picker.
- Hands off a selected ROM to an installed compatible emulator using Android's share/open chooser.

## Important status
This is the first frontend scaffold, **not a bundled multi-system emulator yet**. It does not include emulator cores, BIOS files, game ROMs, or proprietary emulator code. A compatible emulator/core must be installed separately. PS2, GameCube and 3DS performance cannot be promised on entry-level hardware.

## Build
Open this directory in Android Studio or use Gradle 8.2 with JDK 17:
`gradle assembleDebug`

Output:
`app/build/outputs/apk/debug/app-debug.apk`

## Next engineering stages
1. Test the ROM handoff with real J36 hardware and the selected emulator apps.
2. Add persistent game library, metadata, favorites and recent games.
3. Integrate legally distributable open-source cores after license and ABI checks (armeabi-v7a first).
4. Validate each system individually; unsupported systems remain marked experimental.
