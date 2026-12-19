# KMP J36 — Multi-system emulator integration plan

## Goal
Integrate one unified multi-system game library into the existing KMP J36 Android app. This is not a separate launcher APK. Keep the existing project files and .gitignore intact.

## Device baseline
- Target baseline: Android 5.1 (API 22), ARMv7.
- The exact J36 CPU, RAM, GPU, Android ABI list, and available storage must be measured on-device before promising performance.
- Prefer 32-bit ARMv7-compatible native cores and conservative graphics settings.

## Unified frontend
Use the existing KMP J36 application shell and a single game library:
- Systems/categories screen and per-system game lists.
- ROM folder selection and scan; manual import.
- Search, favorites, recently played, and per-game metadata.
- Per-system core/runner selection where more than one compatible core exists.
- Controller mapping for D-pad, X/Y/A/B, L1/L2/R1/R2, Start/Select.
- Save states, in-game saves, resume, and per-game configuration when supported by the selected core.
- Backup/restore of app configuration and user-created save data.
- Clearly report missing BIOS, unsupported ROM, or unavailable core; do not silently fail.

## Requested systems and compatibility tiers

### Initial target — validate first on Android 5.1 ARMv7
- NES / Famicom
- SNES / Super Famicom
- Sega Master System
- Sega Genesis / Mega Drive
- PC Engine / TurboGrafx-16
- Game Boy / Game Boy Color
- Game Boy Advance
- PlayStation 1
- Arcade: CPS1, CPS2, CPS3, Neo Geo, and selected MAME / FBNeo sets

### Experimental — enable only after real-device tests
- Nintendo 64
- Dreamcast
- Nintendo DS
- PSP

### Not part of the promised J36 baseline
- Nintendo 3DS
- PlayStation 2
- Nintendo GameCube

These systems generally demand substantially more CPU/GPU capability and/or compatible emulator builds than a low-cost Android 5.1 ARMv7 device can be assumed to provide. Revisit only if the exact device hardware and a compatible build are verified.

## Emulator/core strategy
- Prefer maintained, open-source, ARMv7-compatible Libretro cores where licensing and build compatibility permit.
- Keep mGBA as the currently selected/default core already established in the project; it is not a universal core for every system.
- Select a suitable core per system (for example, NES, SNES, Genesis, PC Engine, PS1, and arcade each need their own compatible implementation).
- Do not bundle proprietary paid apps or their binaries. Do not copy proprietary source, branding, artwork, or assets.
- Arcade compatibility depends on the exact ROM set/version and required BIOS files; list these requirements in the UI rather than claiming every arcade ROM works.

## Delivery and test gates
1. Inspect the current KMP J36 source tree and preserve existing behavior.
2. Integrate the system registry and unified library UI.
3. Add one core/runner at a time, beginning with the most practical 8/16-bit systems.
4. Build ARMv7 debug APK in GitHub Actions.
5. Test install, launch, input mapping, save/load, and representative legally obtained homebrew/test ROMs on actual J36 hardware.
6. Mark each system Supported, Experimental, or Unsupported based on recorded tests.

## Important
This document is an integration plan, not evidence that all systems are implemented or tested. No compatibility claim should be upgraded without a successful build and device test.
