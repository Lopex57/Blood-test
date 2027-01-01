#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to the Android NDK directory}"
ndk="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt"
case "$(uname -s)" in
  Linux) ndk="$ndk/linux-x86_64" ;;
  Darwin) ndk="$ndk/darwin-x86_64" ;;
  *) echo 'Use Linux or macOS' >&2; exit 1 ;;
esac
case "${1:-android}" in
  android)
    dest="$PWD/build/jniLibs/arm64-v8a"
    cc="$ndk/bin/aarch64-linux-android28-clang"
    set -- --target android-arm64 ;;
  host)
    dest="$PWD/build/host"
    cc=clang
    set -- ;;
  *) echo 'Use android or host' >&2; exit 1 ;;
esac
out="$PWD/build/$(basename "$dest")-obj"
mkdir -p "$dest" "$out"
(cd core && blood build tylo --release --emit staticlib --emit-header "$out/tylo.h" -o "$out/libtylo.a" "$@")
# Only jni.h is taken from the NDK on the Linux test host.
cp "$ndk/sysroot/usr/include/jni.h" "$out/"
"$cc" -std=c11 -O2 -fPIC -shared -Wall -Werror -I"$out" bridge.c "$out/libtylo.a" \
    -Wl,-soname,libtylo.so -Wl,-z,defs,-z,max-page-size=16384,--gc-sections,--version-script=exports.map \
    -lm -ldl -pthread -o "$dest/libtylo.so"
