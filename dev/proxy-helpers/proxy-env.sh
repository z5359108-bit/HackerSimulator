#!/bin/bash
# Java build env: local auth relay (auth_proxy.py) -> sandbox proxy, MITM truststore.
export TOOLS_DIR=/workspace/tools
export JAVA_HOME=$TOOLS_DIR/jdk-17
export GRADLE_HOME=$TOOLS_DIR/gradle-8.7
export ANDROID_HOME=$TOOLS_DIR/android-sdk
export PATH=$JAVA_HOME/bin:$GRADLE_HOME/bin:$PATH

TS=$TOOLS_DIR/java-truststore.jks
if [ ! -f "$TS" ] && [ -f "${SSL_CERT_FILE:-/none}" ]; then
  rm -rf $TOOLS_DIR/certs && mkdir -p $TOOLS_DIR/certs
  csplit -s -z -f $TOOLS_DIR/certs/cert- "$SSL_CERT_FILE" '/-----BEGIN CERTIFICATE-----/' '{*}' 2>/dev/null
  for c in $TOOLS_DIR/certs/cert-*; do
    [ -s "$c" ] && $JAVA_HOME/bin/keytool -importcert -noprompt -alias "$(basename $c)" \
      -file "$c" -keystore "$TS" -storepass changeit 2>/dev/null
  done
fi

if ! curl -s --max-time 2 -x http://127.0.0.1:8888 https://dl.google.com -o /dev/null 2>/dev/null; then
  nohup python3 $TOOLS_DIR/auth_proxy.py > $TOOLS_DIR/auth_proxy.log 2>&1 &
  sleep 1
fi

export GRADLE_OPTS="-Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=8888 -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=8888 -Dhttp.nonProxyHosts=localhost|127.0.0.1"
[ -f "$TS" ] && export GRADLE_OPTS="$GRADLE_OPTS -Djavax.net.ssl.trustStore=$TS -Djavax.net.ssl.trustStorePassword=changeit"
export S_JVM="$GRADLE_OPTS -Xmx2g -Dfile.encoding=UTF-8"
