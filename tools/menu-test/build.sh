#!/usr/bin/env bash
# Run after gradlew clean build. For an isolated test game only.
set -eu
cd "$(dirname "$0")/../.."
d=.btw-dev
out=build/menu-test
mkdir -p "$out/classes"
javac --release 17 -proc:none -cp "build/classes/java/main:$d/client-named.jar:$d/lwjgl.jar:$d/loader.jar:$d/mixin.jar" -d "$out/classes" tools/menu-test/*.java
cp tools/menu-test/*.json "$out/classes/"
jar cf "$out/dev.jar" -C "$out/classes" .
java -cp "libs/*" tools/Remap.java "$out/dev.jar" "$out/clarity-menu-probe.jar" "$d/named.tiny" named intermediary "$d/client-named.jar" "$d/mixin.jar" "$d/loader.jar"
