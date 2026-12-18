#!/usr/bin/env bash
# Replace the obsolete libretro-super GCC 4.8 recipe with mGBA's CMake Android/NDK build.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TARGET="$ROOT/scripts/build-libretro-super-cores.sh"
cat > "$TARGET" <<'BUILDER'
#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="$ROOT/.native-build"
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-${ANDROID_NDK:-}}}"
CMAKE="${CMAKE:-cmake}"

if [[ -z "$NDK" || ! -f "$NDK/build/cmake/android.toolchain.cmake" ]]; then
  echo "Android NDK CMake toolchain not found: $NDK" >&2
  exit 2
fi
command -v "$CMAKE" >/dev/null 2>&1 || { echo "CMake not found" >&2; exit 2; }
if (($#)); then CORES=("$@"); else CORES=(mgba); fi
if [[ "${#CORES[@]}" -ne 1 || "${CORES[0]}" != "mgba" ]]; then
  echo "This build currently supports only the selected mGBA core." >&2
  exit 2
fi

# The upstream Android recipe filename is retained as a compatibility marker;
# its legacy GCC 4.8 implementation is intentionally NOT executed.
ANDROID_RECIPE="libretro-build-android-armeabi_v7a.sh"
echo "Using modern Android NDK CMake path; legacy $ANDROID_RECIPE is not invoked."

bash "$ROOT/scripts/libretro-build-android-armeabi_v7a.sh" "$WORK"
BUILDER
chmod +x "$TARGET"

cat > "$ROOT/scripts/libretro-build-android-armeabi_v7a.sh" <<'ANDROID_BUILD'
#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="${1:-$ROOT/.native-build}"
SRC="$WORK/mgba"
BUILD="$WORK/mgba-android-armv7"
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-${ANDROID_NDK:-}}}"
CMAKE="${CMAKE:-cmake}"

if [[ -z "$NDK" || ! -f "$NDK/build/cmake/android.toolchain.cmake" ]]; then
  echo "Android NDK CMake toolchain not found: $NDK" >&2
  exit 2
fi
if [[ ! -d "$SRC/.git" ]]; then
  git clone --depth 1 https://github.com/mgba-emu/mgba.git "$SRC"
else
  git -C "$SRC" pull --ff-only
fi

"$CMAKE" -S "$SRC" -B "$BUILD" \
  -DCMAKE_TOOLCHAIN_FILE="$NDK/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=armeabi-v7a \
  -DANDROID_PLATFORM=android-22 \
  -DANDROID_STL=c++_static \
  -DCMAKE_BUILD_TYPE=Release \
  -DLIBMGBA_ONLY=ON \
  -DBUILD_LIBRETRO=ON \
  -DBUILD_QT=OFF -DBUILD_SDL=OFF \
  -DBUILD_SHARED=OFF -DBUILD_STATIC=ON \
  -DUSE_ZLIB=OFF -DUSE_MINIZIP=OFF -DUSE_PNG=OFF \
  -DUSE_LIBZIP=OFF -DUSE_SQLITE3=OFF -DUSE_LUA=OFF \
  -DUSE_JSON_C=OFF -DUSE_FREETYPE=OFF -DUSE_LZMA=OFF \
  -DUSE_FFMPEG=OFF -DUSE_DISCORD_RPC=OFF -DENABLE_SCRIPTING=OFF \
  -DDISABLE_DEPS=ON

"$CMAKE" --build "$BUILD" --target mgba_libretro --parallel 2
SO="$(find "$BUILD" -type f -name 'mgba_libretro.so' -print -quit)"
if [[ -z "$SO" || ! -s "$SO" ]]; then
  echo "CMake completed but mgba_libretro.so was not produced." >&2
  find "$BUILD" -type f -name '*.so' -print >&2 || true
  exit 3
fi

OUT="$ROOT/app/src/main/jniLibs/armeabi-v7a"
mkdir -p "$OUT"
install -m 0644 "$SO" "$OUT/libmgba_libretro.so"
if [[ -x "$ROOT/scripts/check-core-abi.sh" ]]; then
  bash "$ROOT/scripts/check-core-abi.sh" "$OUT/libmgba_libretro.so"
else
  file "$OUT/libmgba_libretro.so"
  readelf -h "$OUT/libmgba_libretro.so" | grep -E 'Class:|Machine:'
fi
echo "mGBA Android ARMv7 core built and staged."
ANDROID_BUILD
chmod +x "$ROOT/scripts/libretro-build-android-armeabi_v7a.sh"
echo "Installed the modern CMake/NDK mGBA ARMv7 builder."
