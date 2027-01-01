#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
sh blood/build.sh android
bin="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin"
out=blood/build/arm64-v8a-obj
"$bin/aarch64-linux-android28-clang" -std=c11 -O2 -static -I"$out" tests/arm64.c "$out/libtylo.a" -lm -ldl -o "$out/smoke"
qemu-aarch64 "$out/smoke"
