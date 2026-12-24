#!/bin/sh
# Chạy MỘT LẦN, khi volume của Postgres còn trống.
# Mỗi service một database và một user riêng (không phải superuser).
set -e

create_db() {
  psql -v ON_ERROR_STOP=1 -v name="$1" -v password="$2" \
       --username "$POSTGRES_USER" --dbname postgres <<'SQL'
CREATE USER :"name" WITH PASSWORD :'password';
CREATE DATABASE :"name" OWNER :"name";
REVOKE ALL ON DATABASE :"name" FROM PUBLIC;
SQL
}

# Thêm service mới: thêm một dòng ở đây, một biến trong docker-compose.yml và .env
create_db keycloak     "$KC_DB_PASSWORD"
# create_db account      "$ACCOUNT_DB_PASSWORD"
# create_db profile      "$PROFILE_DB_PASSWORD"
# create_db subscription "$SUBSCRIPTION_DB_PASSWORD"
