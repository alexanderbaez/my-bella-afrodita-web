#!/usr/bin/env bash
set -euo pipefail

APP_DIR="/var/www/TiendaBellaAfrodita"
JAR_SRC="$APP_DIR/backend/target/TiendaBellaAfrodita-0.0.1-SNAPSHOT.jar"
JAR_DEST="/opt/bella-afrodita/app.jar"
SERVICE="bella-afrodita"

echo "==> [1/4] Compilando paquete de produccion..."
cd "$APP_DIR"
./mvnw -f backend/pom.xml clean package -DskipTests

echo "==> [2/4] Actualizando JAR..."
systemctl stop "$SERVICE"
/bin/cp -f "$JAR_SRC" "$JAR_DEST"
chown www-data:www-data "$JAR_DEST"
chmod 755 "$JAR_DEST"

echo "==> [3/4] Iniciando servicio $SERVICE..."
systemctl start "$SERVICE"
sleep 2

echo "==> [4/4] Verificando estado..."
systemctl is-active --quiet "$SERVICE" && echo "OK: $SERVICE activo y corriendo."
systemctl status "$SERVICE" --no-pager -l | head -n 10