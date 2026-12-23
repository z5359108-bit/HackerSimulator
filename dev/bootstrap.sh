#!/bin/bash
# CyberReign - sandbox sifirlamasi sonrasi tam derleme ortami kurulumu.
# Kullanim: bash dev/bootstrap.sh
set -e
TOOLS=/workspace/tools
mkdir -p $TOOLS/dl
cd $TOOLS/dl

[ -d $TOOLS/jdk-17 ] || {
  echo "[1/5] JDK 17 indiriliyor..."
  curl -sL --max-time 500 -o jdk17.tar.gz "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse"
  tar xzf jdk17.tar.gz -C $TOOLS && mv $TOOLS/jdk-17* $TOOLS/jdk-17
}

[ -d $TOOLS/gradle-8.7 ] || {
  echo "[2/5] Gradle 8.7 indiriliyor..."
  curl -sL --max-time 500 -o gradle-8.7-bin.zip "https://services.gradle.org/distributions/gradle-8.7-bin.zip"
  python3 -c "import zipfile; zipfile.ZipFile('gradle-8.7-bin.zip').extractall('$TOOLS')"
}

[ -d $TOOLS/android-sdk/platforms/android-34 ] || {
  echo "[3/5] Android SDK paketleri indiriliyor..."
  curl -sL --max-time 300 -o cmdline-tools.zip "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
  curl -sL --max-time 300 -o platform-34.zip "https://dl.google.com/android/repository/platform-34-ext7_r03.zip"
  curl -sL --max-time 300 -o build-tools-34.zip "https://dl.google.com/android/repository/build-tools_r34-linux.zip"
  curl -sL --max-time 300 -o platform-tools.zip "https://dl.google.com/android/repository/platform-tools_r35.0.2-linux.zip"
  mkdir -p $TOOLS/android-sdk/cmdline-tools
  python3 -c "import zipfile; zipfile.ZipFile('cmdline-tools.zip').extractall('$TOOLS/android-sdk/cmdline-tools-tmp')"
  mv $TOOLS/android-sdk/cmdline-tools-tmp/cmdline-tools $TOOLS/android-sdk/cmdline-tools/latest
  rm -rf $TOOLS/android-sdk/cmdline-tools-tmp
  python3 -c "import zipfile; zipfile.ZipFile('platform-34.zip').extractall('$TOOLS/android-sdk/platforms')"
  python3 -c "import zipfile; zipfile.ZipFile('build-tools-34.zip').extractall('$TOOLS/android-sdk/build-tools')"
  python3 -c "import zipfile; zipfile.ZipFile('platform-tools.zip').extractall('$TOOLS/android-sdk')"
  mv $TOOLS/android-sdk/build-tools/android-14 $TOOLS/android-sdk/build-tools/34.0.0 2>/dev/null || true
  chmod -R +x $TOOLS/android-sdk/build-tools/34.0.0 $TOOLS/android-sdk/platform-tools $TOOLS/android-sdk/cmdline-tools/latest/bin
  mkdir -p $TOOLS/android-sdk/licenses
  echo -n "24333f8a63b6825ea9c5514f83c2829b004d1fee" > $TOOLS/android-sdk/licenses/android-sdk-license
  echo -n "84831b9409646a918e30573bab4c9c91346d8abd" > $TOOLS/android-sdk/licenses/android-sdk-preview-license
}

echo "[4/5] Proxy relay + truststore..."
cp "$(dirname "$0")/proxy-helpers/auth_proxy.py" $TOOLS/ 2>/dev/null || true
cp "$(dirname "$0")/proxy-helpers/proxy-env.sh" $TOOLS/ 2>/dev/null || true

echo "[5/5] Derleme testi..."
cd "$(dirname "$0")/.."
echo "sdk.dir=$TOOLS/android-sdk" > local.properties
source $TOOLS/proxy-env.sh
export GRADLE_OPTS="$S_JVM"
$TOOLS/gradle-8.7/bin/gradle --no-daemon assembleDebug
echo "TAMAM: app/build/outputs/apk/debug/app-debug.apk"
