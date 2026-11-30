#!/bin/bash
set -e
ROOT=/tmp/tardud-app
SDK=/tmp/toolchain/sdk
BT=$SDK/build-tools/34.0.0
JAR=$SDK/platforms/android-34/android.jar
JH=/tmp/toolchain/jdk-17.0.21.1+2
export PATH=$JH/bin:$PATH

rm -rf $ROOT/build
mkdir -p $ROOT/build/gen $ROOT/build/classes $ROOT/build/dex

echo "== aapt2 compile"
$BT/aapt2 compile --dir $ROOT/res -o $ROOT/build/res.zip

echo "== aapt2 link"
$BT/aapt2 link -o $ROOT/build/base.apk -I $JAR \
  --manifest $ROOT/AndroidManifest.xml -R $ROOT/build/res.zip \
  --java $ROOT/build/gen --min-sdk-version 21 --target-sdk-version 34 \
  -A $ROOT/assets --auto-add-overlay

echo "== javac"
SRC="$ROOT/src/com/tardud/tv/Data.java $ROOT/src/com/tardud/tv/Nav.java $ROOT/src/com/tardud/tv/Renderer.java $ROOT/src/com/tardud/tv/Ui.java $ROOT/src/com/tardud/tv/AndroidRenderer.java $ROOT/src/com/tardud/tv/MainActivity.java"
javac -encoding UTF-8 -source 8 -target 8 -nowarn -bootclasspath $JAR \
  -d $ROOT/build/classes $(find $ROOT/build/gen -name '*.java') $SRC 2>&1 | grep -v 'bootstrap class path\|source value 8\|target value 8\|deprecat' || true

echo "== jar + d8"
(cd $ROOT/build/classes && jar cf ../classes.jar .)
$BT/d8 --min-api 21 --lib $JAR --output $ROOT/build/dex $ROOT/build/classes.jar

echo "== package"
cd $ROOT/build
cp base.apk unsigned.apk
(cd dex && zip -q ../unsigned.apk classes.dex)
$BT/zipalign -f -p 4 unsigned.apk aligned.apk
$BT/apksigner sign --ks $ROOT/release.jks --ks-pass pass:tardud2026 --key-pass pass:tardud2026 \
  --out $ROOT/build/tardud-tv.apk aligned.apk
$BT/apksigner verify --print-certs tardud-tv.apk | head -5
ls -l $ROOT/build/tardud-tv.apk
