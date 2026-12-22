#!/usr/bin/env bash
# Chạy vỏ desktop từ mã nguồn (không đóng gói). Cần đã build: mvn package ở gốc và ở desktop/.
# Thông tin CSDL: đặt DB_URL/DB_USERNAME/DB_PASSWORD hoặc nhập ở hộp thoại lần đầu.
GOC="$(cd "$(dirname "$0")/../.." && pwd)"
exec java -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Ho_Chi_Minh -jar "$GOC/desktop/target/bluemoon-desktop.jar" "$@"
