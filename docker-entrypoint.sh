#!/usr/bin/env bash
set -euo pipefail

export RED5_HOME=/app/red5-server
cd "$RED5_HOME"

cat > "$RED5_HOME/.env" <<EOF
SERVERIP=${SERVERIP:-127.0.0.1}
LOCALIP=${LOCALIP:-127.0.0.1}
TS_NAS=${TS_NAS:-127.0.0.1}
LOCAL_NAS=${LOCAL_NAS:-127.0.0.1}
WEBSITE=${WEBSITE:-http://localhost}
LOCAL=${LOCAL:-http://localhost}
WS_SECRET=${WS_SECRET:-smallmars-ws-secret-change-me}
DB_HOST=${DB_HOST:-mariadb}
DB_PORT=${DB_PORT:-3306}
DB_NAME=${DB_NAME:-openSource}
DB_USER=${DB_USER:-root}
DB_PASS=${DB_PASS:-smallworlds}
EOF
chmod 600 "$RED5_HOME/.env"

JAVA_BIN="$(command -v java)"
JVM_OPTS="${JVM_OPTS:--Xms256m -Xmx1g -XX:+TieredCompilation -Dorg.terracotta.quartz.skipUpdateCheck=true}"
TOMCAT_OPTS="-Dcatalina.home=$RED5_HOME -Dcatalina.useNaming=true"
NATIVE_OPTS="-Djava.library.path=$RED5_HOME/lib/native"
RED5_CLASSPATH="$RED5_HOME/red5-service.jar:$RED5_HOME/conf"

exec "$JAVA_BIN" -Dred5.root="$RED5_HOME" $JVM_OPTS $TOMCAT_OPTS $NATIVE_OPTS -cp "$RED5_CLASSPATH" org.red5.server.Bootstrap 9999
