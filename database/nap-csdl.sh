#!/usr/bin/env bash
# Nạp CSDL BlueMoon từ đầu đến Sprint 5 (XÓA bluemoon_db cũ). Dùng: ./database/nap-csdl.sh [mysql-user]
# Mật khẩu MySQL hỏi một lần qua biến MYSQL_PWD (không ghi vào file). Windows: database\nap-csdl.bat
set -euo pipefail
cd "$(dirname "$0")"
U="${1:-root}"
if [ -z "${MYSQL_PWD:-}" ]; then read -r -s -p "Mật khẩu MySQL của $U: " MYSQL_PWD; echo; export MYSQL_PWD; fi
mysql -u "$U" -e "DROP DATABASE IF EXISTS bluemoon_db;"
for f in schema_sprint1.sql seed_sprint1.sql schema_sprint2.sql seed_sprint2.sql schema_sprint3.sql seed_sprint3.sql; do
  echo "-- $f"; mysql -u "$U" < "$f"
done
for f in schema_sprint4.sql schema_sprint5_01_kiem_toan.sql schema_sprint5_02_dot_tam_vang.sql schema_sprint5_03_ky_thu.sql schema_sprint5_04_thong_bao.sql; do
  echo "-- $f"; mysql -u "$U" bluemoon_db < "$f"
done
echo "Đã nạp 11 script (Sprint 1–5)."
