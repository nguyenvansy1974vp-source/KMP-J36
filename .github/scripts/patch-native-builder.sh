#!/usr/bin/env bash
# Replace the stale Makefile.libretro Android path with libretro-super's JNI/ndk-build recipe.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
TARGET="$ROOT/scripts/build-libretro-super-cores.sh"
cat > "$TARGET" <<'BUILDER'
#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORK="$ROOT/.native-build"
SUPER="$WORK/libretro-super"
NDK="${ANDROID_NDK_HOME:-${ANDROID_NDK_ROOT:-${ANDROID_NDK:-}}}"

if [[ -z "$NDK" || ! -x "$NDK/ndk-build" ]]; then
  echo "Android NDK/ndk-build not found: $NDK" >&2
  exit 2
fi
command -v git >/dev/null 2>&1 || { echo "Missing git" >&2; exit 2; }

if (($#)); then CORES=("$@"); else CORES=(mgba); fi
for core in "${CORES[@]}"; do
  case "$core" in mgba|fceumm|snes9x) ;; *) echo "Unsupported core: $core" >&2; exit 2 ;; esac
done

mkdir -p "$WORK"
if [[ ! -d "$SUPER/.git" ]]; then
  git clone --depth 1 https://github.com/libretro/libretro-super.git "$SUPER"
else
  git -C "$SUPER" pull --ff-only
fi

# The upstream Android recipe lists mGBA under libretro-build/jni.
# The legacy Android make wrapper omitted that path and selected the wrong
# Makefile.libretro route; add the missing directory mapping locally.
if ! grep -Fq 'core = "mgba"' "$SUPER/libretro-build-android-mk.sh"; then
  sed -i '/if \[ \$core = "gambatte" \]/i\    if [ $core = "mgba" ]; then\n        path="libretro-build/jni"\n    fi' "$SUPER/libretro-build-android-mk.sh"
fi
# This build targets the J36's 32-bit ARM ABI only.
sed -i 's/^export TARGET_ABIS=.*/export TARGET_ABIS="armeabi-v7a"/' "$SUPER/libretro-config.sh"

export ANDROID_NDK_ROOT="$NDK"
export ANDROID_NDK_HOME="$NDK"
export ANDROID_NDK="$NDK"
export PATH="$NDK:$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH"

(
  cd "$SUPER"
  ./libretro-fetch.sh --shallow "${CORES[@]}"
  bash ./libretro-build-android-mk.sh "${CORES[@]}"
)

OUT="$ROOT/app/src/main/jniLibs/armeabi-v7a"
mkdir -p "$OUT"
for core in "${CORES[@]}"; do
  SRC="$SUPER/dist/android/armeabi-v7a/${core}_libretro_android.so"
  case "$core" in
    mgba) DEST="$OUT/libmgba_libretro.so" ;;
    fceumm) DEST="$OUT/libfceumm_libretro.so" ;;
    snes9x) DEST="$OUT/libsnes9x_libretro.so" ;;
  esac
  [[ -s "$SRC" ]] || { echo "Upstream Android JNI build did not produce: $SRC" >&2; exit 3; }
  install -m 0644 "$SRC" "$DEST"
  bash "$ROOT/scripts/check-core-abi.sh" "$DEST"
done
echo "Built and staged selected Libretro cores for armeabi-v7a: ${CORES[*]}"
BUILDER
chmod +x "$TARGET"
echo "Applied Android JNI build recipe patch to $TARGET"
