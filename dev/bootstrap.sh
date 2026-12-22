#!/usr/bin/env bash
# CyberReign sandbox bootstrap: bastan tam derleme ortami kurar.
# Kullanim: source dev/bootstrap.sh && cd <repo> && gradle assembleDebug
set -euo pipefail

TOOLS=/workspace/tools
SDK=$TOOLS/android-sdk
mkdir -p "$TOOLS"
cd "$TOOLS"

# 1) JDK 17
if [ ! -d "$TOOLS"/jdk-17* ] 2>/dev/null || ! ls -d "$TOOLS"/jdk-17* >/dev/null 2>&1; then
  curl -sL -o jdk17.tar.gz "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse"
  tar xzf jdk17.tar.gz && rm jdk17.tar.gz
fi
export JAVA_HOME=$(ls -d "$TOOLS"/jdk-17* | head -1)

# 2) Android SDK (paketler elle; sdkmanager authenticated proxy'de calismiyor)
if [ ! -f "$SDK/build-tools/34.0.0/aapt2" ]; then
  mkdir -p "$SDK/cmdline-tools" "$SDK/licenses"
  curl -sL -o /tmp/cmdtools.zip "https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"
  unzip -q /tmp/cmdtools.zip -d /tmp/ct && mv /tmp/ct/cmdline-tools "$SDK/cmdline-tools/latest"
  curl -sL -o /tmp/pt.zip "https://dl.google.com/android/repository/platform-tools_r37.0.4-linux.zip"
  unzip -q /tmp/pt.zip -d "$SDK"
  curl -sL -o /tmp/bt.zip "https://dl.google.com/android/repository/build-tools_r34-linux.zip"
  unzip -q /tmp/bt.zip -d /tmp/btx && mv /tmp/btx/android-14 "$SDK/build-tools/34.0.0"
  curl -sL -o /tmp/pl.zip "https://dl.google.com/android/repository/platform-34-ext7_r03.zip"
  unzip -q /tmp/pl.zip -d /tmp/plx && mv /tmp/plx/android-34 "$SDK/platforms/android-34"
  printf '24333f8a63b6825ea9c5514f83c2829b004d1fee\n8933bad161af4178b1185d1a37fbf41ea5269c55\nd56f5187479451eabf01fb78af6dfcb131a6481e\n' > "$SDK/licenses/android-sdk-license"
  printf '84831b9409646a918e30573bab4c9c91346d8abd\n' > "$SDK/licenses/android-sdk-preview-license"
fi
export ANDROID_HOME=$SDK

# 3) Gradle 8.7
if [ ! -x "$TOOLS/gradle/bin/gradle" ]; then
  curl -sL -o gradle.zip "https://services.gradle.org/distributions/gradle-8.7-bin.zip"
  unzip -q gradle.zip && rm gradle.zip && mv gradle-8.7 gradle
fi

# 4) Java -> sandbox proxy (relay + truststore)
# Not: sandbox proxy'si auth'suz CONNECT'e 403 dondugu icin Java dogrudan baglanamaz.
# 127.0.0.1:8888 relay'i Proxy-Authorization ekler; truststore proxy CA'sini tasir.
TS=$TOOLS/proxy-truststore.jks
if [ ! -f "$TS" ]; then
  csplit -z -f /tmp/cacert_ -b "%03d.pem" /tmp/sandbox-proxy/sandbox-proxy-ca-bundle.crt '/BEGIN CERTIFICATE/' '{*}' > /dev/null 2>&1
  for f in /tmp/cacert_*.pem; do
    "$JAVA_HOME/bin/keytool" -importcert -file "$f" -keystore "$TS" -alias "ca_$(basename "$f" .pem)" -storepass changeit -noprompt > /dev/null 2>&1
  done
fi
if ! (exec 3<>/dev/tcp/127.0.0.1/8888) 2>/dev/null; then
  cat > "$TOOLS/auth_proxy.py" <<'PYEOF'
import base64, os, socket, threading, sys, re
m = re.match(r'^(https?://)([^:]+):([^@]+)@([^:]+):(\d+)/?$', os.environ['https_proxy'])
USER, PASS, UP_HOST, UP_PORT = m.group(2), m.group(3), m.group(4), int(m.group(5))
AUTH = base64.b64encode(f'{USER}:{PASS}'.encode()).decode()
def pipe(a, b):
    try:
        while True:
            d = a.recv(65536)
            if not d: break
            b.sendall(d)
    except OSError: pass
    finally:
        try: a.shutdown(socket.SHUT_RDWR)
        except OSError: pass
        try: b.shutdown(socket.SHUT_RDWR)
        except OSError: pass
def handle(cs):
    try:
        cs.settimeout(30)
        data = b''
        while b'\r\n\r\n' not in data:
            chunk = cs.recv(65536)
            if not chunk: cs.close(); return
            data += chunk
        head, _, body = data.partition(b'\r\n\r\n')
        lines = head.split(b'\r\n')
        keep = [l for l in lines[1:] if not l.lower().startswith((b'proxy-authorization:', b'proxy-connection:'))]
        up = socket.create_connection((UP_HOST, UP_PORT), timeout=30)
        up.sendall(lines[0] + b'\r\n' + b'\r\n'.join(keep) + b'\r\nProxy-Authorization: Basic ' + AUTH.encode() + b'\r\nProxy-Connection: keep-alive\r\n\r\n' + body)
        cs.settimeout(None)
        threading.Thread(target=pipe, args=(cs, up), daemon=True).start()
        pipe(up, cs)
    except OSError: pass
    finally:
        try: cs.close()
        except OSError: pass
srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
srv.bind(('127.0.0.1', 8888))
srv.listen(128)
while True:
    c, _ = srv.accept()
    threading.Thread(target=handle, args=(c,), daemon=True).start()
PYEOF
  nohup python3 "$TOOLS/auth_proxy.py" > /tmp/auth_proxy.log 2>&1 &
  sleep 1
fi
export S_JVM="-Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=8888 -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=8888 -Djavax.net.ssl.trustStore=$TS -Djavax.net.ssl.trustStorePassword=changeit -Dhttp.nonProxyHosts=localhost|127.0.0.1"
export GRADLE_OPTS="$S_JVM"

REPO_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
echo "sdk.dir=$ANDROID_HOME" > "$REPO_DIR/local.properties"
echo "Bootstrap tamam. Derleme: cd $REPO_DIR && gradle assembleDebug"
echo "  (gradle: $TOOLS/gradle/bin/gradle  |  JAVA_HOME=$JAVA_HOME)"
