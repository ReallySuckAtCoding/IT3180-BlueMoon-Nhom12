#!/usr/bin/env bash
# Đóng gói BlueMoon Desktop cho Linux bằng jpackage (JDK 17+ có jpackage).
# Dùng: ./dong-goi-linux.sh [app-image|deb|rpm]   (mặc định app-image)
# Không chứa mật khẩu: cấu hình CSDL nhập ở lần chạy đầu hoặc qua biến môi trường.
set -euo pipefail
KIEU="${1:-app-image}"
GOC="$(cd "$(dirname "$0")/../.." && pwd)"
PHIEN_BAN_SO="0.4.0"          # jpackage chỉ nhận số, không nhận hậu tố -sprint4

echo "== 1. Build backend (bỏ qua test, test chạy riêng bằng mvn test) =="
(cd "$GOC" && mvn -q -DskipTests package)
echo "== 2. Build vỏ desktop =="
(cd "$GOC/desktop" && mvn -q -DskipTests package)

DAU_VAO="$GOC/desktop/target/jpackage-input"
rm -rf "$DAU_VAO" "$GOC/desktop/target/dist"
mkdir -p "$DAU_VAO/backend"
cp "$GOC/desktop/target/bluemoon-desktop.jar" "$DAU_VAO/"
cp -r "$GOC/desktop/target/lib" "$DAU_VAO/lib"
cp "$GOC"/target/bluemoon-nhom12-*.jar "$DAU_VAO/backend/bluemoon-backend.jar"

echo "== 3. jpackage ($KIEU) =="
# --jlink-options KHÔNG có --strip-native-commands để giữ lệnh 'java' (vỏ desktop dùng nó chạy backend).
jpackage --type "$KIEU" \
  --name BlueMoon \
  --app-version "$PHIEN_BAN_SO" \
  --vendor "Nhom 12 CNPM" \
  --description "BlueMoon - quan ly cu dan va thu phi chung cu" \
  --input "$DAU_VAO" \
  --main-jar bluemoon-desktop.jar \
  --main-class com.bluemoon.desktop.KhoiChay \
  --add-modules java.se,jdk.unsupported,jdk.zipfs,jdk.localedata,jdk.jsobject,jdk.xml.dom,jdk.net,jdk.management,jdk.crypto.ec,jdk.charsets \
  --jlink-options "--strip-debug --no-man-pages --no-header-files" \
  --java-options "-Dfile.encoding=UTF-8" \
  --java-options "-Duser.timezone=Asia/Ho_Chi_Minh" \
  --dest "$GOC/desktop/target/dist"
echo "Xong: $GOC/desktop/target/dist"
