#!/bin/sh
set -eu
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$out" app/src/main/java/br/dita/Typing.java app/src/main/java/br/dita/Appearance.java app/src/main/java/br/dita/StickerRules.java app/src/main/java/br/dita/TouchSpeed.java app/src/main/java/br/dita/EmojiCatalog.java app/src/main/java/br/dita/StickerCrop.java app/src/main/java/br/dita/Precision.java app/src/main/java/br/dita/Lexicon.java app/src/main/java/br/dita/NextWords.java app/src/main/java/br/dita/ShiftState.java app/src/main/java/br/dita/BloodCore.java tests/BuildConfig.java tests/Parity.java tests/Checks.java tests/Icons.java
java -ea -cp "$out" br.dita.Checks
if [ "${1:-}" = "--blood" ]; then
 (cd blood/core && blood check && blood test && blood lint)
 sh blood/build.sh host
 java -ea -Xcheck:jni -Dtylo.blood=true -Djava.library.path=blood/build/host -cp "$out" br.dita.Checks
 java -ea -cp "$out" br.dita.Parity "$out/reference"
 java -ea -Xcheck:jni -Dtylo.blood=true -Djava.library.path=blood/build/host -cp "$out" br.dita.Parity "$out/native"
 cmp "$out/reference" "$out/native"
 echo 'Java e Blood equivalentes nas amostras de digitação e vibração'
fi
java -ea -cp "$out" br.dita.Icons
src=app/src/main/java/br/dita
if grep -nE 'showInputMethodPicker|switchToNextInputMethod|switchToPreviousInputMethod|Trocar teclado|"Trocar"' "$src/Keyboard.java" "$src/ImeBar.java" "$src/MediaView.java"; then
 echo "O seletor de teclado deve ficar no app de configurações" >&2
 exit 1
fi
grep -q 'showInputMethodPicker' "$src/Setup.java"
# Exercise the actual caption-bar request with a recording window controller.
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out" "$src/ImeBar.java" tests/navigation/*.java
java -ea -cp "$out" br.dita.BarCheck
